CREATE DATABASE IF NOT EXISTS bigdata_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE bigdata_demo;

CREATE TABLE IF NOT EXISTS order_data (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50),
    customer_name VARCHAR(50),
    product_category VARCHAR(50),
    product_name VARCHAR(100),
    order_amount DECIMAL(10,2),
    order_date DATE,
    province VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS order_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stat_type VARCHAR(30),
    stat_name VARCHAR(50),
    stat_value DECIMAL(10,2),
    stat_date DATE
);
