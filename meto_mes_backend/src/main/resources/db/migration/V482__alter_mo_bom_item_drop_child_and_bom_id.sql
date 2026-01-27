-- Remove unused columns and change unit_id to INT
ALTER TABLE mo_bom_item
    DROP COLUMN child_supply_org_id,
    DROP COLUMN bom_id,
    MODIFY COLUMN unit_id INT DEFAULT NULL COMMENT '单位ID';
