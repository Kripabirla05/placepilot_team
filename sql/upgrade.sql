USE placepilot_db;
ALTER TABLE student MODIFY password VARCHAR(255) NOT NULL;
ALTER TABLE recruiter MODIFY password VARCHAR(255) NOT NULL;
ALTER TABLE job ADD COLUMN eligible_branches VARCHAR(100) NOT NULL DEFAULT 'All';

CREATE TABLE skill_weight (
    skill VARCHAR(50) PRIMARY KEY,
    weight INT NOT NULL DEFAULT 1
);

CREATE TABLE interview (
    id INT AUTO_INCREMENT PRIMARY KEY,
    application_id INT NOT NULL,
    round_name VARCHAR(50) NOT NULL,
    interview_date DATE NOT NULL,
    interview_time TIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Scheduled',
    result VARCHAR(20) NOT NULL DEFAULT 'Pending',
    FOREIGN KEY (application_id) REFERENCES application(id) ON DELETE CASCADE
);

INSERT INTO skill_weight (skill, weight) VALUES
('java',3), ('dsa',3), ('sql',2), ('python',2), ('javascript',2), ('html',1), ('css',1);
