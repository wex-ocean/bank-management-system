# Bank Management System

A Java Swing ATM banking application with account signup, card/PIN sign-in, deposits, withdrawals, Fast Cash, balance enquiry, PIN changes, and mini statements.

## Requirements

- JDK 26
- Maven
- MySQL

## Database setup

Run this SQL in MySQL Workbench to create a fresh database and the tables used by the application:

```sql
CREATE DATABASE bank_management_system;
USE bank_management_system;

CREATE TABLE signup (
    form_no BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    father_name VARCHAR(100),
    dob VARCHAR(20),
    gender VARCHAR(20),
    email VARCHAR(100),
    marital_status VARCHAR(20),
    address VARCHAR(255),
    city VARCHAR(50),
    pincode VARCHAR(20),
    state VARCHAR(50),
    religion VARCHAR(50),
    category VARCHAR(30),
    income VARCHAR(30),
    education VARCHAR(50),
    occupation VARCHAR(50),
    pan_number VARCHAR(20),
    nid_number VARCHAR(30),
    senior_citizen VARCHAR(3),
    existing_account VARCHAR(3)
) ENGINE=InnoDB;

CREATE TABLE signupthree (
    form_no BIGINT PRIMARY KEY,
    account_type VARCHAR(40) NOT NULL,
    card_number CHAR(16) NOT NULL UNIQUE,
    pin CHAR(4) NOT NULL,
    facility VARCHAR(255) NOT NULL,
    CONSTRAINT fk_signupthree_signup
        FOREIGN KEY (form_no) REFERENCES signup(form_no)
) ENGINE=InnoDB;

CREATE TABLE login (
    form_no BIGINT PRIMARY KEY,
    card_number CHAR(16) NOT NULL UNIQUE,
    pin CHAR(4) NOT NULL,
    CONSTRAINT fk_login_signupthree
        FOREIGN KEY (form_no) REFERENCES signupthree(form_no)
) ENGINE=InnoDB;

CREATE TABLE bank (
    transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    form_no BIGINT NOT NULL,
    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'FAST_CASH') NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    transaction_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_bank_amount CHECK (amount > 0),
    CONSTRAINT fk_bank_signupthree
        FOREIGN KEY (form_no) REFERENCES signupthree(form_no),
    INDEX idx_bank_form_time (form_no, transaction_time)
) ENGINE=InnoDB;
```

Run the setup script only for a new, empty database. If the tables already exist, do not run the `CREATE TABLE` statements again; check their columns with `DESCRIBE table_name;`.

## Build and run

1. Open the project in an IDE with Maven support and allow Maven to download the dependencies in `pom.xml`.
2. Set the database environment variables in the IDE run configuration if your MySQL settings differ from the defaults:
   - `BMS_DB_URL` (default: `jdbc:mysql://localhost:3306/bank_management_system`)
   - `BMS_DB_USER` (default: `root`)
   - `BMS_DB_PASSWORD`
3. Build with `mvn clean package`.
4. Run `bank.management.system.Login`.

## Security note

This is a learning project, not production banking software. PINs are currently stored as plain text; use secure password hashing and appropriate security controls before handling real accounts or financial data.
