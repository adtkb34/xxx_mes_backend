-- Add new columns to mo_bom_item table
ALTER TABLE mo_bom_item
ADD COLUMN specification VARCHAR(255) COMMENT '规格型号',
ADD COLUMN material_type VARCHAR(50) COMMENT '物料类型',
ADD COLUMN supply_type VARCHAR(50) COMMENT '供应类型',
ADD COLUMN unit_id VARCHAR(50) COMMENT '单位ID',
ADD COLUMN dosage_type VARCHAR(50) COMMENT '用量类型',
ADD COLUMN fix_scrap_qty DECIMAL(10,2) COMMENT '固定损耗量',
ADD COLUMN scrap_rate DECIMAL(5,4) COMMENT '损耗率',
ADD COLUMN child_supply_org_id VARCHAR(50) COMMENT '子项供应组织ID',
ADD COLUMN bom_id VARCHAR(50) COMMENT 'BOM ID',
ADD COLUMN memo TEXT COMMENT '备注';
