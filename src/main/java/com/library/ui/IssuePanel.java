package com.library.ui;

import com.library.model.Book;
import com.library.model.Issue;
import com.library.model.Member;
import com.library.service.BookService;
import com.library.service.IssueService;
import com.library.service.MemberService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class IssuePanel extends JPanel {

    private final IssueService issueService = new IssueService();
    private final BookService bookService = new BookService();
    private final MemberService memberService = new MemberService();
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterCombo;

    public IssuePanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(40, 40, 40));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        initComponents();
    }

    private void initComponents() {
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel header = new JLabel("Book Issues");
        header.setFont(new Font("SansSerif", Font.BOLD, 26));
        header.setForeground(new Color(230, 230, 240));
        headerPanel.add(header, BorderLayout.WEST);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionsPanel.setOpaque(false);

        filterCombo = new JComboBox<>(new String[]{"Active Issues", "Overdue", "All Issues"});
        filterCombo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        filterCombo.addActionListener(e -> refreshData());
        actionsPanel.add(filterCombo);

        JButton issueBtn = createStyledButton("+ Issue Book", new Color(79, 130, 255));
        issueBtn.addActionListener(e -> showIssueDialog());
        actionsPanel.add(issueBtn);

        headerPanel.add(actionsPanel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Book", "Member", "Issue Date", "Due Date", "Return Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(40, 40, 40));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom - Return button
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomPanel.setOpaque(false);

        JButton returnBtn = createStyledButton("Return Book", new Color(72, 199, 142));
        returnBtn.addActionListener(e -> returnBook());
        bottomPanel.add(returnBtn);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void showIssueDialog() {
        List<Book> books = bookService.getAllBooks();
        List<Member> members = memberService.getAllMembers();

        if (books.isEmpty() || members.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please add books and members first.", "Cannot Issue", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Filter only books with available copies
        List<Book> availableBooks = books.stream()
            .filter(b -> b.getAvailableCopies() > 0)
            .toList();

        if (availableBooks.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No books available for issuing.", "No Copies", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<Book> bookCombo = new JComboBox<>(availableBooks.toArray(new Book[0]));
        JComboBox<Member> memberCombo = new JComboBox<>(members.toArray(new Member[0]));
        JSpinner daysSpinner = new JSpinner(new SpinnerNumberModel(14, 1, 90, 1));

        Object[] fields = {
            "Book:", bookCombo,
            "Member:", memberCombo,
            "Due in (days):", daysSpinner
        };

        int result = JOptionPane.showConfirmDialog(this, fields, "Issue Book", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            Book selectedBook = (Book) bookCombo.getSelectedItem();
            Member selectedMember = (Member) memberCombo.getSelectedItem();
            int days = (int) daysSpinner.getValue();

            Issue issue = new Issue(selectedBook.getId(), selectedMember.getId(), LocalDate.now().plusDays(days));
            if (issueService.issueBook(issue)) {
                refreshData();
                JOptionPane.showMessageDialog(this, "Book issued successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to issue book.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void returnBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an issue to return.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = (String) tableModel.getValueAt(row, 6);
        if ("Returned".equals(status)) {
            JOptionPane.showMessageDialog(this, "This book is already returned.", "Already Returned", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int issueId = (int) tableModel.getValueAt(row, 0);
        String bookTitle = (String) tableModel.getValueAt(row, 1);

        // We need the book ID — find it from the issue
        List<Issue> allIssues = issueService.getAllIssues();
        int bookId = -1;
        for (Issue i : allIssues) {
            if (i.getId() == issueId) {
                bookId = i.getBookId();
                break;
            }
        }

        if (bookId < 0) return;

        int confirm = JOptionPane.showConfirmDialog(this,
            "Return \"" + bookTitle + "\"?",
            "Confirm Return", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (issueService.returnBook(issueId, bookId)) {
                refreshData();
                JOptionPane.showMessageDialog(this, "Book returned successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        String filter = (String) filterCombo.getSelectedItem();
        List<Issue> issues;

        if ("Overdue".equals(filter)) {
            issues = issueService.getOverdueIssues();
        } else if ("All Issues".equals(filter)) {
            issues = issueService.getAllIssues();
        } else {
            issues = issueService.getActiveIssues();
        }

        for (Issue i : issues) {
            String status;
            if (i.isReturned()) {
                status = "Returned";
            } else if (i.isOverdue()) {
                status = "Overdue";
            } else {
                status = "Active";
            }

            tableModel.addRow(new Object[]{
                i.getId(),
                i.getBookTitle(),
                i.getMemberName(),
                i.getIssueDate().toString(),
                i.getDueDate().toString(),
                i.getReturnDate() != null ? i.getReturnDate().toString() : "—",
                status
            });
        }
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(130, 34));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setBackground(new Color(45, 45, 55));
        table.setForeground(new Color(220, 220, 230));
        table.setGridColor(new Color(60, 60, 70));
        table.setSelectionBackground(new Color(255, 179, 71, 80));
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(35, 35, 45));
        table.getTableHeader().setForeground(new Color(160, 160, 180));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(60, 60, 70)));
        table.setShowVerticalLines(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        // Status column with color
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    String status = (String) value;
                    switch (status) {
                        case "Active" -> setForeground(new Color(79, 200, 255));
                        case "Overdue" -> setForeground(new Color(255, 99, 99));
                        case "Returned" -> setForeground(new Color(72, 199, 142));
                        default -> setForeground(new Color(220, 220, 230));
                    }
                }
                return c;
            }
        });

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
        table.getColumnModel().getColumn(6).setPreferredWidth(80);
    }
}
