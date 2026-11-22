-- =========================================================================
-- Campus Bus Pass Data Persistence Engineering System
-- Database Schema Definition & Initial Seed Data
-- Target Database: MySQL 8.x
-- =========================================================================

CREATE DATABASE IF NOT EXISTS campus_bus_db;
USE campus_bus_db;

-- -------------------------------------------------------------------------
-- 1. Bus Pass Table (Primary persistence entity for CO5 Part B)
-- -------------------------------------------------------------------------
DROP TABLE IF EXISTS bus_pass;
CREATE TABLE bus_pass (
    pass_id VARCHAR(32) NOT NULL,
    register_number VARCHAR(32) NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    route_number INT NOT NULL,
    boarding_stop VARCHAR(100) NOT NULL,
    validity_date DATE NOT NULL,
    amount_paid DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_bus_pass PRIMARY KEY (pass_id),
    CONSTRAINT chk_amount_positive CHECK (amount_paid >= 0.00)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_bus_pass_route ON bus_pass(route_number);
CREATE INDEX idx_bus_pass_regno ON bus_pass(register_number);

-- -------------------------------------------------------------------------
-- 2. Student Table (For Generic DAO pattern demonstration - Task A3)
-- -------------------------------------------------------------------------
DROP TABLE IF EXISTS students;
CREATE TABLE students (
    student_id VARCHAR(32) NOT NULL,
    register_number VARCHAR(32) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    cgpa DECIMAL(4, 2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_students PRIMARY KEY (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -------------------------------------------------------------------------
-- 3. Digital Wallets Table (For ACID Transaction demonstration - Task A5 / B3)
-- -------------------------------------------------------------------------
DROP TABLE IF EXISTS wallets;
CREATE TABLE wallets (
    wallet_id VARCHAR(32) NOT NULL,
    wallet_name VARCHAR(50) NOT NULL UNIQUE,
    balance DECIMAL(10, 2) NOT NULL,
    last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_wallets PRIMARY KEY (wallet_id),
    CONSTRAINT chk_wallet_balance CHECK (balance >= 0.00)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -------------------------------------------------------------------------
-- 4. User Accounts Table (For SQL Injection demonstration - Task A5 / B2)
-- -------------------------------------------------------------------------
DROP TABLE IF EXISTS user_accounts;
CREATE TABLE user_accounts (
    user_id VARCHAR(32) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,
    role VARCHAR(30) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_user_accounts PRIMARY KEY (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -------------------------------------------------------------------------
-- Seed Data Initialization
-- -------------------------------------------------------------------------

-- Initial Digital Wallets: Hostel Wallet (₹2,500) and Canteen Wallet (₹1,000)
INSERT INTO wallets (wallet_id, wallet_name, balance) VALUES
('W_HOSTEL', 'Hostel Wallet', 2500.00),
('W_CANTEEN', 'Canteen Wallet', 1000.00);

-- Initial Accounts for SQL Injection Testing
INSERT INTO user_accounts (user_id, username, password_hash, role) VALUES
('U101', 'admin', 'Admin@2026Secure!', 'ADMINISTRATOR'),
('U102', 'student1', 'StudentPass#123', 'STUDENT'),
('U103', 'officer', 'TransportOfficer99', 'STAFF');

-- Initial Student Records for DAO Testing
INSERT INTO students (student_id, register_number, full_name, department, email, cgpa) VALUES
('S101', 'RA2411003010001', 'Aarav Sharma', 'Computer Science', 'aarav@simats.edu', 8.85),
('S102', 'RA2411003010002', 'Diya Patel', 'Electronics', 'diya@simats.edu', 9.15),
('S103', 'RA2411003010003', 'Kavya Sundaram', 'Information Tech', 'kavya@simats.edu', 8.60);

-- Sample Initial Bus Passes
INSERT INTO bus_pass (pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid) VALUES
('P1001', 'RA2411003010001', 'Aarav Sharma', 104, 'Tambaram', '2026-12-31', 18500.00),
('P1003', 'RA2411003010003', 'Kavya Sundaram', 104, 'Chromepet', '2026-12-31', 17000.00);
