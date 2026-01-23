-- Add new columns to mo_produce_order table
ALTER TABLE mo_produce_order
ADD COLUMN pick_mtrl_status INT COMMENT '领料状态',
ADD COLUMN priority INT COMMENT '优先级',
ADD COLUMN is_enable_schedule INT COMMENT '是否启用排产',
ADD COLUMN is_mrp INT COMMENT '是否MRP',
ADD COLUMN is_generate_order INT COMMENT '是否生成订单';
