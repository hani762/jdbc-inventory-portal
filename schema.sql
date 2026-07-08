-- SQL Schema for Inventory & Accounts Portal
CREATE DATABASE IF NOT EXISTS inventory_db;
USE inventory_db;

-- 1. Users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(50) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'CUSTOMER'))
);

-- 2. Inventory table
CREATE TABLE IF NOT EXISTS inventory (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL CHECK (quantity >= 0)
);

-- 3. Transactions table (Tracks user purchases)
CREATE TABLE IF NOT EXISTS transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    total_price DECIMAL(10,2) NOT NULL,
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES inventory(id) ON DELETE CASCADE
);

-- Seed default accounts
-- Admin login: admin / admin123
-- Customer login: customer / customer123
INSERT INTO users (username, password, role) 
SELECT 'admin', 'admin123', 'ADMIN' 
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, password, role) 
SELECT 'customer', 'customer123', 'CUSTOMER' 
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'customer');

-- Seed default inventory items
INSERT INTO inventory (name, price, quantity) 
SELECT 'Mechanical Keyboard', 2499.00, 15 
WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE name = 'Mechanical Keyboard');

INSERT INTO inventory (name, price, quantity) 
SELECT 'Wireless Gaming Mouse', 1299.00, 30 
WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE name = 'Wireless Gaming Mouse');

INSERT INTO inventory (name, price, quantity) 
SELECT '27-inch IPS Monitor', 14500.00, 10 
WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE name = '27-inch IPS Monitor');
