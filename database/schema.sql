-- Also created automatically by the app at startup (AppInit). Run manually only if you prefer.
CREATE DATABASE IF NOT EXISTS certverify;
USE certverify;
CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(150) NOT NULL, email VARCHAR(190) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL, role VARCHAR(20) NOT NULL, approved BOOLEAN NOT NULL DEFAULT FALSE);
CREATE TABLE IF NOT EXISTS certificates (
  id INT AUTO_INCREMENT PRIMARY KEY, certificate_id VARCHAR(40) NOT NULL UNIQUE, student_name VARCHAR(150) NOT NULL,
  roll_no VARCHAR(50) NOT NULL, course VARCHAR(150) NOT NULL, grade VARCHAR(30) NOT NULL, issue_date VARCHAR(10) NOT NULL,
  sha256_hash CHAR(64) NOT NULL UNIQUE, file_path VARCHAR(100) NOT NULL, status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
  institution_id INT NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (institution_id) REFERENCES users(id));
CREATE TABLE IF NOT EXISTS verification_logs (
  id INT AUTO_INCREMENT PRIMARY KEY, certificate_id VARCHAR(40) NULL, uploaded_hash CHAR(64) NULL,
  result VARCHAR(20) NOT NULL, ai_notes TEXT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
-- Seed users (admin@example.com / Admin@12345, institution@example.com / Inst@12345) are inserted by AppInit with BCrypt hashes.
