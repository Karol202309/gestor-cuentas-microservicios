-- Create accounts table
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL UNIQUE,
    account_type VARCHAR(20) NOT NULL,
    initial_balance DECIMAL(19, 2) NOT NULL,
    current_balance DECIMAL(19, 2) NOT NULL,
    status BOOLEAN NOT NULL,
    customer_id BIGINT NOT NULL
);

-- Create movements table
CREATE TABLE IF NOT EXISTS movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movement_date TIMESTAMP NOT NULL,
    movement_type VARCHAR(20) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    balance DECIMAL(19, 2) NOT NULL,
    account_id BIGINT NOT NULL,
    FOREIGN KEY (account_id) REFERENCES accounts(id)
);

-- Insert sample data for accounts
INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, customer_id)
VALUES ('478758', 'SAVINGS', 2000.00, 2000.00, TRUE, 1);

INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, customer_id)
VALUES ('225487', 'CHECKING', 100.00, 100.00, TRUE, 2);

INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, customer_id)
VALUES ('495878', 'SAVINGS', 0.00, 0.00, TRUE, 3);

INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, customer_id)
VALUES ('496825', 'SAVINGS', 540.00, 540.00, TRUE, 2);

