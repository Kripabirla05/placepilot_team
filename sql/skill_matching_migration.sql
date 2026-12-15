-- Apply once to an existing placepilot_db to enable weighted skill matching.
-- This is safe to re-run; it does not drop or replace existing project data.
USE placepilot_db;

-- Add the eligibility column only if it is missing, so the migration can be re-run.
SET @eligibility_column_exists = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'job'
      AND COLUMN_NAME = 'eligible_branches'
);
SET @eligibility_sql = IF(
    @eligibility_column_exists = 0,
    'ALTER TABLE job ADD COLUMN eligible_branches VARCHAR(255) NOT NULL DEFAULT ''All''',
    'SELECT 1'
);
PREPARE eligibility_stmt FROM @eligibility_sql;
EXECUTE eligibility_stmt;
DEALLOCATE PREPARE eligibility_stmt;

CREATE TABLE IF NOT EXISTS skill_weight (
    skill VARCHAR(50) PRIMARY KEY,
    weight INT NOT NULL DEFAULT 1
);

INSERT INTO skill_weight (skill, weight) VALUES
    ('java', 3),
    ('dsa', 3),
    ('sql', 2),
    ('python', 2),
    ('javascript', 2),
    ('html', 1),
    ('css', 1)
ON DUPLICATE KEY UPDATE weight = VALUES(weight);
