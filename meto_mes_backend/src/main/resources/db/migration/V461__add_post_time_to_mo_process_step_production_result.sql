ALTER TABLE mo_process_step_production_result
ADD COLUMN post_time DATETIME NULL
COMMENT '提交时间'
AFTER end_time;
