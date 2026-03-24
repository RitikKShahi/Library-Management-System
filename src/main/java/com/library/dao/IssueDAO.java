package com.library.dao;

import com.library.db.DatabaseConnection;
import com.library.model.Issue;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IssueDAO {

    public boolean issueBook(Issue issue) {
        String sql = "INSERT INTO issues (book_id, member_id, issue_date, due_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, issue.getBookId());
            ps.setInt(2, issue.getMemberId());
            ps.setDate(3, Date.valueOf(issue.getIssueDate()));
            ps.setDate(4, Date.valueOf(issue.getDueDate()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean returnBook(int issueId) {
        String sql = "UPDATE issues SET return_date = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(LocalDate.now()));
            ps.setInt(2, issueId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Issue> getActiveIssues() {
        return getIssues("SELECT i.*, b.title AS book_title, m.name AS member_name " +
                "FROM issues i JOIN books b ON i.book_id = b.id JOIN members m ON i.member_id = m.id " +
                "WHERE i.return_date IS NULL ORDER BY i.due_date");
    }

    public List<Issue> getAllIssues() {
        return getIssues("SELECT i.*, b.title AS book_title, m.name AS member_name " +
                "FROM issues i JOIN books b ON i.book_id = b.id JOIN members m ON i.member_id = m.id " +
                "ORDER BY i.issue_date DESC");
    }

    public List<Issue> getOverdueIssues() {
        return getIssues("SELECT i.*, b.title AS book_title, m.name AS member_name " +
                "FROM issues i JOIN books b ON i.book_id = b.id JOIN members m ON i.member_id = m.id " +
                "WHERE i.return_date IS NULL AND i.due_date < CURDATE() ORDER BY i.due_date");
    }

    public int getActiveCount() {
        String sql = "SELECT COUNT(*) FROM issues WHERE return_date IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getOverdueCount() {
        String sql = "SELECT COUNT(*) FROM issues WHERE return_date IS NULL AND due_date < CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private List<Issue> getIssues(String sql) {
        List<Issue> issues = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                issues.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return issues;
    }

    private Issue mapRow(ResultSet rs) throws SQLException {
        Issue issue = new Issue();
        issue.setId(rs.getInt("id"));
        issue.setBookId(rs.getInt("book_id"));
        issue.setMemberId(rs.getInt("member_id"));
        issue.setIssueDate(rs.getDate("issue_date").toLocalDate());
        issue.setDueDate(rs.getDate("due_date").toLocalDate());
        Date returnDate = rs.getDate("return_date");
        if (returnDate != null) {
            issue.setReturnDate(returnDate.toLocalDate());
        }
        issue.setBookTitle(rs.getString("book_title"));
        issue.setMemberName(rs.getString("member_name"));
        return issue;
    }
}
