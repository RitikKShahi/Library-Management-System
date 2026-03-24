package com.library.ui;

import com.library.service.BookService;
import com.library.service.IssueService;
import com.library.service.MemberService;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private final BookService bookService = new BookService();
    private final MemberService memberService = new MemberService();
    private final IssueService issueService = new IssueService();

    private JLabel totalBooksLabel;
    private JLabel totalMembersLabel;
    private JLabel activeIssuesLabel;
    private JLabel overdueLabel;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(40, 40, 40));
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        initComponents();
    }

    private void initComponents() {
        // Header
        JLabel header = new JLabel("Dashboard");
        header.setFont(new Font("SansSerif", Font.BOLD, 26));
        header.setForeground(new Color(230, 230, 240));
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        add(header, BorderLayout.NORTH);

        // Stats cards panel
        JPanel cardsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        cardsPanel.setOpaque(false);
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

        totalBooksLabel = new JLabel("0");
        totalMembersLabel = new JLabel("0");
        activeIssuesLabel = new JLabel("0");
        overdueLabel = new JLabel("0");

        cardsPanel.add(createStatCard("📚", "Total Books", totalBooksLabel, new Color(79, 130, 255)));
        cardsPanel.add(createStatCard("👥", "Members", totalMembersLabel, new Color(72, 199, 142)));
        cardsPanel.add(createStatCard("📋", "Active Issues", activeIssuesLabel, new Color(255, 179, 71)));
        cardsPanel.add(createStatCard("⚠️", "Overdue", overdueLabel, new Color(255, 99, 99)));

        // Wrap cards at the top of center
        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.add(cardsPanel, BorderLayout.NORTH);

        // Welcome message
        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        welcomePanel.setOpaque(false);
        welcomePanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));

        JLabel welcomeLabel = new JLabel("Welcome to the Library Management System");
        welcomeLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        welcomeLabel.setForeground(new Color(160, 160, 180));
        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        welcomePanel.add(welcomeLabel);

        JLabel instructionLabel = new JLabel("Use the sidebar to navigate between sections.");
        instructionLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        instructionLabel.setForeground(new Color(120, 120, 140));
        instructionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        instructionLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        welcomePanel.add(instructionLabel);

        centerWrapper.add(welcomePanel, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String icon, String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(50, 50, 60));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                // Accent bar at top
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
                g2.dispose();
            }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setPreferredSize(new Dimension(0, 140));

        JLabel iconLabel = new JLabel(icon + "  " + title);
        iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        iconLabel.setForeground(new Color(160, 160, 180));
        iconLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(iconLabel);

        card.add(Box.createVerticalStrut(12));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(valueLabel);

        return card;
    }

    public void refreshData() {
        try {
            totalBooksLabel.setText(String.valueOf(bookService.getTotalCount()));
            totalMembersLabel.setText(String.valueOf(memberService.getTotalCount()));
            activeIssuesLabel.setText(String.valueOf(issueService.getActiveCount()));
            overdueLabel.setText(String.valueOf(issueService.getOverdueCount()));
        } catch (Exception e) {
            totalBooksLabel.setText("—");
            totalMembersLabel.setText("—");
            activeIssuesLabel.setText("—");
            overdueLabel.setText("—");
        }
    }
}
