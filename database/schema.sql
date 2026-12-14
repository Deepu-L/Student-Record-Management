-- ==========================================================
-- Student Record Management System - MySQL Database Script
-- ==========================================================

CREATE DATABASE IF NOT EXISTS srms_db;
USE srms_db;

CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usn VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    gender VARCHAR(20) NOT NULL,
    department VARCHAR(80) NOT NULL,
    semester INT NOT NULL,
    date_of_birth DATE NOT NULL,
    address VARCHAR(255) NOT NULL,
    subject1_marks INT,
    subject2_marks INT,
    subject3_marks INT,
    subject4_marks INT,
    subject5_marks INT
);

-- Sample initial student records (safe to re-run with INSERT IGNORE)
INSERT IGNORE INTO students
    (usn, full_name, email, phone_number, gender, department, semester, date_of_birth, address, subject1_marks, subject2_marks, subject3_marks, subject4_marks, subject5_marks)
VALUES
    ('1RV23CS001', 'Aarav Sharma', 'aarav.sharma@college.edu', '9876543210', 'Male', 'Computer Science', 4, '2004-05-14', '42 Indiranagar, Bengaluru, Karnataka', 88, 92, 85, 90, 87),
    ('1RV23CS018', 'Diya Nair', 'diya.nair@college.edu', '9845012345', 'Female', 'Computer Science', 4, '2004-09-22', '15 Jayanagar 4th Block, Bengaluru, Karnataka', 94, 89, 91, 95, 90),
    ('1RV23EC007', 'Rohan Kulkarni', 'rohan.kulkarni@college.edu', '9900112233', 'Male', 'Electronics & Communication', 3, '2005-01-10', '88 Malleswaram, Bengaluru, Karnataka', 76, 81, 74, 79, 82),
    ('1RV22IS012', 'Meera Krishnan', 'meera.krishnan@college.edu', '9740123987', 'Female', 'Information Science', 6, '2003-11-03', '21 Koramangala, Bengaluru, Karnataka', 85, 88, 84, 86, 89),
    ('1RV23ME005', 'Karthik Rao', 'karthik.rao@college.edu', '9611223344', 'Male', 'Mechanical Engineering', 4, '2004-07-19', '9 Rajajinagar, Bengaluru, Karnataka', 72, 68, 75, 70, 74);
