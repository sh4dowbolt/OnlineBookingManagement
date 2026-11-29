ALTER TABLE master_branches
ALTER COLUMN create_date TYPE TIMESTAMP USING create_date::timestamp,
ALTER COLUMN update_date TYPE TIMESTAMP USING update_date::timestamp;