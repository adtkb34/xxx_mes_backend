package com.metoak.mes.traceability.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.criteria.CriteriaBuilder.In;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MaterialVo {

    private String version;

    @JsonProperty("material_code")
    private String materialCode;

    @JsonProperty("material_name")
    private String materialName;

    private Integer quantity;

    @JsonProperty("spec_model")
    private String specModel; // 规格型号

    @JsonProperty("description")
    private String description; // 描述

    @JsonProperty("group_code")
    private String groupCode; // 物料分组编码

    @JsonProperty("group_name")
    private String groupName; // 物料分组名称

    @JsonProperty("forbid_status")
    private String forbidStatus;

    @JsonProperty("specification")
    private String specification;

    @JsonProperty("material_type")
    private String materialType;

    @JsonProperty("supply_type")
    private String supplyType;

    @JsonProperty("unit_id")
    private String unitId;

    @JsonProperty("dosage_type")
    private String dosageType;

    @JsonProperty("fix_scrap_qty")
    private Double fixScrapQty;

    @JsonProperty("scrap_rate")
    private Double scrapRate;

    @JsonProperty("child_supply_org_id")
    private String childSupplyOrgId;

    @JsonProperty("bom_id")
    private String bomId;

    @JsonProperty("memo")
    private String memo;
}
