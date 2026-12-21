package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.hkms.common.BizException;
import com.hkms.common.BizMessages;
import com.hkms.common.ErrorCode;
import com.hkms.common.TencentMapGeocoder;
import com.hkms.common.UserContext;
import com.hkms.config.HkProperties;
import com.hkms.dto.WorkerHealthCertDto;
import com.hkms.dto.WorkerProfileSaveDto;
import com.hkms.dto.WorkerRadiusDto;
import com.hkms.dto.WorkerScheduleSaveDto;
import com.hkms.dto.WorkerSkillSaveDto;
import com.hkms.entity.Skill;
import com.hkms.entity.SysUser;
import com.hkms.entity.WorkerProfile;
import com.hkms.entity.WorkerSchedule;
import com.hkms.entity.WorkerSkill;
import com.hkms.mapper.SkillMapper;
import com.hkms.mapper.SysUserMapper;
import com.hkms.mapper.WorkerProfileMapper;
import com.hkms.mapper.WorkerScheduleMapper;
import com.hkms.mapper.WorkerSkillMapper;
import com.hkms.service.WorkerProfileService;
import com.hkms.vo.WorkerProfileVo;
import com.hkms.vo.WorkerScheduleVo;
import com.hkms.vo.WorkerSkillVo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 钟点工"我的档案"实现
 * <p>
 * 这一组接口都遵循同一个套路：
 * 1. 先从登录信息拿 userId，再查出对应的 worker_profile（没有就新建一份）
 * 2. 修改完成后把审核状态改回 0 待审核，由管理员重新核验
 * <p>
 * 技能和时段采用"整体覆盖"的保存方式：前端把整张表发过来，
 * 后端先删旧的再插新的。这样前端不用记谁被删了、谁是新加的，逻辑最简单。
 */
@Service
@RequiredArgsConstructor
public class WorkerProfileServiceImpl implements WorkerProfileService {

    private final WorkerProfileMapper workerProfileMapper;
    private final WorkerSkillMapper workerSkillMapper;
    private final WorkerScheduleMapper workerScheduleMapper;
    private final SkillMapper skillMapper;
    private final SysUserMapper sysUserMapper;
    private final HkProperties properties;
    private final TencentMapGeocoder tencentMapGeocoder;

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    /** W01 详情 */
    @Override
    public WorkerProfileVo detail() {
        Long userId = UserContext.userId();
        WorkerProfile profile = findByUserId(userId);

        WorkerProfileVo vo = new WorkerProfileVo();
        vo.setUserId(userId);
        vo.setAuditStatus(0);
        vo.setServiceRadius(properties.getWorker().getDefaultRadius());
        vo.setSkills(List.of());
        vo.setSchedules(List.of());

        SysUser user = sysUserMapper.selectById(userId);
        if (user != null) {
            vo.setNickname(user.getNickname());
            vo.setPhone(user.getPhone());
        }

        // 还没填过档案：只返回账号信息，前端表单留空让用户去填
        if (profile == null) {
            return vo;
        }

        // 档案里同名的字段一次拷完：realName / idCardNo / idCardUrl / gender / birthYear /
        // workYears / intro / healthCert* / auditStatus / auditRemark / service* / rating* /
        // orderCount / acceptRate 全都在里面。
        // 说明：本人看自己的身份证号不脱敏，否则回填表单会把脱敏字符串又存回数据库。
        BeanUtils.copyProperties(profile, vo);

        vo.setWorkerId(profile.getId());                                 // 实体叫 id，VO 叫 workerId
        vo.setExpireDays(daysToExpire(profile.getHealthCertExpire()));    // 这个是算出来的，不是照抄

        // 技能：worker_skill + skill 拼成前端表格要的结构
        List<WorkerSkill> workerSkills = workerSkillMapper.selectList(Wrappers.<WorkerSkill>lambdaQuery()
                .eq(WorkerSkill::getWorkerId, profile.getId()));
        List<Long> skillIds = workerSkills.stream().map(WorkerSkill::getSkillId).toList();
        Map<Long, Skill> skillMap = skillIds.isEmpty() ? Map.of()
                : skillMapper.selectBatchIds(skillIds).stream()
                        .collect(Collectors.toMap(Skill::getId, s -> s, (a, b) -> a));

        List<WorkerSkillVo> skillVos = new ArrayList<>();
        for (WorkerSkill ws : workerSkills) {
            WorkerSkillVo svo = new WorkerSkillVo();
            svo.setSkillId(ws.getSkillId());
            svo.setSkillLevel(ws.getSkillLevel());
            svo.setCertUrl(ws.getCertUrl());
            Skill skill = skillMap.get(ws.getSkillId());
            if (skill != null) {
                svo.setSkillCode(skill.getCode());
                svo.setSkillName(skill.getName());
            }
            skillVos.add(svo);
        }
        vo.setSkills(skillVos);

        // 时段：LocalTime 转成 "HH:mm" 字符串，前端时间选择器直接能用
        List<WorkerSchedule> schedules = workerScheduleMapper.selectList(Wrappers.<WorkerSchedule>lambdaQuery()
                .eq(WorkerSchedule::getWorkerId, profile.getId())
                .orderByAsc(WorkerSchedule::getWeekday)
                .orderByAsc(WorkerSchedule::getStartTime));
        List<WorkerScheduleVo> scheduleVos = new ArrayList<>();
        for (WorkerSchedule s : schedules) {
            WorkerScheduleVo svo = new WorkerScheduleVo();
            svo.setId(s.getId());
            svo.setWeekday(s.getWeekday());
            svo.setStartTime(s.getStartTime().format(HH_MM));
            svo.setEndTime(s.getEndTime().format(HH_MM));
            svo.setStatus(s.getStatus());
            scheduleVos.add(svo);
        }
        vo.setSchedules(scheduleVos);
        return vo;
    }

    /** W02 保存基本资料 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveProfile(WorkerProfileSaveDto dto) {
        Long userId = UserContext.userId();
        WorkerProfile profile = findByUserId(userId);
        boolean isNew = profile == null;
        if (isNew) {
            profile = new WorkerProfile();
            profile.setUserId(userId);
            profile.setServiceRadius(properties.getWorker().getDefaultRadius());
        }

        profile.setRealName(dto.getRealName());
        profile.setIdCardNo(dto.getIdCardNo());
        profile.setBirthYear(dto.getBirthYear());
        profile.setGender(dto.getGender() == null ? 0 : dto.getGender());
        profile.setIntro(dto.getIntro());
        profile.setAuditStatus(0);        // 资料改了就要重新审
        profile.setAuditRemark("");       // 清掉上一次的驳回意见

        if (isNew) {
            workerProfileMapper.insert(profile);
        } else {
            workerProfileMapper.updateById(profile);
        }
        return profile.getId();
    }

    /** W03 提交健康证 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> saveHealthCert(WorkerHealthCertDto dto) {
        WorkerProfile profile = requireProfile();

        if (dto.getHealthCertExpire().isBefore(LocalDate.now())) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.HEALTH_CERT_EXPIRED);
        }

        WorkerProfile update = new WorkerProfile();
        update.setId(profile.getId());
        update.setHealthCertNo(dto.getHealthCertNo());
        update.setHealthCertUrl(dto.getHealthCertUrl());
        update.setHealthCertExpire(dto.getHealthCertExpire());
        update.setAuditStatus(0);
        workerProfileMapper.updateById(update);

        Map<String, Object> result = new HashMap<>();
        result.put("healthCertExpire", dto.getHealthCertExpire());
        result.put("daysToExpire", daysToExpire(dto.getHealthCertExpire()));
        return result;
    }

    /** W04 保存技能 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSkills(WorkerSkillSaveDto dto) {
        WorkerProfile profile = requireProfile();

        // 技能 ID 必须真实存在，否则后端会插出脏数据
        List<Long> skillIds = dto.getItems().stream().map(WorkerSkillSaveDto.Item::getSkillId).toList();
        if (skillMapper.selectBatchIds(skillIds).size() != skillIds.size()) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.SKILL_INVALID);
        }
        if (skillIds.stream().distinct().count() != skillIds.size()) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.SKILL_DUPLICATED);
        }

        // 先删后插，等于"整表覆盖"
        workerSkillMapper.delete(Wrappers.<WorkerSkill>lambdaQuery()
                .eq(WorkerSkill::getWorkerId, profile.getId()));
        for (WorkerSkillSaveDto.Item item : dto.getItems()) {
            WorkerSkill ws = new WorkerSkill();
            ws.setWorkerId(profile.getId());
            ws.setSkillId(item.getSkillId());
            ws.setSkillLevel(item.getSkillLevel());
            ws.setCertUrl(item.getCertUrl());
            workerSkillMapper.insert(ws);
        }
    }

    /** W05 保存可服务时段 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveSchedules(WorkerScheduleSaveDto dto) {
        WorkerProfile profile = requireProfile();

        // 1. 每个时段自己要先合法：结束时间必须晚于开始时间
        List<LocalTime[]> parsed = new ArrayList<>();
        int[] weekdayOf = new int[dto.getItems().size()];
        for (int i = 0; i < dto.getItems().size(); i++) {
            WorkerScheduleSaveDto.Item item = dto.getItems().get(i);
            LocalTime start = LocalTime.parse(normalize(item.getStart()));
            LocalTime end = LocalTime.parse(normalize(item.getEnd()));
            if (!end.isAfter(start)) {
                throw new BizException(ErrorCode.TIME_CONFLICT, BizMessages.scheduleOrder(i + 1));
            }
            parsed.add(new LocalTime[]{start, end});
            weekdayOf[i] = item.getWeekday();
        }

        // 2. 同一星期内的时段不能重叠（两两比较，数量很少，不用排序）
        for (int i = 0; i < parsed.size(); i++) {
            for (int j = i + 1; j < parsed.size(); j++) {
                if (weekdayOf[i] != weekdayOf[j]) {
                    continue;
                }
                LocalTime[] a = parsed.get(i);
                LocalTime[] b = parsed.get(j);
                // 重叠判定：a.start < b.end 且 a.end > b.start
                if (a[0].isBefore(b[1]) && a[1].isAfter(b[0])) {
                    throw new BizException(ErrorCode.TIME_CONFLICT, BizMessages.SCHEDULE_OVERLAP);
                }
            }
        }

        // 3. 整表覆盖
        workerScheduleMapper.delete(Wrappers.<WorkerSchedule>lambdaQuery()
                .eq(WorkerSchedule::getWorkerId, profile.getId()));
        for (int i = 0; i < parsed.size(); i++) {
            WorkerSchedule s = new WorkerSchedule();
            s.setWorkerId(profile.getId());
            s.setWeekday(weekdayOf[i]);
            s.setStartTime(parsed.get(i)[0]);
            s.setEndTime(parsed.get(i)[1]);
            s.setStatus(1);
            workerScheduleMapper.insert(s);
        }
    }

    /** W06 保存接单中心与服务半径：只收中文地址，经纬度由腾讯地图自动解析 */
    @Override
    public void saveRadius(WorkerRadiusDto dto) {
        WorkerProfile profile = requireProfile();

        // 定位/联想选中时前端已带经纬度，直接用；否则按地址调腾讯地图解析
        BigDecimal lng = dto.getServiceLng();
        BigDecimal lat = dto.getServiceLat();
        if (lng == null || lat == null) {
            BigDecimal[] lngLat = tencentMapGeocoder.geocode(dto.getAddress());
            lng = lngLat[0];
            lat = lngLat[1];
        }

        WorkerProfile update = new WorkerProfile();
        update.setId(profile.getId());
        update.setAddress(dto.getAddress().trim());
        update.setServiceLng(lng);
        update.setServiceLat(lat);
        update.setServiceRadius(dto.getServiceRadius());
        workerProfileMapper.updateById(update);
    }

    // ================== 私有工具方法 ==================

    private WorkerProfile findByUserId(Long userId) {
        return workerProfileMapper.selectOne(Wrappers.<WorkerProfile>lambdaQuery()
                .eq(WorkerProfile::getUserId, userId)
                .last("limit 1"));
    }

    /** 后面的操作都要求档案已存在，没填过基本资料就提示先填 */
    private WorkerProfile requireProfile() {
        WorkerProfile profile = findByUserId(UserContext.userId());
        if (profile == null) {
            throw new BizException(ErrorCode.PARAM_ERROR, BizMessages.WORKER_PROFILE_REQUIRED);
        }
        return profile;
    }

    /** 距到期天数，没填有效期返回 0 */
    private Integer daysToExpire(LocalDate expire) {
        if (expire == null) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(LocalDate.now(), expire);
    }

    /** "09:00" 补成 "09:00:00"，LocalTime.parse 两种都能接受，这里统一一下 */
    private String normalize(String time) {
        return time.length() == 5 ? time + ":00" : time;
    }
}
