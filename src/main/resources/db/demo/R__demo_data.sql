-- Made-up people for local development. Everyone's password is Demo@123
INSERT IGNORE INTO users (name, empid, role, manager_access, location, module, email, password) VALUES
('Meera Joshi', 'E101', 'Manager', 1, 'Mumbai', 'Sales', 'manager@demo.com',
 '$2a$10$jwXfejUwxCDRa.01K26W.OC0KHWmCffHlG9q2AHe1NQkj3bXYjMOa'),
('Arjun Rao', 'E102', 'Developer', 0, 'Mumbai', 'Sales', 'user@demo.com',
 '$2a$10$jwXfejUwxCDRa.01K26W.OC0KHWmCffHlG9q2AHe1NQkj3bXYjMOa'),
('Kavya Menon', 'E103', 'Developer', 0, 'Pune', 'Sales', 'kavya@demo.com',
 '$2a$10$jwXfejUwxCDRa.01K26W.OC0KHWmCffHlG9q2AHe1NQkj3bXYjMOa'),
('Rohan Kulkarni', 'E104', 'Tester', 0, 'Pune', 'Inventory', 'rohan@demo.com',
 '$2a$10$jwXfejUwxCDRa.01K26W.OC0KHWmCffHlG9q2AHe1NQkj3bXYjMOa'),
('Tara Fernandes', 'E105', 'Developer', 0, 'Hyderabad', 'Inventory', 'tara@demo.com',
 '$2a$10$jwXfejUwxCDRa.01K26W.OC0KHWmCffHlG9q2AHe1NQkj3bXYjMOa'),
('Imran Sheikh', 'E106', 'Developer', 0, 'Hyderabad', 'Dispatch', 'imran@demo.com',
 '$2a$10$jwXfejUwxCDRa.01K26W.OC0KHWmCffHlG9q2AHe1NQkj3bXYjMOa'),
('Nisha Bansal', 'E107', 'Tester', 0, 'Mumbai', 'Dispatch', 'nisha@demo.com',
 '$2a$10$jwXfejUwxCDRa.01K26W.OC0KHWmCffHlG9q2AHe1NQkj3bXYjMOa'),
('Dev Malhotra', 'E108', 'Analyst', 0, 'Pune', 'Finance', 'dev@demo.com',
 '$2a$10$jwXfejUwxCDRa.01K26W.OC0KHWmCffHlG9q2AHe1NQkj3bXYjMOa');

-- Leaves around today, so the dashboard is never empty.
-- Weekends move to Monday, and holidays and duplicate days are skipped.
INSERT IGNORE INTO leaves (user_id, leave_date, type)
SELECT u.id, d.leave_date, d.type
FROM (
    SELECT empid, type,
           DATE_ADD(day, INTERVAL CASE WEEKDAY(day) WHEN 5 THEN 2 WHEN 6 THEN 1 ELSE 0 END DAY) AS leave_date
    FROM (
        SELECT 'E101' AS empid, DATE_ADD(CURDATE(), INTERVAL 9 DAY) AS day, 'P' AS type UNION ALL
        SELECT 'E101', DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'P' UNION ALL
        SELECT 'E102', DATE_ADD(CURDATE(), INTERVAL 0 DAY), 'P' UNION ALL
        SELECT 'E102', DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'P' UNION ALL
        SELECT 'E102', DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'P' UNION ALL
        SELECT 'E102', DATE_ADD(CURDATE(), INTERVAL 16 DAY), 'P' UNION ALL
        SELECT 'E102', DATE_ADD(CURDATE(), INTERVAL 17 DAY), 'P' UNION ALL
        SELECT 'E103', DATE_ADD(CURDATE(), INTERVAL 0 DAY), '1HF' UNION ALL
        SELECT 'E103', DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'P' UNION ALL
        SELECT 'E103', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'P' UNION ALL
        SELECT 'E103', DATE_ADD(CURDATE(), INTERVAL 8 DAY), 'P' UNION ALL
        SELECT 'E103', DATE_ADD(CURDATE(), INTERVAL 9 DAY), 'P' UNION ALL
        SELECT 'E104', DATE_ADD(CURDATE(), INTERVAL -6 DAY), 'U' UNION ALL
        SELECT 'E104', DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'P' UNION ALL
        SELECT 'E104', DATE_ADD(CURDATE(), INTERVAL 8 DAY), 'P' UNION ALL
        SELECT 'E105', DATE_ADD(CURDATE(), INTERVAL -14 DAY), 'P' UNION ALL
        SELECT 'E105', DATE_ADD(CURDATE(), INTERVAL -13 DAY), 'P' UNION ALL
        SELECT 'E105', DATE_ADD(CURDATE(), INTERVAL -12 DAY), 'P' UNION ALL
        SELECT 'E105', DATE_ADD(CURDATE(), INTERVAL 2 DAY), '2HF' UNION ALL
        SELECT 'E105', DATE_ADD(CURDATE(), INTERVAL 21 DAY), 'P' UNION ALL
        SELECT 'E105', DATE_ADD(CURDATE(), INTERVAL 22 DAY), 'P' UNION ALL
        SELECT 'E106', DATE_ADD(CURDATE(), INTERVAL -2 DAY), 'U' UNION ALL
        SELECT 'E106', DATE_ADD(CURDATE(), INTERVAL -1 DAY), 'U' UNION ALL
        SELECT 'E106', DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'P' UNION ALL
        SELECT 'E106', DATE_ADD(CURDATE(), INTERVAL 8 DAY), 'P' UNION ALL
        SELECT 'E106', DATE_ADD(CURDATE(), INTERVAL 9 DAY), 'P' UNION ALL
        SELECT 'E107', DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'P' UNION ALL
        SELECT 'E107', DATE_ADD(CURDATE(), INTERVAL 8 DAY), '1HF' UNION ALL
        SELECT 'E107', DATE_ADD(CURDATE(), INTERVAL 24 DAY), '1HF' UNION ALL
        SELECT 'E108', DATE_ADD(CURDATE(), INTERVAL -9 DAY), 'P' UNION ALL
        SELECT 'E108', DATE_ADD(CURDATE(), INTERVAL 0 DAY), 'U' UNION ALL
        SELECT 'E108', DATE_ADD(CURDATE(), INTERVAL 13 DAY), 'P'
    ) raw
) d
JOIN users u ON u.empid = d.empid
LEFT JOIN holidays h ON h.holiday_date = d.leave_date
WHERE h.holiday_date IS NULL;
