-- Library Management System Schema

CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- Books table
CREATE TABLE IF NOT EXISTS books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    isbn VARCHAR(20) UNIQUE NOT NULL,
    genre VARCHAR(100),
    total_copies INT NOT NULL DEFAULT 1,
    available_copies INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Members table
CREATE TABLE IF NOT EXISTS members (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    join_date DATE DEFAULT (CURRENT_DATE),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Issues table
CREATE TABLE IF NOT EXISTS issues (
    id INT AUTO_INCREMENT PRIMARY KEY,
    book_id INT NOT NULL,
    member_id INT NOT NULL,
    issue_date DATE DEFAULT (CURRENT_DATE),
    due_date DATE NOT NULL,
    return_date DATE NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
);

-- Librarian profile table
CREATE TABLE IF NOT EXISTS librarian (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(100) DEFAULT 'Librarian'
);

-- Seed data
INSERT INTO librarian (name, email, phone, role) VALUES
('Admin', 'admin@library.com', '9876543210', 'Head Librarian');

INSERT INTO books (title, author, isbn, genre, total_copies, available_copies) VALUES
('The Great Gatsby', 'F. Scott Fitzgerald', '978-0743273565', 'Fiction', 3, 3),
('To Kill a Mockingbird', 'Harper Lee', '978-0061120084', 'Fiction', 2, 2),
('1984', 'George Orwell', '978-0451524935', 'Dystopian', 4, 4),
('Pride and Prejudice', 'Jane Austen', '978-0141439518', 'Romance', 2, 2),
('The Catcher in the Rye', 'J.D. Salinger', '978-0316769488', 'Fiction', 3, 3),
('Data Structures and Algorithms', 'Robert Lafore', '978-0672324536', 'Technology', 5, 5),
('Clean Code', 'Robert C. Martin', '978-0132350884', 'Technology', 2, 2),
('Design Patterns', 'Gang of Four', '978-0201633610', 'Technology', 1, 1);

INSERT INTO members (name, email, phone) VALUES
('Ritik Shahi', 'ritik@example.com', '9876543211'),
('Priya Sharma', 'priya@example.com', '9876543212'),
('Amit Kumar', 'amit@example.com', '9876543213');
