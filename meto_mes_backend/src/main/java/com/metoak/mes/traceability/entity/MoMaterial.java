package com.metoak.mes.traceability.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.sql.Timestamp;

@Data
@TableName("mo_material")
public class MoMaterial {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long k3Id;

    private String createOrgNumber;
    private String createOrgName;
    private String useOrgNumber;
    private String useOrgName;

    private String materialGroupNumber;
    private String materialGroupName;

    private String materialNumber;
    private String materialName;

    private String helpCode;
    private String oldMaterialNumber;
    private String barcode;
    private String description;
    private String materialProperty;
    private String configProduction;
    private String featureItemChild;
    private String suite;

    private String specification;
    private String baseUnit;

    private Double netWeight;
    private Double grossWeight;
    private String weightUnit;

    private Double length;
    private Double width;
    private Double height;
    private Double volume;
    private String sizeUnit;

    private String documentStatus;
    private String forbidStatus;
    private String forbidReason;

    private String materialAcknowledgement;
    private String acknowledgementValidTo;
    private String moistureSensitiveLevel;
    private Integer isUsed;

    private Timestamp createdAt;
    private Timestamp updatedAt;
}
