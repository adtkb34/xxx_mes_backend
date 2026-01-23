package com.metoak.mes.traceability.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@TableName("mo_bom_item")
public class BomItem {
    @TableId
    private Long id;
    private Long moBomId;
    private Long parentId;
    private String materialCode;
    private String materialName;
    private Integer quantity;
    private String specification;
    private String materialType;
    private String supplyType;
    private String unitId;
    private String dosageType;
    private BigDecimal fixScrapQty;
    private BigDecimal scrapRate;
    private String childSupplyOrgId;
    private String bomId;
    private String memo;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Integer isDeleted;
}
