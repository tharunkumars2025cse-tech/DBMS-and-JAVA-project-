-- ====================================================================
-- HOSTEL COMPLAINT MANAGEMENT SYSTEM
-- Database Schema and Sample Data
-- Database: hostel_complaint_db
-- ====================================================================

CREATE DATABASE IF NOT EXISTS hostel_complaint_db;
USE hostel_complaint_db;

-- --------------------------------------------------------------------
-- 1. USERS TABLE
-- --------------------------------------------------------------------
DROP TABLE IF EXISTS complaints;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'ADMIN') NOT NULL,
    student_id VARCHAR(30) UNIQUE,
    student_name VARCHAR(100),
    hostel_block VARCHAR(30),
    room_number VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- --------------------------------------------------------------------
-- 2. COMPLAINTS TABLE
-- --------------------------------------------------------------------
CREATE TABLE complaints (
    complaint_id INT PRIMARY KEY AUTO_INCREMENT,
    complaint_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    student_id VARCHAR(30) NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    hostel_block VARCHAR(30) NOT NULL,
    room_number VARCHAR(20) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    status ENUM('OPEN', 'IN_PROGRESS', 'RESOLVED', 'REJECTED') DEFAULT 'OPEN',
    resolution_note TEXT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_student_id (student_id),
    INDEX idx_status (status),
    INDEX idx_category (category)
);

-- --------------------------------------------------------------------
-- 3. SEED DATA - DEFAULT USERS
-- Passwords are encrypted using BCrypt
-- admin / warden: admin123 / warden123 -> $2a$10$/66miL8xRBOL8g8c2FVhb.oSRIOJBW2JG0stAzgcR26.JG4J4NeWi
-- student1..4:    student123          -> $2a$10$hgDizURVqYgQ/IY3VVaNuePdqGqYUafoCGrz8TYhfkyp4QQ3saype
-- --------------------------------------------------------------------

-- Admin / Warden Accounts
INSERT INTO users (username, password, role, student_id, student_name, hostel_block, room_number)
VALUES 
('admin', '$2a$10$/66miL8xRBOL8g8c2FVhb.oSRIOJBW2JG0stAzgcR26.JG4J4NeWi', 'ADMIN', 'ADM001', 'Chief Warden Sharma', 'Main Office', 'Admin-01'),
('warden', '$2a$10$kKgVw/lFFrggbw3chMEPQe6ZoVSqeWkGRaD6j8800Obz/UFWfB5dy', 'ADMIN', 'ADM002', 'Assoc. Warden Joseph', 'Block A & B Office', 'Admin-02');

-- Student Accounts
INSERT INTO users (username, password, role, student_id, student_name, hostel_block, room_number)
VALUES 
('student1', '$2a$10$hgDizURVqYgQ/IY3VVaNuePdqGqYUafoCGrz8TYhfkyp4QQ3saype', 'STUDENT', 'STU101', 'Rahul Sharma', 'Block A', '102'),
('student2', '$2a$10$hgDizURVqYgQ/IY3VVaNuePdqGqYUafoCGrz8TYhfkyp4QQ3saype', 'STUDENT', 'STU102', 'Priya Patel', 'Block B', '205'),
('student3', '$2a$10$hgDizURVqYgQ/IY3VVaNuePdqGqYUafoCGrz8TYhfkyp4QQ3saype', 'STUDENT', 'STU103', 'Amit Kumar', 'Block A', '310'),
('student4', '$2a$10$hgDizURVqYgQ/IY3VVaNuePdqGqYUafoCGrz8TYhfkyp4QQ3saype', 'STUDENT', 'STU104', 'Sneha Reddy', 'Block C', '412');

-- --------------------------------------------------------------------
-- 4. SEED DATA - INITIAL COMPLAINTS
-- --------------------------------------------------------------------
INSERT INTO complaints (complaint_date, student_id, student_name, hostel_block, room_number, category, description, status, resolution_note)
VALUES
(NOW() - INTERVAL 3 DAY, 'STU101', 'Rahul Sharma', 'Block A', '102', 'Electricity', 'Ceiling fan regulator is broken and rotating at high speed constantly.', 'RESOLVED', 'Electrician replaced the fan regulator with a new unit on 22-Nov.'),
(NOW() - INTERVAL 2 DAY, 'STU101', 'Rahul Sharma', 'Block A', '102', 'Water Supply', 'Bathroom tap leaking continuously, causing water wastage.', 'IN_PROGRESS', 'Plumber assigned. Work scheduled for tomorrow morning.'),
(NOW() - INTERVAL 1 DAY, 'STU102', 'Priya Patel', 'Block B', '205', 'Wi-Fi', 'Wi-Fi access point in corridor 2nd floor disconnecting frequently.', 'OPEN', NULL),
(NOW() - INTERVAL 1 DAY, 'STU103', 'Amit Kumar', 'Block A', '310', 'Room Maintenance', 'Window latch broken, window rattles loudly in the wind.', 'OPEN', NULL),
(NOW() - INTERVAL 4 DAY, 'STU104', 'Sneha Reddy', 'Block C', '412', 'Cleanliness', 'Corridor dustbin overflowed and requires immediate clearance.', 'RESOLVED', 'Sanitation staff cleared and sanitized the area.'),
(NOW() - INTERVAL 5 DAY, 'STU102', 'Priya Patel', 'Block B', '205', 'Noise', 'Loud music from adjacent common room past 11:00 PM.', 'REJECTED', 'Verbal warning issued; complaint closed as not a structural defect.');
