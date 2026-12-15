-- PlacePilot Indian campus-placement demo data.
-- Run after schema.sql: mysql -u root -p placepilot_db < sql/sample_data.sql
-- This script can be re-run: unique accounts are upserted and the related
-- opportunities/applications/placements are inserted only when not present.
USE placepilot_db;

-- Demo credentials are intentionally simple and must never be used in production.
INSERT INTO student (name, email, password, branch, cgpa, backlogs, skills) VALUES
('Aman Sharma', 'aman@gmail.com', 'pass123', 'CSE', 8.5, 0, 'Java,SQL,DSA'),
('Riya Verma', 'riya@gmail.com', 'pass123', 'IT', 7.8, 0, 'Python,SQL,HTML'),
('Karan Singh', 'karan@gmail.com', 'pass123', 'ECE', 6.9, 1, 'C,C++,Embedded C'),
('Neha Gupta', 'neha@gmail.com', 'pass123', 'CSE', 9.1, 0, 'Java,Spring,SQL,React'),
('Rohit Kumar', 'rohit@gmail.com', 'pass123', 'ME', 6.2, 2, 'AutoCAD,SolidWorks'),
('Megha Rao', 'megha@placepilot.demo', 'demo123', 'CSE', 8.9, 0, 'Java,DSA,SQL,Spring'),
('Arjun Nair', 'arjun@placepilot.demo', 'demo123', 'ECE', 7.6, 0, 'Python,Embedded C,IoT'),
('Sana Khan', 'sana@placepilot.demo', 'demo123', 'IT', 8.2, 0, 'Python,SQL,Power BI'),
('Dev Patel', 'dev@placepilot.demo', 'demo123', 'AI&DS', 9.3, 0, 'Python,DSA,SQL,Machine Learning'),
('Kavya Iyer', 'kavya@placepilot.demo', 'demo123', 'EEE', 7.1, 1, 'C,Python,Electrical Design'),
('Nikhil Das', 'nikhil@placepilot.demo', 'demo123', 'ME', 8.0, 0, 'Python,CAD,Robotics'),
('Pooja Menon', 'pooja@placepilot.demo', 'demo123', 'CSE', 7.5, 0, 'Java,HTML,CSS,JavaScript')
ON DUPLICATE KEY UPDATE
    name = VALUES(name), branch = VALUES(branch), cgpa = VALUES(cgpa),
    backlogs = VALUES(backlogs), skills = VALUES(skills);

INSERT INTO company (name, location, verified) VALUES
('TCS', 'Mumbai, Maharashtra', 1),
('Infosys', 'Bengaluru, Karnataka', 1),
('Wipro', 'Pune, Maharashtra', 1),
('StartupX', 'Jaipur, Rajasthan', 0),
('Aarohan Digital', 'Hyderabad, Telangana', 1),
('Deccan Robotics', 'Chennai, Tamil Nadu', 1),
('Sahyadri Analytics', 'Pune, Maharashtra', 1),
('Pragati Mobility Labs', 'Gurugram, Haryana', 0)
ON DUPLICATE KEY UPDATE location = VALUES(location), verified = VALUES(verified);

INSERT INTO recruiter (name, email, password, company_id)
SELECT 'TCS Demo Recruiter', 'hr@tcs.com', 'tcs123', c.id FROM company c WHERE c.name = 'TCS'
ON DUPLICATE KEY UPDATE name = VALUES(name), password = VALUES(password), company_id = VALUES(company_id);
INSERT INTO recruiter (name, email, password, company_id)
SELECT 'Infosys Demo Recruiter', 'hr@infosys.com', 'infy123', c.id FROM company c WHERE c.name = 'Infosys'
ON DUPLICATE KEY UPDATE name = VALUES(name), password = VALUES(password), company_id = VALUES(company_id);
INSERT INTO recruiter (name, email, password, company_id)
SELECT 'Wipro Demo Recruiter', 'hr@wipro.com', 'wipro123', c.id FROM company c WHERE c.name = 'Wipro'
ON DUPLICATE KEY UPDATE name = VALUES(name), password = VALUES(password), company_id = VALUES(company_id);
INSERT INTO recruiter (name, email, password, company_id)
SELECT 'StartupX Demo Recruiter', 'hr@startupx.com', 'start123', c.id FROM company c WHERE c.name = 'StartupX'
ON DUPLICATE KEY UPDATE name = VALUES(name), password = VALUES(password), company_id = VALUES(company_id);
INSERT INTO recruiter (name, email, password, company_id)
SELECT 'Aarohan Demo Recruiter', 'hr@aarohan.placepilot.demo', 'demo123', c.id FROM company c WHERE c.name = 'Aarohan Digital'
ON DUPLICATE KEY UPDATE name = VALUES(name), password = VALUES(password), company_id = VALUES(company_id);
INSERT INTO recruiter (name, email, password, company_id)
SELECT 'Deccan Demo Recruiter', 'hr@deccan.placepilot.demo', 'demo123', c.id FROM company c WHERE c.name = 'Deccan Robotics'
ON DUPLICATE KEY UPDATE name = VALUES(name), password = VALUES(password), company_id = VALUES(company_id);
INSERT INTO recruiter (name, email, password, company_id)
SELECT 'Sahyadri Demo Recruiter', 'hr@sahyadri.placepilot.demo', 'demo123', c.id FROM company c WHERE c.name = 'Sahyadri Analytics'
ON DUPLICATE KEY UPDATE name = VALUES(name), password = VALUES(password), company_id = VALUES(company_id);
INSERT INTO recruiter (name, email, password, company_id)
SELECT 'Pragati Demo Recruiter', 'hr@pragati.placepilot.demo', 'demo123', c.id FROM company c WHERE c.name = 'Pragati Mobility Labs'
ON DUPLICATE KEY UPDATE name = VALUES(name), password = VALUES(password), company_id = VALUES(company_id);

-- Jobs use India-focused locations and Indian branch names.
INSERT INTO job (company_id, role, location, lpa, min_cgpa, required_skills, job_type, probation_months, eligible_branches)
SELECT c.id, d.role, d.location, d.lpa, d.min_cgpa, d.skills, d.job_type, d.probation_months, d.branches
FROM (
    SELECT 'TCS' company, 'Software Engineer' role, 'Mumbai, Maharashtra' location, 7.0 lpa, 7.0 min_cgpa,
           'Java,SQL,DSA' skills, 'Permanent' job_type, 6 probation_months, 'CSE,IT,AI&DS' branches
    UNION ALL SELECT 'TCS', 'System Analyst', 'Pune, Maharashtra', 5.5, 6.5, 'SQL,Python', 'Permanent', 3, 'CSE,IT,AI&DS'
    UNION ALL SELECT 'Infosys', 'Full Stack Developer', 'Bengaluru, Karnataka', 9.0, 8.0, 'Java,React,SQL', 'Permanent', 6, 'CSE,IT'
    UNION ALL SELECT 'Infosys', 'Data Analyst', 'Bengaluru, Karnataka', 6.0, 7.0, 'Python,SQL,Power BI', 'Contract', 0, 'CSE,IT,AI&DS'
    UNION ALL SELECT 'Wipro', 'Backend Developer', 'Pune, Maharashtra', 6.5, 7.0, 'Java,Spring,SQL', 'Permanent', 3, 'CSE,IT'
    UNION ALL SELECT 'Wipro', 'Graduate Engineer Trainee', 'Noida, Uttar Pradesh', 4.2, 6.0, 'Python,SQL', 'Contract', 0, 'CSE,IT,ECE,EEE,ME'
    UNION ALL SELECT 'Aarohan Digital', 'Associate Software Engineer', 'Hyderabad, Telangana', 8.0, 7.5, 'Java,DSA,SQL', 'Permanent', 6, 'CSE,IT,AI&DS'
    UNION ALL SELECT 'Deccan Robotics', 'Embedded Systems Engineer', 'Chennai, Tamil Nadu', 7.2, 7.0, 'C,Embedded C,IoT', 'Permanent', 3, 'ECE,EEE,ME'
    UNION ALL SELECT 'Sahyadri Analytics', 'Junior Data Scientist', 'Pune, Maharashtra', 8.5, 8.0, 'Python,SQL,Machine Learning', 'Permanent', 6, 'CSE,IT,AI&DS'
    UNION ALL SELECT 'StartupX', 'Product Engineering Intern-to-Hire', 'Jaipur, Rajasthan', 5.0, 7.0, 'Java,JavaScript,HTML', 'Contract', 0, 'CSE,IT'
) d
JOIN company c ON c.name = d.company
WHERE NOT EXISTS (
    SELECT 1 FROM job j WHERE j.company_id = c.id AND j.role = d.role
);

INSERT INTO internship (company_id, role, min_cgpa, required_skills, paid, stipend, duration_months)
SELECT c.id, d.role, d.min_cgpa, d.skills, d.paid, d.stipend, d.duration_months
FROM (
    SELECT 'TCS' company, 'Java Development Intern' role, 7.0 min_cgpa, 'Java,SQL' skills, 1 paid, 18000 stipend, 6 duration_months
    UNION ALL SELECT 'Infosys', 'Data Science Intern', 7.0, 'Python,SQL', 1, 22000, 3
    UNION ALL SELECT 'Wipro', 'Web Development Intern', 6.0, 'HTML,JavaScript,CSS', 1, 15000, 3
    UNION ALL SELECT 'Aarohan Digital', 'Backend Engineering Intern', 7.5, 'Java,Spring,SQL', 1, 20000, 4
    UNION ALL SELECT 'Deccan Robotics', 'IoT and Robotics Intern', 6.5, 'C,Python,IoT', 1, 16000, 4
    UNION ALL SELECT 'Sahyadri Analytics', 'Business Intelligence Intern', 7.0, 'SQL,Python,Power BI', 1, 18000, 3
) d
JOIN company c ON c.name = d.company
WHERE NOT EXISTS (
    SELECT 1 FROM internship i WHERE i.company_id = c.id AND i.role = d.role
);

-- Representative application outcomes for menu and analytics demonstrations.
INSERT INTO application (student_id, job_id, internship_id, status, applied_date)
SELECT s.id, j.id, NULL, d.status, DATE_SUB(CURDATE(), INTERVAL d.days_ago DAY)
FROM (
    SELECT 'aman@gmail.com' email, 'TCS' company, 'Software Engineer' role, 'Selected' status, 24 days_ago
    UNION ALL SELECT 'neha@gmail.com', 'Infosys', 'Full Stack Developer', 'Shortlisted', 18
    UNION ALL SELECT 'megha@placepilot.demo', 'Aarohan Digital', 'Associate Software Engineer', 'Selected', 15
    UNION ALL SELECT 'dev@placepilot.demo', 'Sahyadri Analytics', 'Junior Data Scientist', 'Applied', 12
    UNION ALL SELECT 'sana@placepilot.demo', 'Wipro', 'Graduate Engineer Trainee', 'Shortlisted', 10
    UNION ALL SELECT 'karan@gmail.com', 'Deccan Robotics', 'Embedded Systems Engineer', 'Applied', 8
) d
JOIN student s ON s.email = d.email
JOIN company c ON c.name = d.company
JOIN job j ON j.company_id = c.id AND j.role = d.role
WHERE NOT EXISTS (
    SELECT 1 FROM application a WHERE a.student_id = s.id AND a.job_id = j.id
);

INSERT INTO application (student_id, job_id, internship_id, status, applied_date)
SELECT s.id, NULL, i.id, d.status, DATE_SUB(CURDATE(), INTERVAL d.days_ago DAY)
FROM (
    SELECT 'riya@gmail.com' email, 'Infosys' company, 'Data Science Intern' role, 'Selected' status, 21 days_ago
    UNION ALL SELECT 'pooja@placepilot.demo', 'TCS', 'Java Development Intern', 'Applied', 7
    UNION ALL SELECT 'arjun@placepilot.demo', 'Deccan Robotics', 'IoT and Robotics Intern', 'Shortlisted', 5
) d
JOIN student s ON s.email = d.email
JOIN company c ON c.name = d.company
JOIN internship i ON i.company_id = c.id AND i.role = d.role
WHERE NOT EXISTS (
    SELECT 1 FROM application a WHERE a.student_id = s.id AND a.internship_id = i.id
);

-- Placement records correspond to selected demo applications.
INSERT INTO placement (student_id, job_id, internship_id, package_lpa, ppo_status)
SELECT s.id, j.id, NULL, j.lpa, 'N/A'
FROM student s
JOIN company c ON c.name = 'TCS'
JOIN job j ON j.company_id = c.id AND j.role = 'Software Engineer'
WHERE s.email = 'aman@gmail.com'
  AND NOT EXISTS (SELECT 1 FROM placement p WHERE p.student_id = s.id AND p.job_id = j.id);

INSERT INTO placement (student_id, job_id, internship_id, package_lpa, ppo_status)
SELECT s.id, NULL, i.id, 0, 'Pending'
FROM student s
JOIN company c ON c.name = 'Infosys'
JOIN internship i ON i.company_id = c.id AND i.role = 'Data Science Intern'
WHERE s.email = 'riya@gmail.com'
  AND NOT EXISTS (SELECT 1 FROM placement p WHERE p.student_id = s.id AND p.internship_id = i.id);

INSERT INTO placement (student_id, job_id, internship_id, package_lpa, ppo_status)
SELECT s.id, j.id, NULL, j.lpa, 'N/A'
FROM student s
JOIN company c ON c.name = 'Aarohan Digital'
JOIN job j ON j.company_id = c.id AND j.role = 'Associate Software Engineer'
WHERE s.email = 'megha@placepilot.demo'
  AND NOT EXISTS (SELECT 1 FROM placement p WHERE p.student_id = s.id AND p.job_id = j.id);

INSERT INTO test_result (student_id, test_type, score, total, test_date)
SELECT s.id, d.test_type, d.score, d.total, DATE_SUB(CURDATE(), INTERVAL d.days_ago DAY)
FROM (
    SELECT 'aman@gmail.com' email, 'Java MCQ' test_type, 8 score, 10 total, 3 days_ago
    UNION ALL SELECT 'neha@gmail.com', 'Java MCQ', 9, 10, 2
    UNION ALL SELECT 'dev@placepilot.demo', 'SQL MCQ', 10, 10, 1
    UNION ALL SELECT 'karan@gmail.com', 'Java MCQ', 5, 10, 4
) d
JOIN student s ON s.email = d.email
WHERE NOT EXISTS (
    SELECT 1 FROM test_result t
    WHERE t.student_id = s.id AND t.test_type = d.test_type
      AND t.test_date = DATE_SUB(CURDATE(), INTERVAL d.days_ago DAY)
);

INSERT INTO notification (student_id, message, priority)
SELECT s.id, d.message, d.priority
FROM (
    SELECT 'aman@gmail.com' email, 'Demo: TCS placement offer recorded in your placements.' message, 1 priority
    UNION ALL SELECT 'neha@gmail.com', 'Demo: Your Infosys application is shortlisted.', 2
    UNION ALL SELECT 'dev@placepilot.demo', 'Demo: Complete your profile and review the data scientist role.', 2
) d
JOIN student s ON s.email = d.email
WHERE NOT EXISTS (
    SELECT 1 FROM notification n WHERE n.student_id = s.id AND n.message = d.message
);
