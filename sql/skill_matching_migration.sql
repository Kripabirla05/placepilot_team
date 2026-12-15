-- Apply once to an existing placepilot_db to enable weighted skill matching.
-- This is safe to re-run; it does not drop or replace existing project data.
USE placepilot_db;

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
