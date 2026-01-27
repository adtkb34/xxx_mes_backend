-- Change is_used to tinyint
ALTER TABLE mo_material
    MODIFY COLUMN is_used TINYINT DEFAULT NULL COMMENT '已使用';
