
-- SQL script to create database and citizens table for NADRA project
CREATE DATABASE IF NOT EXISTS nadra_db;
USE nadra_db;

CREATE TABLE IF NOT EXISTS citizens (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255),
  father_name VARCHAR(255),
  gender VARCHAR(20),
  dob VARCHAR(20),
  cnic VARCHAR(50) UNIQUE,
  address VARCHAR(500),
  nationality VARCHAR(100),
  issue_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  expiry_date TIMESTAMP NULL
);
