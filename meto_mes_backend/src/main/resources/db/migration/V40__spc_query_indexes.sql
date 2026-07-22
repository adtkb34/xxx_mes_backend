-- SPC 查询：过站表按工序/设备/时间筛选与排序
ALTER TABLE mo_process_step_production_result
    ADD INDEX idx_mpspr_spc_step_station_time (step_type_no, station_num, start_time),
    ADD INDEX idx_mpspr_spc_step_time (step_type_no, start_time);

-- SPC 明细表：支撑过站表 id 回表 JOIN
ALTER TABLE mo_lens_mtf_checking
    ADD INDEX idx_mlmfc_mpspr_id (mo_process_step_production_result_id);

ALTER TABLE mo_lens_cap_fastening
    ADD INDEX idx_mlcf_mpspr_id (mo_process_step_production_result_id);
