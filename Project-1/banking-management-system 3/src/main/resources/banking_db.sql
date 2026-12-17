

CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;

CREATE TABLE IF NOT EXISTS customers (
    customer_id   INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    phone         VARCHAR(15)  NOT NULL
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number BIGINT        PRIMARY KEY,
    customer_id    INT           NOT NULL,
    account_type   VARCHAR(20)   NOT NULL,
    balance        DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_date   DATE          NOT NULL,
    CONSTRAINT uq_customer_account_type UNIQUE (customer_id, account_type),
    CONSTRAINT fk_accounts_customer FOREIGN KEY (customer_id) REFERENCES customers (customer_id),
    CONSTRAINT chk_accounts_balance CHECK (balance >= 0),
    CONSTRAINT chk_accounts_type    CHECK (account_type IN ('Savings', 'Current'))
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id        INT AUTO_INCREMENT PRIMARY KEY,
    account_number        BIGINT        NOT NULL,
    transaction_type      VARCHAR(20)   NOT NULL,
    amount                DECIMAL(12,2) NOT NULL,
    transaction_reference VARCHAR(50)   NOT NULL,
    transaction_date      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_txn_account FOREIGN KEY (account_number) REFERENCES accounts (account_number),
    INDEX idx_txn_account (account_number),
    INDEX idx_txn_reference (transaction_reference)
);

-- For an existing database, CREATE TABLE IF NOT EXISTS does not change the table.
-- First review any duplicate accounts (do not delete accounts with balances/history):
-- SELECT customer_id, account_type, COUNT(*) AS account_count
-- FROM accounts GROUP BY customer_id, account_type HAVING COUNT(*) > 1;
-- After resolving duplicates safely, run this ONCE if the constraint is missing:
-- ALTER TABLE accounts ADD CONSTRAINT uq_customer_account_type UNIQUE (customer_id, account_type);
