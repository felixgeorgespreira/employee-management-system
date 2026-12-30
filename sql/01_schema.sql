-- ============================================================
-- Company 'Z' Employee Management System - employeeData schema
-- CSc 3350 Fall 2026 - Group Project
--
-- Creates every table the application uses. Safe to run on a new
-- server or on the employeeData database from class: existing
-- tables are kept (CREATE TABLE IF NOT EXISTS).
-- ============================================================

CREATE DATABASE IF NOT EXISTS employeeData;
USE employeeData;

-- ---------------- original employeeData tables ----------------

CREATE TABLE IF NOT EXISTS employees (
    empid     INT           NOT NULL AUTO_INCREMENT,
    Fname     VARCHAR(65)   NOT NULL,
    Lname     VARCHAR(65)   NOT NULL,
    email     VARCHAR(65),
    HireDate  DATE,
    Salary    DECIMAL(10,2) NOT NULL,
    SSN       VARCHAR(12),
    PRIMARY KEY (empid)
);

CREATE TABLE IF NOT EXISTS job_titles (
    job_title_id  INT          NOT NULL,
    job_title     VARCHAR(125) NOT NULL,
    PRIMARY KEY (job_title_id)
);

CREATE TABLE IF NOT EXISTS division (
    ID            INT          NOT NULL,
    Name          VARCHAR(100) NOT NULL,
    city          VARCHAR(50),
    addressLine1  VARCHAR(50),
    addressLine2  VARCHAR(50),
    state         VARCHAR(50),
    country       VARCHAR(50),
    postalCode    VARCHAR(15),
    PRIMARY KEY (ID)
);

CREATE TABLE IF NOT EXISTS employee_job_titles (
    empid         INT NOT NULL,
    job_title_id  INT NOT NULL,
    PRIMARY KEY (empid),
    CONSTRAINT fk_ejt_employee FOREIGN KEY (empid) REFERENCES employees (empid),
    CONSTRAINT fk_ejt_title    FOREIGN KEY (job_title_id) REFERENCES job_titles (job_title_id)
);

CREATE TABLE IF NOT EXISTS employee_division (
    empid   INT NOT NULL,
    div_ID  INT NOT NULL,
    PRIMARY KEY (empid),
    CONSTRAINT fk_ed_employee FOREIGN KEY (empid) REFERENCES employees (empid),
    CONSTRAINT fk_ed_division FOREIGN KEY (div_ID) REFERENCES division (ID)
);

CREATE TABLE IF NOT EXISTS payroll (
    payID        INT          NOT NULL AUTO_INCREMENT,
    pay_date     DATE         NOT NULL,
    earnings     DECIMAL(8,2) NOT NULL,
    fed_tax      DECIMAL(7,2),
    fed_med      DECIMAL(7,2),
    fed_SS       DECIMAL(7,2),
    state_tax    DECIMAL(7,2),
    retire_401k  DECIMAL(7,2),
    health_care  DECIMAL(7,2),
    empid        INT          NOT NULL,
    PRIMARY KEY (payID),
    CONSTRAINT fk_payroll_employee FOREIGN KEY (empid) REFERENCES employees (empid)
);

-- New employees get their empid from MySQL (no searching for a free id).
-- If employees already existed without AUTO_INCREMENT, this adds it.
SET FOREIGN_KEY_CHECKS = 0;
ALTER TABLE employees MODIFY empid INT NOT NULL AUTO_INCREMENT;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------- 3NF tables (deliverable 10/15) ----------------

CREATE TABLE IF NOT EXISTS states (
    stateID     INT     NOT NULL AUTO_INCREMENT,
    state_abbr  CHAR(2) NOT NULL,
    PRIMARY KEY (stateID),
    CONSTRAINT uq_states_abbr UNIQUE (state_abbr)
);

CREATE TABLE IF NOT EXISTS cities (
    cityID     INT          NOT NULL AUTO_INCREMENT,
    city_name  VARCHAR(100) NOT NULL,
    PRIMARY KEY (cityID)
);

CREATE TABLE IF NOT EXISTS addresses (
    empid    INT          NOT NULL,
    street   VARCHAR(100) NOT NULL,
    cityID   INT          NOT NULL,
    stateID  INT          NOT NULL,
    zip      VARCHAR(10)  NOT NULL,
    PRIMARY KEY (empid),
    CONSTRAINT fk_addresses_employee FOREIGN KEY (empid)
        REFERENCES employees (empid) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_addresses_city  FOREIGN KEY (cityID)  REFERENCES cities (cityID),
    CONSTRAINT fk_addresses_state FOREIGN KEY (stateID) REFERENCES states (stateID)
);

CREATE TABLE IF NOT EXISTS demographics (
    empid                     INT          NOT NULL,
    DOB                       DATE         NOT NULL,
    mobile_phone              VARCHAR(15),
    emergency_contact_name    VARCHAR(100),
    emergency_contact_mobile  VARCHAR(15),
    PRIMARY KEY (empid),
    CONSTRAINT fk_demographics_employee FOREIGN KEY (empid)
        REFERENCES employees (empid) ON DELETE CASCADE ON UPDATE CASCADE
);

-- ---------------- application logins (PT-4) ----------------
-- Replaces the shared MySQL root login. Passwords are stored as
-- salted SHA-256 hashes (64 hex chars) - never in plain text.

CREATE TABLE IF NOT EXISTS user_accounts (
    user_id          INT          NOT NULL AUTO_INCREMENT,
    username         VARCHAR(50)  NOT NULL,
    password_hash    CHAR(64)     NOT NULL,
    salt             CHAR(32)     NOT NULL,
    role             ENUM('HR_ADMIN', 'EMPLOYEE') NOT NULL,
    empid            INT          NULL,
    failed_attempts  INT          NOT NULL DEFAULT 0,
    locked_until     DATETIME     NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT uq_user_accounts_username UNIQUE (username),
    CONSTRAINT uq_user_accounts_empid    UNIQUE (empid),
    CONSTRAINT fk_user_accounts_employee FOREIGN KEY (empid)
        REFERENCES employees (empid) ON DELETE CASCADE
);

-- ---------------- indexes for the searches and reports ----------------
-- (CREATE INDEX fails if the index already exists; ignore that error on a re-run)

CREATE INDEX idx_employees_name     ON employees (Lname, Fname);
CREATE INDEX idx_employees_ssn      ON employees (SSN);
CREATE INDEX idx_employees_hiredate ON employees (HireDate);
CREATE INDEX idx_employees_salary   ON employees (Salary);
CREATE INDEX idx_payroll_emp_date   ON payroll (empid, pay_date);
CREATE INDEX idx_payroll_date       ON payroll (pay_date);
CREATE INDEX idx_addresses_cityID   ON addresses (cityID);
CREATE INDEX idx_addresses_stateID  ON addresses (stateID);
CREATE INDEX idx_cities_name        ON cities (city_name);
CREATE INDEX idx_demographics_DOB   ON demographics (DOB);
