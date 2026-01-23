CREATE TABLE IF NOT EXISTS `mo_material` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '物料主数据ID',

  `create_org_number` VARCHAR(50) DEFAULT NULL COMMENT '创建组织编码',
  `create_org_name`   VARCHAR(100) DEFAULT NULL COMMENT '创建组织名称',
  `use_org_number`    VARCHAR(50) DEFAULT NULL COMMENT '使用组织编码',
  `use_org_name`      VARCHAR(100) DEFAULT NULL COMMENT '使用组织名称',

  `material_group_number` VARCHAR(50) DEFAULT NULL COMMENT '物料分组编码',
  `material_group_name`   VARCHAR(100) DEFAULT NULL COMMENT '物料分组名称',

  `material_number` VARCHAR(80) NOT NULL COMMENT '物料编码',
  `material_name`   VARCHAR(200) DEFAULT NULL COMMENT '物料名称',

  `help_code`           VARCHAR(80) DEFAULT NULL COMMENT '助记码',
  `old_material_number` VARCHAR(80) DEFAULT NULL COMMENT '旧物料编码',
  `barcode`             VARCHAR(120) DEFAULT NULL COMMENT '条码',
  `description`         VARCHAR(500) DEFAULT NULL COMMENT '描述',
  `material_property`   VARCHAR(80) DEFAULT NULL COMMENT '物料属性',
  `config_production`   VARCHAR(20) DEFAULT NULL COMMENT '配置生产',
  `feature_item_child`  VARCHAR(20) DEFAULT NULL COMMENT '特征件子项',
  `suite`               VARCHAR(20) DEFAULT NULL COMMENT '套件',

  `specification` VARCHAR(500) DEFAULT NULL COMMENT '规格型号/规格',
  `base_unit`     VARCHAR(60) DEFAULT NULL COMMENT '基本单位',

  `net_weight`   VARCHAR(60) DEFAULT NULL COMMENT '净重',
  `gross_weight` VARCHAR(60) DEFAULT NULL COMMENT '毛重',
  `weight_unit`  VARCHAR(60) DEFAULT NULL COMMENT '重量单位',

  `length`    VARCHAR(60) DEFAULT NULL COMMENT '长度',
  `width`     VARCHAR(60) DEFAULT NULL COMMENT '宽度',
  `height`    VARCHAR(60) DEFAULT NULL COMMENT '高度',
  `volume`    VARCHAR(60) DEFAULT NULL COMMENT '体积',
  `size_unit` VARCHAR(60) DEFAULT NULL COMMENT '尺寸单位',

  `document_status` VARCHAR(20) DEFAULT NULL COMMENT '单据状态',
  `forbid_status`   VARCHAR(20) DEFAULT NULL COMMENT '禁用状态',
  `forbid_reason`   VARCHAR(200) DEFAULT NULL COMMENT '禁用原因',

  `material_acknowledgement`   VARCHAR(80) DEFAULT NULL COMMENT '物料承认',
  `acknowledgement_valid_to`   VARCHAR(40) DEFAULT NULL COMMENT '承认有效期',
  `moisture_sensitive_level`   VARCHAR(40) DEFAULT NULL COMMENT '湿敏等级',
  `is_used`                    VARCHAR(20) DEFAULT NULL COMMENT '已使用',

  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

  UNIQUE KEY `uk_use_org_material_number` (`use_org_number`, `material_number`),
  KEY `idx_material_number` (`material_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物料主数据(来源:BD_MATERIAL)';
