CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

CREATE TABLE IF NOT EXISTS authors (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    nationality VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS books (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    title     VARCHAR(200) NOT NULL,
    isbn      VARCHAR(20) UNIQUE NOT NULL,
    author_id INT NOT NULL,
    available BOOLEAN DEFAULT TRUE,
    deleted_at DATETIME DEFAULT NULL,
    FOREIGN KEY (author_id) REFERENCES authors(id)
);

CREATE TABLE IF NOT EXISTS loans (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    book_id       INT NOT NULL,
    borrower_name VARCHAR(100) NOT NULL,
    loan_date     DATE NOT NULL,
    return_date   DATE,
    FOREIGN KEY (book_id) REFERENCES books(id)
);
