package com.metoak.mes.packing.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MoPackingBaseCreateDto {

    @NotBlank(message = "箱号不能为空")
    private String packingCode;

    /** 关联的重量规则 */
    private Long weightRuleId;

    /** 毛重 */
    private BigDecimal grossWeight;

    /** 监控路径 */
    private String monitorPath;

    /** 创建人（前端传/或后端从登录态取） */
    private String createdBy;
}