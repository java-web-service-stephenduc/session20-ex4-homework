-- Database creation
CREATE DATABASE IF NOT EXISTS db_01 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_01;

-- Table structures (matching Hibernate entity mappings)
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS student_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token_string VARCHAR(1000) NOT NULL UNIQUE,
    is_revoked BOOLEAN NOT NULL DEFAULT FALSE,
    is_expired BOOLEAN NOT NULL DEFAULT FALSE,
    student_id BIGINT NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    total_lessons INT NOT NULL
);

CREATE TABLE IF NOT EXISTS enrollments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    lessons_completed INT NOT NULL,
    enrolled_date DATETIME NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

-- Seed initial data
-- Password for student: password123 (BCrypt hash)
INSERT IGNORE INTO students (id, email, password, full_name, is_active) VALUES 
(1, 'student@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John Doe', TRUE);

INSERT IGNORE INTO courses (id, title, total_lessons) VALUES 
(1, 'Java Programming', 10),
(2, 'Spring Boot Advanced', 12),
(3, 'Database Design', 8);

INSERT IGNORE INTO enrollments (id, student_id, course_id, lessons_completed, enrolled_date) VALUES 
(1, 1, 1, 10, DATE_SUB(NOW(), INTERVAL 2 MONTH)),
(2, 1, 2, 6, DATE_SUB(NOW(), INTERVAL 1 MONTH)),
(3, 1, 3, 8, DATE_SUB(NOW(), INTERVAL 2 WEEK));
