package com.library.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JLabel[] navLabels;
    private final String[] navItems = {"Dashboard", "Books", "Members", "Issues", "Profile"};
    private final String[] navIcons = {"📊", "📚", "👥", "📋", "👤"};

    private DashboardPanel dashboardPanel;
    private BookPanel bookPanel;
    private MemberPanel memberPanel;
    private IssuePanel issuePanel;
    private ProfilePanel profilePanel;

    public MainFrame() {
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(30, 30, 30));

        // Sidebar
        JPanel sidebar = createSidebar();
        mainPanel.add(sidebar, BorderLayout.WEST);

        // Content area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(40, 40, 40));

        dashboardPanel = new DashboardPanel();
        bookPanel = new BookPanel();
        memberPanel = new MemberPanel();
        issuePanel = new IssuePanel();
        profilePanel = new ProfilePanel();

        contentPanel.add(dashboardPanel, "Dashboard");
        contentPanel.add(bookPanel, "Books");
        contentPanel.add(memberPanel, "Members");
        contentPanel.add(issuePanel, "Issues");
        contentPanel.add(profilePanel, "Profile");

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);

        selectNav(0);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(25, 25, 35));
        sidebar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Logo / Title area
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setBackground(new Color(25, 25, 35));
        logoPanel.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));
        logoPanel.setMaximumSize(new Dimension(220, 90));

        JLabel logoLabel = new JLabel("📖  Library");
        logoLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        logoLabel.setForeground(new Color(130, 170, 255));
        logoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoPanel.add(logoLabel);

        JLabel subtitleLabel = new JLabel("Management System");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(140, 140, 160));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(2, 28, 0, 0));
        logoPanel.add(subtitleLabel);

        sidebar.add(logoPanel);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(220, 1));
        sep.setForeground(new Color(50, 50, 65));
        sidebar.add(sep);

        sidebar.add(Box.createVerticalStrut(12));

        // Navigation items
        navLabels = new JLabel[navItems.length];
        for (int i = 0; i < navItems.length; i++) {
            JPanel navItemPanel = createNavItem(i);
            sidebar.add(navItemPanel);
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalGlue());

        // Version info at bottom
        JLabel versionLabel = new JLabel("v1.0.0");
        versionLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        versionLabel.setForeground(new Color(80, 80, 100));
        versionLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 16, 0));
        versionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(versionLabel);

        return sidebar;
    }

    private JPanel createNavItem(int index) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setMaximumSize(new Dimension(220, 44));
        panel.setBackground(new Color(25, 25, 35));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel label = new JLabel("  " + navIcons[index] + "   " + navItems[index]);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(new Color(180, 180, 200));
        label.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        navLabels[index] = label;

        panel.add(label, BorderLayout.CENTER);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectNav(index);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!panel.getBackground().equals(new Color(45, 45, 65))) {
                    panel.setBackground(new Color(35, 35, 50));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!panel.getBackground().equals(new Color(45, 45, 65))) {
                    panel.setBackground(new Color(25, 25, 35));
                }
            }
        });

        return panel;
    }

    private void selectNav(int index) {
        // Reset all
        for (int i = 0; i < navLabels.length; i++) {
            JPanel parent = (JPanel) navLabels[i].getParent();
            parent.setBackground(new Color(25, 25, 35));
            navLabels[i].setForeground(new Color(180, 180, 200));
            navLabels[i].setFont(new Font("SansSerif", Font.PLAIN, 14));
        }

        // Highlight selected
        JPanel selectedParent = (JPanel) navLabels[index].getParent();
        selectedParent.setBackground(new Color(45, 45, 65));
        navLabels[index].setForeground(new Color(130, 170, 255));
        navLabels[index].setFont(new Font("SansSerif", Font.BOLD, 14));

        cardLayout.show(contentPanel, navItems[index]);

        // Refresh data on panel switch
        switch (index) {
            case 0 -> dashboardPanel.refreshData();
            case 1 -> bookPanel.refreshData();
            case 2 -> memberPanel.refreshData();
            case 3 -> issuePanel.refreshData();
            case 4 -> profilePanel.refreshData();
        }
    }
}
