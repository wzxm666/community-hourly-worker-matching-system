package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hkms.entity.Skill;
import com.hkms.mapper.SkillMapper;
import com.hkms.service.SkillService;

import com.hkms.vo.SkillVo;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SkillServiceImpl extends ServiceImpl<SkillMapper, Skill> implements SkillService {

    /**
     * 查询服务项目列表。
     * 服务项目是字典数据，几乎不变，所以用 Redis 缓存：
     * 第一次查走数据库，结果存进 Redis 的 "skills" 缓存（30 分钟过期）；
     * 30 分钟内的再次查询直接返回缓存，不再执行下面的 SQL。
     * key 规则：不传 category 用 "all"，传了就用 category 值（如 "CLEAN"），不同分类互不影响。
     * 注意：如果以后加了"修改技能"的管理接口，改完要加 @CacheEvict(cacheNames = "skills", allEntries = true) 清缓存。
     */
    @Override
    @Cacheable(cacheNames = "skills", key = "#category == null || #category.isBlank() ? 'all' : #category")
    public List<SkillVo> getSkillList(String category) {
        LambdaQueryWrapper<Skill> skillWrapper = Wrappers.<Skill>lambdaQuery()
                .eq(Skill::getStatus, 1)
                .eq(category != null && !category.isBlank(),               // 传了才筛
                        Skill::getCategory, category)
                .select(Skill::getId, Skill::getCode, Skill::getName,      // 只取需要的列
                        Skill::getCategory, Skill::getBasePrice,
                        Skill::getUnit, Skill::getDescription, Skill::getSort)
                .orderByAsc(Skill::getSort)                                // sort ASC
                .orderByAsc(Skill::getId);
        List<Skill> skills = baseMapper.selectList(skillWrapper);
        // 注意：这里用 ArrayList 而不是 toList()。
        // toList() 返回的是 JDK 内部的不可变 List，存进 Redis 再读回来时 Jackson 还原不了会报错；
        // ArrayList 是普通可变集合，能正常序列化/反序列化，缓存命中才不报错。
        return skills.stream().map(this::toVo).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    private SkillVo toVo(Skill s) {
        SkillVo vo = new SkillVo();
        BeanUtils.copyProperties(s, vo);
        return vo;
    }
}
