-- Add is_deleted column to mo_bom_item table
ALTER TABLE mo_bom_item
ADD COLUMN is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：0=否，1=是';
