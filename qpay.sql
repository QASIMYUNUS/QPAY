CREATE DATABASE IF NOT EXISTS qpay;
USE qpay;

CREATE TABLE IF NOT EXISTS customers (
                                         id INT AUTO_INCREMENT PRIMARY KEY,
                                         name VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(25) NOT NULL
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
                                     id INT AUTO_INCREMENT PRIMARY KEY,
                                     username VARCHAR(40) NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    role ENUM('ADMIN', 'CUSTOMER') NOT NULL,
    customer_id INT UNIQUE,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS accounts (
                                        account_no VARCHAR(40) PRIMARY KEY,
    customer_id INT NOT NULL,
    account_type ENUM('SAVINGS', 'CURRENT') NOT NULL,
    balance DECIMAL(15,2) NOT NULL DEFAULT 0,
    status ENUM('ACTIVE', 'FROZEN', 'CLOSED') DEFAULT 'ACTIVE',
    minimum_balance DECIMAL(15,2) DEFAULT 0,
    interest_rate DECIMAL(5,2) DEFAULT 0,
    overdraft_limit DECIMAL(15,2) DEFAULT 0,
    overdraft_fee DECIMAL(15,2) DEFAULT 0,
    FOREIGN KEY (customer_id) REFERENCES customers(id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transactions (
                                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                            account_no VARCHAR(40) NOT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    resulting_balance DECIMAL(15,2) NOT NULL,
    counterparty VARCHAR(40),
    transfer_ref VARCHAR(40),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_no) REFERENCES accounts(account_no),
    FOREIGN KEY (counterparty) REFERENCES accounts(account_no)
    ) ENGINE=InnoDB;