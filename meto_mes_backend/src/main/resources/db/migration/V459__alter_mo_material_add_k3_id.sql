ALTER TABLE `mo_material`
    ADD COLUMN `k3_id` BIGINT DEFAULT NULL COMMENT 'K3 BD_MATERIAL 内码ID';

CREATE UNIQUE INDEX `uk_mo_material_k3_id` ON `mo_material` (`k3_id`);
