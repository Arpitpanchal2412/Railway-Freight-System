-- ==============================================================================
-- Automated Railway Freight Wagon Tracking & Demurrage Billing System
-- Database Schema: railway_freight_db
-- Compatibility: MySQL 8.0+
-- ==============================================================================

CREATE DATABASE IF NOT EXISTS `railway_freight_db`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `railway_freight_db`;

-- Drop tables in reverse foreign-key order to ensure clean idempotency
DROP TABLE IF EXISTS `payments`;
DROP TABLE IF EXISTS `invoices`;
DROP TABLE IF EXISTS `demurrage_charges`;
DROP TABLE IF EXISTS `demurrage_rates`;
DROP TABLE IF EXISTS `movements`;
DROP TABLE IF EXISTS `wagons`;
DROP TABLE IF EXISTS `stations`;
DROP TABLE IF EXISTS `users`;

-- ------------------------------------------------------------------------------
-- 1. Table: users
-- ------------------------------------------------------------------------------
CREATE TABLE `users` (
    `user_id` INT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password_hash` VARCHAR(255) NOT NULL,
    `full_name` VARCHAR(100) NOT NULL,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `phone` VARCHAR(20) DEFAULT NULL,
    `role` ENUM('ADMIN', 'OPERATOR') NOT NULL DEFAULT 'OPERATOR',
    `status` ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_users_role` (`role`),
    INDEX `idx_users_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------------------
-- 2. Table: stations
-- ------------------------------------------------------------------------------
CREATE TABLE `stations` (
    `station_id` INT AUTO_INCREMENT PRIMARY KEY,
    `station_code` VARCHAR(10) NOT NULL UNIQUE,
    `station_name` VARCHAR(100) NOT NULL,
    `location` VARCHAR(150) NOT NULL,
    `division` VARCHAR(50) NOT NULL,
    `zone` VARCHAR(50) NOT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_stations_code` (`station_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------------------
-- 3. Table: wagons
-- ------------------------------------------------------------------------------
CREATE TABLE `wagons` (
    `wagon_id` INT AUTO_INCREMENT PRIMARY KEY,
    `wagon_number` VARCHAR(30) NOT NULL UNIQUE,
    `wagon_type` VARCHAR(50) NOT NULL,
    `capacity_tonnes` DECIMAL(8,2) NOT NULL,
    `current_station_id` INT NULL,
    `status` ENUM('Available', 'In Transit', 'At Station', 'Under Loading', 'Under Unloading') NOT NULL DEFAULT 'Available',
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_wagon_station` FOREIGN KEY (`current_station_id`) 
        REFERENCES `stations` (`station_id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_wagons_number` (`wagon_number`),
    INDEX `idx_wagons_status` (`status`),
    INDEX `idx_wagons_type` (`wagon_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------------------
-- 4. Table: demurrage_rates
-- ------------------------------------------------------------------------------
CREATE TABLE `demurrage_rates` (
    `rate_id` INT AUTO_INCREMENT PRIMARY KEY,
    `wagon_type` VARCHAR(50) NOT NULL UNIQUE,
    `free_hours` DECIMAL(6,2) NOT NULL DEFAULT 8.00,
    `hourly_rate` DECIMAL(10,2) NOT NULL DEFAULT 150.00,
    `effective_date` DATE NOT NULL,
    `is_active` BOOLEAN NOT NULL DEFAULT TRUE,
    `updated_by` INT NULL,
    `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT `fk_rate_updated_user` FOREIGN KEY (`updated_by`) 
        REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_rates_type` (`wagon_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------------------
-- 5. Table: movements
-- ------------------------------------------------------------------------------
CREATE TABLE `movements` (
    `movement_id` INT AUTO_INCREMENT PRIMARY KEY,
    `wagon_id` INT NOT NULL,
    `source_station_id` INT NOT NULL,
    `destination_station_id` INT NOT NULL,
    `arrival_time` DATETIME NULL,
    `departure_time` DATETIME NULL,
    `status` ENUM('IN_TRANSIT', 'ARRIVED', 'DEPARTED') NOT NULL DEFAULT 'IN_TRANSIT',
    `operator_id` INT NULL,
    `remarks` TEXT DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_mov_wagon` FOREIGN KEY (`wagon_id`) 
        REFERENCES `wagons` (`wagon_id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_mov_src_stn` FOREIGN KEY (`source_station_id`) 
        REFERENCES `stations` (`station_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_mov_dest_stn` FOREIGN KEY (`destination_station_id`) 
        REFERENCES `stations` (`station_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_mov_operator` FOREIGN KEY (`operator_id`) 
        REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_mov_wagon` (`wagon_id`),
    INDEX `idx_mov_status` (`status`),
    INDEX `idx_mov_arrival` (`arrival_time`),
    INDEX `idx_mov_departure` (`departure_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------------------
-- 6. Table: demurrage_charges
-- ------------------------------------------------------------------------------
CREATE TABLE `demurrage_charges` (
    `charge_id` INT AUTO_INCREMENT PRIMARY KEY,
    `movement_id` INT NOT NULL UNIQUE,
    `wagon_id` INT NOT NULL,
    `station_id` INT NOT NULL,
    `arrival_time` DATETIME NOT NULL,
    `departure_time` DATETIME NOT NULL,
    `actual_hours` DECIMAL(10,2) NOT NULL,
    `permitted_free_hours` DECIMAL(6,2) NOT NULL,
    `chargeable_hours` DECIMAL(10,2) NOT NULL,
    `hourly_rate` DECIMAL(10,2) NOT NULL,
    `demurrage_amount` DECIMAL(12,2) NOT NULL,
    `calculation_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `calculated_by` INT NULL,
    CONSTRAINT `fk_charge_mov` FOREIGN KEY (`movement_id`) 
        REFERENCES `movements` (`movement_id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_charge_wagon` FOREIGN KEY (`wagon_id`) 
        REFERENCES `wagons` (`wagon_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_charge_station` FOREIGN KEY (`station_id`) 
        REFERENCES `stations` (`station_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT `fk_charge_user` FOREIGN KEY (`calculated_by`) 
        REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_charges_calc_time` (`calculation_time`),
    INDEX `idx_charges_wagon` (`wagon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------------------
-- 7. Table: invoices
-- ------------------------------------------------------------------------------
CREATE TABLE `invoices` (
    `invoice_id` INT AUTO_INCREMENT PRIMARY KEY,
    `invoice_number` VARCHAR(50) NOT NULL UNIQUE,
    `charge_id` INT NOT NULL UNIQUE,
    `customer_name` VARCHAR(150) NOT NULL,
    `customer_gst` VARCHAR(30) DEFAULT NULL,
    `demurrage_amount` DECIMAL(12,2) NOT NULL,
    `tax_rate` DECIMAL(5,2) NOT NULL DEFAULT 18.00,
    `tax_amount` DECIMAL(12,2) NOT NULL,
    `total_amount` DECIMAL(12,2) NOT NULL,
    `invoice_date` DATETIME NOT NULL,
    `payment_status` ENUM('PENDING', 'PAID', 'OVERDUE') NOT NULL DEFAULT 'PENDING',
    `generated_by` INT NULL,
    `pdf_path` VARCHAR(255) DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_inv_charge` FOREIGN KEY (`charge_id`) 
        REFERENCES `demurrage_charges` (`charge_id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_inv_user` FOREIGN KEY (`generated_by`) 
        REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_inv_number` (`invoice_number`),
    INDEX `idx_inv_status` (`payment_status`),
    INDEX `idx_inv_date` (`invoice_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ------------------------------------------------------------------------------
-- 8. Table: payments
-- ------------------------------------------------------------------------------
CREATE TABLE `payments` (
    `payment_id` INT AUTO_INCREMENT PRIMARY KEY,
    `invoice_id` INT NOT NULL,
    `payment_date` DATETIME NOT NULL,
    `amount_paid` DECIMAL(12,2) NOT NULL,
    `payment_mode` ENUM('NET_BANKING', 'UPI', 'NEFT_RTGS', 'CHEQUE', 'CASH') NOT NULL DEFAULT 'NET_BANKING',
    `transaction_reference` VARCHAR(100) NOT NULL UNIQUE,
    `status` ENUM('SUCCESS', 'PENDING', 'FAILED') NOT NULL DEFAULT 'SUCCESS',
    `recorded_by` INT NULL,
    `remarks` VARCHAR(255) DEFAULT NULL,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_pay_invoice` FOREIGN KEY (`invoice_id`) 
        REFERENCES `invoices` (`invoice_id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `fk_pay_user` FOREIGN KEY (`recorded_by`) 
        REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX `idx_pay_inv` (`invoice_id`),
    INDEX `idx_pay_status` (`status`),
    INDEX `idx_pay_date` (`payment_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ==============================================================================
-- SAMPLE INITIAL DATA
-- ==============================================================================

-- 1. Users (Passwords: 'admin123' for admin, 'operator123' for operators - hashed using BCrypt)
INSERT INTO `users` (`user_id`, `username`, `password_hash`, `full_name`, `email`, `phone`, `role`, `status`) VALUES
(1, 'admin', '$2a$10$zSTHzGJoHXbtnBmyhoEZxOViU6kBjXc3gzBQlTZ2Uusn.wxvxfPiq', 'Chief Freight Controller (Admin)', 'admin@indianrailways.gov.in', '9876543210', 'ADMIN', 'ACTIVE'),
(2, 'operator1', '$2a$10$pzNduRGI47H9QFnOGit6E.cL7bCxfhrdw6A8PmUznydOVVHzVJMR6', 'Rajesh Sharma (Station Operator)', 'rajesh.operator@indianrailways.gov.in', '9811223344', 'OPERATOR', 'ACTIVE'),
(3, 'operator2', '$2a$10$pzNduRGI47H9QFnOGit6E.cL7bCxfhrdw6A8PmUznydOVVHzVJMR6', 'Priya Verma (Freight Terminal Operator)', 'priya.operator@indianrailways.gov.in', '9822334455', 'OPERATOR', 'ACTIVE');

-- 2. Railway Stations
INSERT INTO `stations` (`station_id`, `station_code`, `station_name`, `location`, `division`, `zone`) VALUES
(1, 'NDLS', 'New Delhi Freight Yard', 'New Delhi, Delhi', 'Delhi', 'Northern Railway (NR)'),
(2, 'CSMT', 'Chhatrapati Shivaji Maharaj Terminus Yard', 'Mumbai, Maharashtra', 'Mumbai CR', 'Central Railway (CR)'),
(3, 'HWH', 'Howrah Goods Terminal', 'Kolkata, West Bengal', 'Howrah', 'Eastern Railway (ER)'),
(4, 'MAS', 'Chennai Central Freight Yard', 'Chennai, Tamil Nadu', 'Chennai', 'Southern Railway (SR)'),
(5, 'ADI', 'Ahmedabad Container Terminal', 'Ahmedabad, Gujarat', 'Ahmedabad', 'Western Railway (WR)'),
(6, 'DDU', 'Pt. Deen Dayal Upadhyaya Junction', 'Mughalsarai, Uttar Pradesh', 'Danapur', 'East Central Railway (ECR)');

-- 3. Demurrage Rates (Official Railway Freight Benchmarks)
INSERT INTO `demurrage_rates` (`rate_id`, `wagon_type`, `free_hours`, `hourly_rate`, `effective_date`, `is_active`, `updated_by`) VALUES
(1, 'Open (BOXN)', 9.00, 150.00, '2026-01-01', TRUE, 1),
(2, 'Covered (BCNA)', 8.00, 160.00, '2026-01-01', TRUE, 1),
(3, 'Tank (BTPN)', 6.00, 200.00, '2026-01-01', TRUE, 1),
(4, 'Flat (BRN)', 10.00, 140.00, '2026-01-01', TRUE, 1),
(5, 'Hopper (BOBRN)', 5.00, 220.00, '2026-01-01', TRUE, 1);

-- 4. Freight Wagons
INSERT INTO `wagons` (`wagon_id`, `wagon_number`, `wagon_type`, `capacity_tonnes`, `current_station_id`, `status`) VALUES
(1, 'BOXN-70492', 'Open (BOXN)', 58.81, 1, 'At Station'),
(2, 'BOXN-88124', 'Open (BOXN)', 60.00, 2, 'Under Loading'),
(3, 'BCNA-51209', 'Covered (BCNA)', 56.40, 3, 'At Station'),
(4, 'BCNA-99431', 'Covered (BCNA)', 57.00, NULL, 'In Transit'),
(5, 'BTPN-30421', 'Tank (BTPN)', 54.28, 5, 'Under Unloading'),
(6, 'BRN-44102', 'Flat (BRN)', 61.20, 6, 'Available'),
(7, 'BOBRN-12904', 'Hopper (BOBRN)', 59.50, 4, 'Available'),
(8, 'BOXN-33918', 'Open (BOXN)', 58.81, 1, 'Available');

-- 5. Movements
-- Movement 1: Completed movement with demurrage charged
INSERT INTO `movements` (`movement_id`, `wagon_id`, `source_station_id`, `destination_station_id`, `arrival_time`, `departure_time`, `status`, `operator_id`, `remarks`) VALUES
(1, 1, 6, 1, '2026-11-06 08:00:00', '2026-11-07 08:30:00', 'DEPARTED', 2, 'Coal rake unloading completed at NDLS siding.');

-- Movement 2: Active wagon currently dwelling at Howrah
INSERT INTO `movements` (`movement_id`, `wagon_id`, `source_station_id`, `destination_station_id`, `arrival_time`, `departure_time`, `status`, `operator_id`, `remarks`) VALUES
(2, 3, 2, 3, '2026-11-10 14:00:00', NULL, 'ARRIVED', 3, 'Fertilizer rake arrived at HWH freight shed. Unloading queued.');

-- Movement 3: Petroleum rake at Ahmedabad
INSERT INTO `movements` (`movement_id`, `wagon_id`, `source_station_id`, `destination_station_id`, `arrival_time`, `departure_time`, `status`, `operator_id`, `remarks`) VALUES
(3, 5, 1, 5, '2026-11-10 18:30:00', NULL, 'ARRIVED', 2, 'Diesel tank wagon undergoing decanting at IOCL terminal.');

-- Movement 4: In transit
INSERT INTO `movements` (`movement_id`, `wagon_id`, `source_station_id`, `destination_station_id`, `arrival_time`, `departure_time`, `status`, `operator_id`, `remarks`) VALUES
(4, 4, 3, 2, NULL, NULL, 'IN_TRANSIT', 3, 'Departed HWH towards CSMT, currently passing Nagpur section.');

-- Movement 5: Completed movement with demurrage
INSERT INTO `movements` (`movement_id`, `wagon_id`, `source_station_id`, `destination_station_id`, `arrival_time`, `departure_time`, `status`, `operator_id`, `remarks`) VALUES
(5, 7, 6, 4, '2026-11-07 10:00:00', '2026-11-08 04:00:00', 'DEPARTED', 2, 'Iron ore rake discharged at MAS terminal.');

-- 6. Demurrage Charges
-- For Movement 1: Actual: 24.50 hrs, Free: 9.00 hrs => Excess: 15.50 hrs * 150 = 2325.00
INSERT INTO `demurrage_charges` (`charge_id`, `movement_id`, `wagon_id`, `station_id`, `arrival_time`, `departure_time`, `actual_hours`, `permitted_free_hours`, `chargeable_hours`, `hourly_rate`, `demurrage_amount`, `calculation_time`, `calculated_by`) VALUES
(1, 1, 1, 1, '2026-11-06 08:00:00', '2026-11-07 08:30:00', 24.50, 9.00, 15.50, 150.00, 2325.00, '2026-11-07 08:31:00', 2);

-- For Movement 5: Actual: 18.00 hrs, Free: 5.00 hrs => Excess: 13.00 hrs * 220 = 2860.00
INSERT INTO `demurrage_charges` (`charge_id`, `movement_id`, `wagon_id`, `station_id`, `arrival_time`, `departure_time`, `actual_hours`, `permitted_free_hours`, `chargeable_hours`, `hourly_rate`, `demurrage_amount`, `calculation_time`, `calculated_by`) VALUES
(2, 5, 7, 4, '2026-11-07 10:00:00', '2026-11-08 04:00:00', 18.00, 5.00, 13.00, 220.00, 2860.00, '2026-11-08 04:02:00', 2);

-- 7. Invoices
INSERT INTO `invoices` (`invoice_id`, `invoice_number`, `charge_id`, `customer_name`, `customer_gst`, `demurrage_amount`, `tax_rate`, `tax_amount`, `total_amount`, `invoice_date`, `payment_status`, `generated_by`, `pdf_path`) VALUES
(1, 'INV-2026-0001', 1, 'Adani Logistics Ltd', '07AAAAA1234A1Z5', 2325.00, 18.00, 418.50, 2743.50, '2026-11-07 09:00:00', 'PAID', 2, NULL),
(2, 'INV-2026-0002', 2, 'UltraTech Cement Rail Siding', '33BBBBB5678B2Z4', 2860.00, 18.00, 514.80, 3374.80, '2026-11-08 05:00:00', 'PENDING', 2, NULL);

-- 8. Payments
INSERT INTO `payments` (`payment_id`, `invoice_id`, `payment_date`, `amount_paid`, `payment_mode`, `transaction_reference`, `status`, `recorded_by`, `remarks`) VALUES
(1, 1, '2026-11-07 14:15:00', 2743.50, 'NEFT_RTGS', 'NEFT20261107009412', 'SUCCESS', 2, 'Settlement received via RTGS Bank of Baroda');
