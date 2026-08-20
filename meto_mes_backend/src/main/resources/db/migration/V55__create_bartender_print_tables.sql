CREATE TABLE IF NOT EXISTS `mo_bartender_computer` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(64) NOT NULL COMMENT '电脑名称',
  `ip` VARCHAR(64) NOT NULL COMMENT '内网 IP',
  `port` INT NOT NULL COMMENT 'Bartender 服务端口',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bartender_computer_name` (`name`),
  UNIQUE KEY `uk_bartender_computer_ip_port` (`ip`, `port`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Bartender 打印电脑';

CREATE TABLE IF NOT EXISTS `mo_bartender_template` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` VARCHAR(128) NOT NULL COMMENT '模板名称',
  `document_file` VARCHAR(512) NOT NULL COMMENT 'Bartender 机器上的 .btw 路径',
  `label_type` VARCHAR(16) NOT NULL COMMENT '适用标签类型 beam/shell',
  `sn_total_length` INT NOT NULL COMMENT 'SN 总长度',
  `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Bartender 打印模板';

CREATE TABLE IF NOT EXISTS `mo_bartender_template_field` (
  `id` INT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `template_id` INT NOT NULL COMMENT '模板 ID',
  `field_key` VARCHAR(128) NOT NULL COMMENT 'NamedDataSources 字段名',
  `is_sn_region` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否为 SN 切片区',
  `static_value` VARCHAR(256) DEFAULT NULL COMMENT '非 SN 字段的固定值',
  `sn_length` INT DEFAULT NULL COMMENT 'SN 切片长度',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '字段顺序（SN 从左到右）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_bartender_template_field_key` (`template_id`, `field_key`),
  KEY `idx_bartender_template_field_template` (`template_id`),
  CONSTRAINT `fk_bartender_field_template`
    FOREIGN KEY (`template_id`) REFERENCES `mo_bartender_template` (`id`)
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Bartender 模板 NamedDataSources 字段';
