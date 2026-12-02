package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hkms.common.PageResult;
import com.hkms.dto.PageQuery;
import com.hkms.entity.Skill;
import com.hkms.entity.SysUser;
import com.hkms.entity.WorkerProfile;
import com.hkms.entity.WorkerSkill;
import com.hkms.mapper.SkillMapper;
import com.hkms.mapper.SysUserMapper;
import com.hkms.mapper.WorkerProfileMapper;
import com.hkms.mapper.WorkerSkillMapper;
import com.hkms.service.WorkerService;
import com.hkms.vo.WorkerCardVo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkerServiceImpl implements WorkerService {

    private final WorkerProfileMapper workerProfileMapper;
    private final SysUserMapper sysUserMapper;
    private final WorkerSkillMapper workerSkillMapper;
    private final SkillMapper skillMapper;

    @Override
    public PageResult<WorkerCardVo> getWorkerListByPage(PageQuery query) {
        // 1. 收一下分页参数：没传就用 DTO 默认值 1 / 10，最多 100 条
        int pageNum = Math.max(query.getPageNum() == null ? 1 : query.getPageNum(), 1);
        int pageSize = Math.min(Math.max(query.getPageSize() == null ? 10 : query.getPageSize(), 1), 100);

        // 2. 分页查审核通过的钟点工，评分高的排前面
        Page<WorkerProfile> page = new Page<>(pageNum, pageSize);
        workerProfileMapper.selectPage(page, Wrappers.<WorkerProfile>lambdaQuery()
                .eq(WorkerProfile::getAuditStatus, 1)
                .orderByDesc(WorkerProfile::getRatingAvg)
                .orderByAsc(WorkerProfile::getId));

        List<WorkerProfile> records = page.getRecords();
        if (records.isEmpty()) {
            return PageResult.of(List.of(), page.getTotal(), pageNum, pageSize);
        }

        // 3. 批量取关联数据：账号、技能、技能名，各查一次，与这页有多少人无关
        List<Long> workerIds = records.stream().map(WorkerProfile::getId).toList();
        List<Long> userIds = records.stream().map(WorkerProfile::getUserId).toList();

        Map<Long, SysUser> userMap = sysUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u, (a, b) -> a));

        List<WorkerSkill> workerSkills = workerSkillMapper.selectList(
                Wrappers.<WorkerSkill>lambdaQuery().in(WorkerSkill::getWorkerId, workerIds));

        List<Long> skillIds = workerSkills.stream().map(WorkerSkill::getSkillId).distinct().toList();
        Map<Long, String> skillNameMap = skillIds.isEmpty()
                ? Map.of()
                : skillMapper.selectBatchIds(skillIds).stream()
                        .collect(Collectors.toMap(Skill::getId, Skill::getName, (a, b) -> a));

        // 每人一份技能名列表
        Map<Long, List<String>> tagsByWorker = new HashMap<>();
        for (WorkerSkill ws : workerSkills) {
            String name = skillNameMap.get(ws.getSkillId());
            if (name != null) {
                tagsByWorker.computeIfAbsent(ws.getWorkerId(), k -> new ArrayList<>()).add(name);
            }
        }

        // 4. 转成前端要的卡片，这一步只在内存里拼，不再查库
        List<WorkerCardVo> list = new ArrayList<>();
        for (WorkerProfile p : records) {
            WorkerCardVo vo = new WorkerCardVo();
            vo.setWorkerId(p.getId());
            vo.setRatingAvg(p.getRatingAvg());
            vo.setRatingCount(p.getRatingCount());
            vo.setWorkYears(p.getWorkYears());
            vo.setServiceRadius(p.getServiceRadius());
            vo.setAddress(p.getAddress());

            SysUser user = userMap.get(p.getUserId());
            if (user != null) {
                vo.setNickname(user.getNickname());
                vo.setAvatar(user.getAvatar());
            }
            vo.setSkillTags(tagsByWorker.getOrDefault(p.getId(), List.of()));
            list.add(vo);
        }

        return PageResult.of(list, page.getTotal(), pageNum, pageSize);
    }
}
