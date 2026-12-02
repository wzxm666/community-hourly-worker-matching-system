package com.hkms.controller;

import com.hkms.common.Result;
import com.hkms.service.SkillService;
import com.hkms.vo.SkillVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/skills")
@RequiredArgsConstructor
@Slf4j
public class CommonController {

    private final SkillService skillService;

//    查询所有服务项目
    @Tag(name = "查询所有服务项目")
    @Operation(summary = "传category参数则查询该类目下的所有服务项目", description = "不传category参数则返回所有服务项目")
    @GetMapping
    public Result<Map<String, List<SkillVo>>> getSkills(
            @RequestParam(required = false) String category) {
        List<SkillVo> list = skillService.getSkillList(category);
        log.info("查询服务项目 category={}, 命中 {} 条", category, list);
        return Result.ok(Map.of("list", list));
    }

}
