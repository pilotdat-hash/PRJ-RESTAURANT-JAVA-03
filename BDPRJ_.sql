SET FOREIGN_KEY_CHECKS = 0;
DROP DATABASE IF EXISTS hn_k24_cntt5_restaurant;
CREATE DATABASE hn_k24_cntt5_restaurant;
USE hn_k24_cntt5_restaurant;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('MANAGER', 'CUSTOMER', 'CHEF') NOT NULL,
    status ENUM('ACTIVE', 'BANNED') DEFAULT 'ACTIVE'
);

CREATE TABLE categories (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE menu_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE dining_tables (
    id INT AUTO_INCREMENT PRIMARY KEY,
    table_name VARCHAR(50) NOT NULL,
    status ENUM('AVAILABLE', 'OCCUPIED') DEFAULT 'AVAILABLE'
);

CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT,
    table_id INT NOT NULL,
    total_amount DECIMAL(10, 2) DEFAULT 0.00,
    status ENUM('OPEN', 'COMPLETED', 'CANCELLED') DEFAULT 'OPEN',
    order_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES users(id),
    FOREIGN KEY (table_id) REFERENCES dining_tables(id)
);

CREATE TABLE order_details (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    menu_item_id INT NOT NULL,
    quantity INT NOT NULL,
    price_at_order DECIMAL(10, 2) NOT NULL,
    item_status ENUM('PENDING', 'COOKING', 'READY', 'SERVED') DEFAULT 'PENDING',
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (menu_item_id) REFERENCES menu_items(id)
);

SET FOREIGN_KEY_CHECKS = 1;


INSERT INTO users (username, password_hash, role) VALUES 
('admin', '123456', 'MANAGER'), 
('chef1', '123456', 'CHEF'),
('khach', '123456', 'CUSTOMER');

INSERT INTO categories (id, name) VALUES (1, 'Khai vị'), (2, 'Món chính'), (3, 'Đồ uống');

INSERT INTO menu_items (category_id, name, price) VALUES 
(1, 'Súp gà', 35000), (2, 'Phở bò', 65000), (3, 'Cafe', 25000);

INSERT INTO dining_tables (table_name) VALUES ('Bàn 01'), ('Bàn 02'), ('Bàn 03'), ('Bàn 04'), ('Bàn 05');