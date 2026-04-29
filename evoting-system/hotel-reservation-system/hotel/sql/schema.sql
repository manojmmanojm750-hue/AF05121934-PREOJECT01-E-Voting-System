-- ======================================================
-- Hotel Reservation System - Database Schema
-- Compatible with MySQL 8+ / MariaDB
-- ======================================================

CREATE DATABASE IF NOT EXISTS hotel_db;
USE hotel_db;

-- ----------------------------
-- Rooms Table
-- ----------------------------
CREATE TABLE IF NOT EXISTS rooms (
    room_id        INT AUTO_INCREMENT PRIMARY KEY,
    room_type      VARCHAR(50)    NOT NULL,                    -- e.g. SINGLE, DOUBLE, SUITE
    price_per_day  DECIMAL(10,2)  NOT NULL,
    status         VARCHAR(20)    NOT NULL DEFAULT 'AVAILABLE' -- AVAILABLE | OCCUPIED | MAINTENANCE
);

-- ----------------------------
-- Customers Table
-- ----------------------------
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    phone       VARCHAR(20)  NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    id_proof    VARCHAR(50)  NOT NULL                          -- e.g. passport / national id
);

-- ----------------------------
-- Reservations Table
-- ----------------------------
CREATE TABLE IF NOT EXISTS reservations (
    reservation_id  INT AUTO_INCREMENT PRIMARY KEY,
    customer_id     INT  NOT NULL,
    room_id         INT  NOT NULL,
    check_in_date   DATE NOT NULL,
    check_out_date  DATE NOT NULL,
    actual_check_in  TIMESTAMP NULL,
    actual_check_out TIMESTAMP NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'BOOKED',     -- BOOKED | CHECKED_IN | CHECKED_OUT | CANCELLED
    CONSTRAINT fk_res_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE,
    CONSTRAINT fk_res_room     FOREIGN KEY (room_id)     REFERENCES rooms(room_id)         ON DELETE CASCADE,
    CONSTRAINT chk_dates       CHECK (check_out_date > check_in_date)
);

-- ----------------------------
-- Bills Table
-- ----------------------------
CREATE TABLE IF NOT EXISTS bills (
    bill_id        INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id INT  NOT NULL UNIQUE,
    room_charges   DECIMAL(10,2) NOT NULL,
    extra_charges  DECIMAL(10,2) NOT NULL DEFAULT 0,
    total_amount   DECIMAL(10,2) NOT NULL,
    payment_status VARCHAR(20)   NOT NULL DEFAULT 'PENDING',   -- PENDING | PAID
    generated_at   TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bill_res FOREIGN KEY (reservation_id) REFERENCES reservations(reservation_id) ON DELETE CASCADE
);

-- ----------------------------
-- Sample Rooms (optional)
-- ----------------------------
INSERT INTO rooms (room_type, price_per_day, status) VALUES
    ('SINGLE',  1500.00, 'AVAILABLE'),
    ('SINGLE',  1500.00, 'AVAILABLE'),
    ('DOUBLE',  2500.00, 'AVAILABLE'),
    ('DOUBLE',  2500.00, 'AVAILABLE'),
    ('SUITE',   5000.00, 'AVAILABLE'),
    ('SUITE',   5000.00, 'AVAILABLE');
