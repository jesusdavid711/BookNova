/*1.Create the database*/
CREATE DATABASE booknova_db;
USE booknova_db;

-- 2. Tabla BOOK (Libros)
CREATE TABLE Book (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) UNIQUE NOT NULL,       -- Requisito: ISBN único [cite: 40]
    title VARCHAR(255) NOT NULL,
    author VARCHAR(100),
    category VARCHAR(50),                   -- Requisito del enunciado [cite: 34]
    reference_price DECIMAL(10, 2),         -- Requisito del enunciado [cite: 34]
    total_copies INT NOT NULL,              -- ejemplares Totales [cite: 38]
    stock INT NOT NULL DEFAULT 0,           -- ejemplares Disponibles [cite: 38]
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME
);
-- 3. Tabla PARTNER (Socios)
CREATE TABLE Partner (
    partner_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    identification VARCHAR(20) UNIQUE NOT NULL, 
    is_active BOOLEAN DEFAULT TRUE,             
    loan_limit INT DEFAULT 3                    
);

-- 4. Tabla USER (Usuarios del Sistema para Login)
CREATE TABLE User (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ASISTENTE',  -- Roles: ADMIN / ASISTENTE [cite: 45]
    is_active BOOLEAN DEFAULT TRUE,
    created_at DATETIME
);

-- 5. Tabla LOAN (Préstamos)
CREATE TABLE Loan (
    loan_id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    partner_id INT NOT NULL,
    loan_date DATE NOT NULL,
    due_date DATE NOT NULL,                 
    return_date DATE,                       
    penalty_amount DECIMAL(10, 2) DEFAULT 0.00, 
    
    FOREIGN KEY (book_id) REFERENCES Book(book_id),
    FOREIGN KEY (partner_id) REFERENCES Partner(partner_id)
);
SELECT user, host, plugin FROM mysql.user WHERE user='root';
INSERT INTO User (username, password, role, is_active) VALUES ('admin_user', 'pass123', 'ADMIN', TRUE);