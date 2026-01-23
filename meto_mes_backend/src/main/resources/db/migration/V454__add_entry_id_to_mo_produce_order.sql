-- Add entry_id column to mo_produce_order table
ALTER TABLE mo_produce_order
ADD COLUMN entry_id VARCHAR(255) COMMENT '条目ID';
