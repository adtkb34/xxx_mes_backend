-- Change material_type, supply_type, dosage_type to INT
ALTER TABLE mo_bom_item
    MODIFY COLUMN material_type INT DEFAULT NULL COMMENT '物料类型',
    MODIFY COLUMN supply_type INT DEFAULT NULL COMMENT '供应类型',
    MODIFY COLUMN dosage_type INT DEFAULT NULL COMMENT '用量类型';
