-- ================================================
-- SCRIPT DE BASE DE DATOS - MICROSERVICIOS
-- Sistema de Gestión Bancaria
-- ================================================

-- ================================================
-- MICROSERVICIO: CUSTOMERS
-- ================================================

-- Tabla: persons
CREATE TABLE IF NOT EXISTS persons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(20),
    identification VARCHAR(50) NOT NULL UNIQUE,
    address VARCHAR(255),
    phone VARCHAR(20)
);

-- Tabla: customers
CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    person_id BIGINT NOT NULL,
    password VARCHAR(255) NOT NULL,
    status BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (person_id) REFERENCES persons(id) ON DELETE CASCADE
);

-- ================================================
-- MICROSERVICIO: ACCOUNTS
-- ================================================

-- Tabla: accounts
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(50) NOT NULL UNIQUE,
    account_type VARCHAR(20) NOT NULL CHECK (account_type IN ('SAVINGS', 'CHECKING')),
    initial_balance DECIMAL(19, 2) NOT NULL,
    current_balance DECIMAL(19, 2) NOT NULL,
    status BOOLEAN NOT NULL DEFAULT TRUE,
    customer_id BIGINT NOT NULL
);

-- Tabla: movements
CREATE TABLE IF NOT EXISTS movements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movement_date TIMESTAMP NOT NULL,
    movement_type VARCHAR(20) NOT NULL CHECK (movement_type IN ('CREDIT', 'DEBIT')),
    amount DECIMAL(19, 2) NOT NULL,
    balance DECIMAL(19, 2) NOT NULL,
    account_id BIGINT NOT NULL,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);

-- ================================================
-- DATOS DE PRUEBA - CUSTOMERS
-- ================================================

-- Insertar personas
INSERT INTO persons (name, gender, identification, address, phone)
VALUES ('Jose Lema', 'Male', '1234567890', 'Otavalo sn y principal', '098254785');

INSERT INTO persons (name, gender, identification, address, phone)
VALUES ('Marianela Montalvo', 'Female', '0987654321', 'Amazonas y NNUU', '097548965');

INSERT INTO persons (name, gender, identification, address, phone)
VALUES ('Juan Osorio', 'Male', '1122334455', '13 junio y Equinoccial', '098874587');

-- Insertar clientes (asumiendo que el password está hasheado, aquí se muestra en texto plano por simplicidad)
INSERT INTO customers (person_id, password, status)
VALUES (1, '1234', TRUE);

INSERT INTO customers (person_id, password, status)
VALUES (2, '5678', TRUE);

INSERT INTO customers (person_id, password, status)
VALUES (3, '1245', TRUE);

-- ================================================
-- DATOS DE PRUEBA - ACCOUNTS
-- ================================================

-- Insertar cuentas (customer_id debe coincidir con los IDs de la tabla customers)
INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, customer_id)
VALUES ('478758', 'SAVINGS', 2000.00, 2000.00, TRUE, 1);

INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, customer_id)
VALUES ('225487', 'CHECKING', 100.00, 100.00, TRUE, 2);

INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, customer_id)
VALUES ('495878', 'SAVINGS', 0.00, 0.00, TRUE, 3);

INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, customer_id)
VALUES ('496825', 'SAVINGS', 540.00, 540.00, TRUE, 2);

-- Nueva cuenta para Jose Lema
INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, customer_id)
VALUES ('585545', 'CHECKING', 1000.00, 1000.00, TRUE, 1);

-- ================================================
-- DATOS DE PRUEBA - MOVEMENTS
-- ================================================

-- Movimientos para la cuenta 478758 (Jose Lema - Ahorros)
-- Retiro de 575
INSERT INTO movements (movement_date, movement_type, amount, balance, account_id)
VALUES ('2022-02-10 10:00:00', 'DEBIT', 575.00, 1425.00, 1);

-- Movimientos para la cuenta 225487 (Marianela Montalvo - Corriente)
-- Depósito de 600
INSERT INTO movements (movement_date, movement_type, amount, balance, account_id)
VALUES ('2022-02-10 11:00:00', 'CREDIT', 600.00, 700.00, 2);

-- Movimientos para la cuenta 495878 (Juan Osorio - Ahorros)
-- Depósito de 150
INSERT INTO movements (movement_date, movement_type, amount, balance, account_id)
VALUES ('2022-02-08 09:00:00', 'CREDIT', 150.00, 150.00, 3);

-- Movimientos para la cuenta 496825 (Marianela Montalvo - Ahorros)
-- Retiro de 540 (deja la cuenta en 0)
INSERT INTO movements (movement_date, movement_type, amount, balance, account_id)
VALUES ('2022-02-08 14:00:00', 'DEBIT', 540.00, 0.00, 4);

-- ================================================
-- ACTUALIZAR SALDOS ACTUALES DESPUÉS DE MOVIMIENTOS
-- ================================================

UPDATE accounts SET current_balance = 1425.00 WHERE account_number = '478758';
UPDATE accounts SET current_balance = 700.00 WHERE account_number = '225487';
UPDATE accounts SET current_balance = 150.00 WHERE account_number = '495878';
UPDATE accounts SET current_balance = 0.00 WHERE account_number = '496825';

-- ================================================
-- ÍNDICES PARA MEJORAR RENDIMIENTO
-- ================================================

-- Índices para la tabla accounts
CREATE INDEX IF NOT EXISTS idx_accounts_customer ON accounts(customer_id);
CREATE INDEX IF NOT EXISTS idx_accounts_number ON accounts(account_number);
CREATE INDEX IF NOT EXISTS idx_accounts_status ON accounts(status);

-- Índices para la tabla movements
CREATE INDEX IF NOT EXISTS idx_movements_account ON movements(account_id);
CREATE INDEX IF NOT EXISTS idx_movements_date ON movements(movement_date);
CREATE INDEX IF NOT EXISTS idx_movements_type ON movements(movement_type);

-- Índices para la tabla customers
CREATE INDEX IF NOT EXISTS idx_customers_person ON customers(person_id);
CREATE INDEX IF NOT EXISTS idx_customers_status ON customers(status);

-- Índices para la tabla persons
CREATE INDEX IF NOT EXISTS idx_persons_identification ON persons(identification);

-- ================================================
-- CONSULTAS DE VERIFICACIÓN
-- ================================================

-- Verificar datos insertados
SELECT 'Personas' AS tabla, COUNT(*) AS registros FROM persons
UNION ALL
SELECT 'Clientes', COUNT(*) FROM customers
UNION ALL
SELECT 'Cuentas', COUNT(*) FROM accounts
UNION ALL
SELECT 'Movimientos', COUNT(*) FROM movements;

-- Reporte de ejemplo: Estado de cuenta de Marianela Montalvo
SELECT
    p.name AS cliente,
    p.identification,
    a.account_number AS numero_cuenta,
    a.account_type AS tipo,
    a.initial_balance AS saldo_inicial,
    m.movement_date AS fecha,
    m.movement_type AS tipo_movimiento,
    m.amount AS valor,
    m.balance AS saldo_disponible
FROM
    persons p
    INNER JOIN customers c ON p.id = c.person_id
    INNER JOIN accounts a ON c.id = a.customer_id
    LEFT JOIN movements m ON a.id = m.account_id
WHERE
    c.id = 2
    AND m.movement_date BETWEEN '2022-02-01' AND '2022-02-28'
ORDER BY
    a.account_number, m.movement_date DESC;

-- ================================================
-- FIN DEL SCRIPT
-- ================================================

