-- Create Accounts Table
CREATE TABLE accounts (
    acc_no BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact BIGINT NOT NULL,
    address VARCHAR(255),
    balance DOUBLE DEFAULT 0
);

-- Create Transactions Table
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    acc_no BIGINT,
    type ENUM('DEPOSIT', 'WITHDRAW', 'TRANSFER-IN', 'TRANSFER-OUT') NOT NULL,
    amount DOUBLE NOT NULL,
    date_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (acc_no) REFERENCES accounts(acc_no) ON DELETE CASCADE
);
