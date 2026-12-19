-- =====================================================================
-- Vehicle Service Management System - MySQL 8 Database Schema
-- Database: vehicle_service_db
-- =====================================================================

CREATE DATABASE IF NOT EXISTS vehicle_service_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE vehicle_service_db;

-- ---------------------------------------------------------------------
-- 1. roles
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(150),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 2. users
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(25),
    role_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id),
    INDEX idx_users_role (role_id),
    INDEX idx_users_active (active)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 3. employees (mechanics, receptionists, managers, admins)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_code VARCHAR(30) NOT NULL UNIQUE,
    user_id BIGINT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(25) NOT NULL,
    designation VARCHAR(80) NOT NULL,
    specialization VARCHAR(120),
    hire_date DATE NOT NULL,
    salary DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_employees_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_employees_designation (designation),
    INDEX idx_employees_active (active)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 4. customers
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_code VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) UNIQUE,
    phone VARCHAR(25) NOT NULL UNIQUE,
    address VARCHAR(255),
    city VARCHAR(80),
    state VARCHAR(80),
    postal_code VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_customers_name (full_name),
    INDEX idx_customers_phone (phone)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 5. vehicles
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS vehicles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_code VARCHAR(30) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    registration_number VARCHAR(30) NOT NULL UNIQUE,
    make VARCHAR(60) NOT NULL,
    model VARCHAR(60) NOT NULL,
    manufacture_year INT NOT NULL,
    vehicle_type VARCHAR(30) NOT NULL,
    fuel_type VARCHAR(30) NOT NULL,
    vin_chassis_number VARCHAR(50) UNIQUE,
    color VARCHAR(30),
    current_mileage INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_vehicles_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT chk_vehicles_year CHECK (manufacture_year >= 1950 AND manufacture_year <= 2100),
    CONSTRAINT chk_vehicles_mileage CHECK (current_mileage >= 0),
    INDEX idx_vehicles_customer (customer_id),
    INDEX idx_vehicles_reg (registration_number)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 6. service_categories
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS service_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(300),
    base_charge DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    estimated_hours DECIMAL(5, 2) NOT NULL DEFAULT 1.00,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_sc_charge CHECK (base_charge >= 0),
    CONSTRAINT chk_sc_hours CHECK (estimated_hours >= 0),
    INDEX idx_sc_active (active)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 7. service_bookings
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS service_bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_code VARCHAR(30) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    service_category_id BIGINT NOT NULL,
    assigned_mechanic_id BIGINT NULL,
    booking_date DATE NOT NULL,
    preferred_time_slot VARCHAR(30),
    complaint_description VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    odometer_reading INT,
    created_by_user_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_bookings_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_bookings_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    CONSTRAINT fk_bookings_category FOREIGN KEY (service_category_id) REFERENCES service_categories(id),
    CONSTRAINT fk_bookings_mechanic FOREIGN KEY (assigned_mechanic_id) REFERENCES employees(id) ON DELETE SET NULL,
    CONSTRAINT fk_bookings_created_by FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT chk_booking_status CHECK (status IN ('PENDING', 'ASSIGNED', 'IN_PROGRESS', 'COMPLETED', 'DELIVERED')),
    INDEX idx_bookings_date (booking_date),
    INDEX idx_bookings_status (status),
    INDEX idx_bookings_customer (customer_id),
    INDEX idx_bookings_vehicle (vehicle_id),
    INDEX idx_bookings_mechanic (assigned_mechanic_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 8. job_cards
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS job_cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_card_number VARCHAR(30) NOT NULL UNIQUE,
    booking_id BIGINT NOT NULL UNIQUE,
    mechanic_id BIGINT NULL,
    diagnosis_notes TEXT,
    work_performed TEXT,
    service_charge DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    labor_hours DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'ASSIGNED',
    started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    delivered_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_jobcards_booking FOREIGN KEY (booking_id) REFERENCES service_bookings(id),
    CONSTRAINT fk_jobcards_mechanic FOREIGN KEY (mechanic_id) REFERENCES employees(id) ON DELETE SET NULL,
    CONSTRAINT chk_jobcard_status CHECK (status IN ('PENDING', 'ASSIGNED', 'IN_PROGRESS', 'COMPLETED', 'DELIVERED')),
    CONSTRAINT chk_jobcard_charge CHECK (service_charge >= 0),
    INDEX idx_jobcards_mechanic (mechanic_id),
    INDEX idx_jobcards_status (status)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 9. spare_parts
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS spare_parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    part_code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    brand VARCHAR(80),
    category VARCHAR(80),
    unit_price DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    stock_quantity INT NOT NULL DEFAULT 0,
    reorder_level INT NOT NULL DEFAULT 5,
    supplier_name VARCHAR(120),
    location_bin VARCHAR(40),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_parts_price CHECK (unit_price >= 0),
    CONSTRAINT chk_parts_stock CHECK (stock_quantity >= 0),
    CONSTRAINT chk_parts_reorder CHECK (reorder_level >= 0),
    INDEX idx_parts_name (name),
    INDEX idx_parts_stock (stock_quantity),
    INDEX idx_parts_active (active)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 10. job_card_parts
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS job_card_parts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_card_id BIGINT NOT NULL,
    spare_part_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    total_price DECIMAL(12, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_jcp_job_card FOREIGN KEY (job_card_id) REFERENCES job_cards(id) ON DELETE CASCADE,
    CONSTRAINT fk_jcp_spare_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id),
    CONSTRAINT chk_jcp_qty CHECK (quantity > 0),
    CONSTRAINT chk_jcp_unit_price CHECK (unit_price >= 0),
    INDEX idx_jcp_job_card (job_card_id),
    INDEX idx_jcp_part (spare_part_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 11. inventory_transactions
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS inventory_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    spare_part_id BIGINT NOT NULL,
    job_card_id BIGINT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    quantity INT NOT NULL,
    quantity_before INT NOT NULL,
    quantity_after INT NOT NULL,
    reference_note VARCHAR(255),
    performed_by_user_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inv_tx_part FOREIGN KEY (spare_part_id) REFERENCES spare_parts(id),
    CONSTRAINT fk_inv_tx_job_card FOREIGN KEY (job_card_id) REFERENCES job_cards(id) ON DELETE SET NULL,
    CONSTRAINT fk_inv_tx_user FOREIGN KEY (performed_by_user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT chk_inv_tx_type CHECK (transaction_type IN ('STOCK_IN', 'STOCK_OUT', 'ADJUSTMENT', 'RETURN')),
    CONSTRAINT chk_inv_tx_qty CHECK (quantity > 0),
    INDEX idx_inv_tx_part (spare_part_id),
    INDEX idx_inv_tx_type (transaction_type),
    INDEX idx_inv_tx_created (created_at)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 12. invoices
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS invoices (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(30) NOT NULL UNIQUE,
    job_card_id BIGINT NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    service_charges DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    parts_charges DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    subtotal DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    discount_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    tax_rate DECIMAL(5, 2) NOT NULL DEFAULT 18.00,
    tax_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    paid_amount DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    notes VARCHAR(500),
    issued_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    due_date DATE,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_invoices_job_card FOREIGN KEY (job_card_id) REFERENCES job_cards(id),
    CONSTRAINT fk_invoices_customer FOREIGN KEY (customer_id) REFERENCES customers(id),
    CONSTRAINT fk_invoices_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id),
    CONSTRAINT chk_invoice_status CHECK (payment_status IN ('UNPAID', 'PARTIAL', 'PAID')),
    CONSTRAINT chk_invoice_totals CHECK (subtotal >= 0 AND tax_amount >= 0 AND total_amount >= 0 AND paid_amount >= 0),
    INDEX idx_invoices_customer (customer_id),
    INDEX idx_invoices_vehicle (vehicle_id),
    INDEX idx_invoices_status (payment_status),
    INDEX idx_invoices_issued (issued_at)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- 13. payments
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_reference VARCHAR(40) NOT NULL UNIQUE,
    invoice_id BIGINT NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    payment_method VARCHAR(20) NOT NULL,
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    transaction_id VARCHAR(100),
    notes VARCHAR(300),
    recorded_by_user_id BIGINT NULL,
    CONSTRAINT fk_payments_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id),
    CONSTRAINT fk_payments_user FOREIGN KEY (recorded_by_user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT chk_payment_method CHECK (payment_method IN ('CASH', 'CARD', 'UPI', 'BANK_TRANSFER')),
    CONSTRAINT chk_payment_amount CHECK (amount > 0),
    INDEX idx_payments_invoice (invoice_id),
    INDEX idx_payments_date (payment_date),
    INDEX idx_payments_method (payment_method)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- System Role Definitions (no dummy business records)
-- ---------------------------------------------------------------------
INSERT INTO roles (name, description) VALUES
    ('ROLE_ADMIN', 'Complete system access'),
    ('ROLE_RECEPTIONIST', 'Customer, vehicle, and booking management'),
    ('ROLE_MECHANIC', 'Assigned service jobs and job status updates'),
    ('ROLE_MANAGER', 'Reports, inventory, and business overview')
ON DUPLICATE KEY UPDATE description = VALUES(description);
