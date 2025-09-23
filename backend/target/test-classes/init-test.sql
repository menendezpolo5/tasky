-- Test database initialization script
-- This script is used by TestContainers for integration tests

-- Create test database if not exists
CREATE DATABASE IF NOT EXISTS testdb;
USE testdb;

-- Create test users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create test tasks table
CREATE TABLE IF NOT EXISTS tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    assigned_user_id BIGINT NOT NULL,
    FOREIGN KEY (assigned_user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Insert test data
INSERT INTO users (username, email, password) VALUES 
('testuser', 'test@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi'),
('admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi');

INSERT INTO tasks (title, description, status, assigned_user_id) VALUES 
('Test Task 1', 'This is a test task', 'PENDING', 1),
('Test Task 2', 'Another test task', 'IN_PROGRESS', 1),
('Test Task 3', 'Completed test task', 'COMPLETED', 2);
