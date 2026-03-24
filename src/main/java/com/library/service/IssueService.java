package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.IssueDAO;
import com.library.model.Book;
import com.library.model.Issue;

import java.util.List;

public class IssueService {
    private final IssueDAO issueDAO = new IssueDAO();
    private final BookDAO bookDAO = new BookDAO();

    public boolean issueBook(Issue issue) {
        Book book = bookDAO.getById(issue.getBookId());
        if (book == null || book.getAvailableCopies() <= 0) {
            return false;
        }
        boolean issued = issueDAO.issueBook(issue);
        if (issued) {
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            bookDAO.updateBook(book);
        }
        return issued;
    }

    public boolean returnBook(int issueId, int bookId) {
        boolean returned = issueDAO.returnBook(issueId);
        if (returned) {
            Book book = bookDAO.getById(bookId);
            if (book != null) {
                book.setAvailableCopies(book.getAvailableCopies() + 1);
                bookDAO.updateBook(book);
            }
        }
        return returned;
    }

    public List<Issue> getActiveIssues() {
        return issueDAO.getActiveIssues();
    }

    public List<Issue> getAllIssues() {
        return issueDAO.getAllIssues();
    }

    public List<Issue> getOverdueIssues() {
        return issueDAO.getOverdueIssues();
    }

    public int getActiveCount() {
        return issueDAO.getActiveCount();
    }

    public int getOverdueCount() {
        return issueDAO.getOverdueCount();
    }
}
