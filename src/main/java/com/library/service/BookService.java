package com.library.service;

import com.library.dao.BookDAO;
import com.library.model.Book;

import java.util.List;

public class BookService {
    private final BookDAO bookDAO = new BookDAO();

    public List<Book> getAllBooks() {
        return bookDAO.getAllBooks();
    }

    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBooks();
        }
        return bookDAO.searchBooks(keyword.trim());
    }

    public Book getById(int id) {
        return bookDAO.getById(id);
    }

    public boolean addBook(Book book) {
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) return false;
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) return false;
        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) return false;
        if (book.getTotalCopies() < 1) return false;
        return bookDAO.addBook(book);
    }

    public boolean updateBook(Book book) {
        return bookDAO.updateBook(book);
    }

    public boolean deleteBook(int id) {
        return bookDAO.deleteBook(id);
    }

    public int getTotalCount() {
        return bookDAO.getTotalCount();
    }
}
