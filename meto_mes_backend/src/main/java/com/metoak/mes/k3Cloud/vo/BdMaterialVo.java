package com.metoak.mes.k3Cloud.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BdMaterialVo {

    @JsonProperty("k3_id")
    private Long k3Id;

    @JsonProperty("create_org_number")
    private String createOrgNumber;

    @JsonProperty("create_org_name")
    private String createOrgName;

    @JsonProperty("use_org_number")
    private String useOrgNumber;

    @JsonProperty("use_org_name")
    private String useOrgName;

    @JsonProperty("material_group_number")
    private String materialGroupNumber;

    @JsonProperty("material_group_name")
    private String materialGroupName;

    @JsonProperty("material_number")
    private String materialNumber;

    @JsonProperty("material_name")
    private String materialName;

    @JsonProperty("help_code")
    private String helpCode;

    @JsonProperty("old_material_number")
    private String oldMaterialNumber;

    @JsonProperty("barcode")
    private String barcode;

    @JsonProperty("description")
    private String description;

    @JsonProperty("material_property")
    private String materialProperty;

    @JsonProperty("config_production")
    private String configProduction;

    @JsonProperty("feature_item_child")
    private String featureItemChild;

    @JsonProperty("suite")
    private String suite;

    @JsonProperty("specification")
    private String specification;

    @JsonProperty("base_unit")
    private String baseUnit;

    @JsonProperty("net_weight")
    private String netWeight;

    @JsonProperty("gross_weight")
    private String grossWeight;

    @JsonProperty("weight_unit")
    private String weightUnit;

    @JsonProperty("length")
    private String length;

    @JsonProperty("width")
    private String width;

    @JsonProperty("height")
    private String height;

    @JsonProperty("volume")
    private String volume;

    @JsonProperty("size_unit")
    private String sizeUnit;

    @JsonProperty("document_status")
    private String documentStatus;

    @JsonProperty("forbid_status")
    private String forbidStatus;

    @JsonProperty("forbid_reason")
    private String forbidReason;

    @JsonProperty("material_acknowledgement")
    private String materialAcknowledgement;

    @JsonProperty("acknowledgement_valid_to")
    private String acknowledgementValidTo;

    @JsonProperty("msl")
    private String moistureSensitiveLevel;

    @JsonProperty("is_used")
    private String isUsed;
}
