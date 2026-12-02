package com.hkms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hkms.entity.Skill;
import com.hkms.vo.SkillVo;

import java.util.List;

public interface SkillService extends IService<Skill> {
    List<SkillVo> getSkillList(String category);
}
