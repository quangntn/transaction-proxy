-- Tạo database
CREATE DATABASE async_demo;
-- Kết nối đến database
-- Tạo bảng users
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    created_at TIMESTAMP,
    processed BOOLEAN DEFAULT FALSE
);

-- Tạo index để tăng performance
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_processed ON users(processed);
-- Kiểm tra bảng đã tạo

CREATE UNIQUE INDEX ux_users_username
ON users (username);

CREATE UNIQUE INDEX ux_users_email
ON users (email);
