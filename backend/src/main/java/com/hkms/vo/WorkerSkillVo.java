package com.hkms.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 钟点工技能项（出参）
 */
@Data
@Schema(description = "钟点工技能项")
public class WorkerSkillVo {

    /** 服务项目 ID */
    private Long skillId;

    /** 项目编码 */
    private String skillCode;

    /** 项目名称 */
    private String skillName;

    /** 1 初级 2 中级 3 高级 */
    private Integer skillLevel;

    /** 证书图片 */
    private String certUrl;
}

