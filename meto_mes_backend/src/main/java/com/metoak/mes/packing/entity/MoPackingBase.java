package com.metoak.mes.packing.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("mo_packing_base")
public class MoPackingBase {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 箱号/装箱编码 */
    @TableField("packing_code")
    private String packingCode;

    /** 关联的重量规则 */
    @TableField("weight_rule_id")
    private Long weightRuleId;

    /** 毛重 */
    @TableField("gross_weight")
    private BigDecimal grossWeight;

    /** 监控路径 */
    @TableField("monitor_path")
    private String monitorPath;

    /** 创建人 */
    @TableField("created_by")
    private String createdBy;

    /** 创建时间 */
    @TableField("created_at")
    private LocalDateTime createdAt;
}