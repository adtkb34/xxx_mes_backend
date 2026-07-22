ALTER TABLE mo_workstage
    ADD COLUMN station_nums JSON NULL
        COMMENT 'SPC 可选设备编号列表，对应过站表 station_num，如 [1, 2, 3]'
        AFTER params_detail_id;

UPDATE mo_workstage
SET station_nums = JSON_ARRAY(1)
WHERE step_type_no IN ('006', '007', '023')
  AND station_nums IS NULL;
