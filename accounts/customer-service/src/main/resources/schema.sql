-- Create customers table
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    gender VARCHAR(50) NOT NULL,
    age INT NOT NULL,
    identification VARCHAR(255) NOT NULL UNIQUE,
    address VARCHAR(500) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    status BOOLEAN NOT NULL DEFAULT TRUE
);

-- Create index on identification for faster lookups
CREATE INDEX IF NOT EXISTS idx_identification ON customers(identification);

