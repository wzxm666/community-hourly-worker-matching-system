package com.hkms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hkms.entity.Skill;
import com.hkms.mapper.SkillMapper;
import com.hkms.service.SkillService;

import com.hkms.vo.SkillVo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkillServiceImpl extends ServiceImpl<SkillMapper, Skill> implements SkillService {
    @Override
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
        return skills.stream().map(this::toVo).toList();
    }

    private SkillVo toVo(Skill s) {
        SkillVo vo = new SkillVo();
        BeanUtils.copyProperties(s, vo);
        return vo;
    }
}
