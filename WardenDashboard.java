package ui;

import dao.ComplaintDAO;
import model.Complaint;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Modern Warden / Administrator Dashboard with system-wide analytics, 
 * category breakdowns, and complaint lifecycle management.
 */
public class WardenDashboard extends JFrame {

    private final User currentAdmin;
    private final ComplaintDAO complaintDAO;

    private JPanel contentContainer;
    private CardLayout contentCardLayout;

    // Sidebar navigation buttons
    private JButton btnNavDashboard;
    private JButton btnNavAllComplaints;
    private JButton btnNavManage;
    private JButton btnNavTrack;
    private JButton btnNavStudents;
    private JButton btnNavLogout;

    // Dashboard Cards
    private JLabel lblTotalCount;
    private JLabel lblOpenCount;
    private JLabel lblProgressCount;
    private JLabel lblResolvedCount;
    private JLabel lblRejectedCount;

    private JPanel categoryChipsPanel;
    private DefaultTableModel recentTableModel;

    private AllComplaintsPanel allComplaintsPanel;
    private ManageComplaintPanel manageComplaintPanel;
    private TrackComplaintPanel trackComplaintPanel;
    private StudentRecordsPanel studentRecordsPanel;

    public WardenDashboard(User adminUser) {
        this.currentAdmin = adminUser;
        this.complaintDAO = new ComplaintDAO();
        initUI();
        refreshDashboardData();
    }

    private void initUI() {
        setTitle("Hostel Complaint Management System - Warden Portal (" + currentAdmin.getStudentName() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);

        JPanel mainLayout = new JPanel(new BorderLayout());
        mainLayout.setBackground(UITheme.COLOR_BG_LIGHT);

        // 1. Sidebar Navigation (Left)
        JPanel sidebar = createSidebar();
        mainLayout.add(sidebar, BorderLayout.WEST);

        // 2. Central Content Area with CardLayout
        contentCardLayout = new CardLayout();
        contentContainer = new JPanel(contentCardLayout);
        contentContainer.setBackground(UITheme.COLOR_BG_LIGHT);

        // Sub-panels
        JPanel dashboardHomePanel = createDashboardHomePanel();
        allComplaintsPanel = new AllComplaintsPanel();
        manageComplaintPanel = new ManageComplaintPanel(() -> {
            refreshDashboardData();
            allComplaintsPanel.loadData();
        });
        trackComplaintPanel = new TrackComplaintPanel(currentAdmin);
        studentRecordsPanel = new StudentRecordsPanel();

        contentContainer.add(dashboardHomePanel, "DASHBOARD");
        contentContainer.add(allComplaintsPanel, "ALL_COMPLAINTS");
        contentContainer.add(manageComplaintPanel, "MANAGE");
        contentContainer.add(trackComplaintPanel, "SEARCH_COMPLAINT");
        contentContainer.add(studentRecordsPanel, "STUDENTS");

        mainLayout.add(contentContainer, BorderLayout.CENTER);
        add(mainLayout);

        setActiveNav(btnNavDashboard);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBackground(UITheme.COLOR_PRIMARY_DARK);

        // Brand Logo
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(24, 20, 24, 20));

        JLabel lblLogo = new JLabel("HOSTEL DESK");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblRole = new JLabel("Warden / Admin Portal");
        lblRole.setFont(UITheme.FONT_SMALL);
        lblRole.setForeground(UITheme.COLOR_ACCENT);

        brandPanel.add(lblLogo);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(lblRole);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // Middle Nav Items
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(10, 12, 10, 12));

        btnNavDashboard = createNavButton(" Dashboard Overview", "DASHBOARD");
        btnNavAllComplaints = createNavButton(" View All Complaints", "ALL_COMPLAINTS");
        btnNavManage = createNavButton(" Manage Complaints", "MANAGE");
        btnNavTrack = createNavButton(" Search Complaint", "SEARCH_COMPLAINT");
        btnNavStudents = createNavButton(" Student Records", "STUDENTS");

        navList.add(btnNavDashboard);
        navList.add(Box.createVerticalStrut(6));
        navList.add(btnNavAllComplaints);
        navList.add(Box.createVerticalStrut(6));
        navList.add(btnNavManage);
        navList.add(Box.createVerticalStrut(6));
        navList.add(btnNavTrack);
        navList.add(Box.createVerticalStrut(6));
        navList.add(btnNavStudents);

        sidebar.add(navList, BorderLayout.CENTER);

        // Bottom User Info & Logout
        JPanel userFooter = new JPanel(new BorderLayout(8, 8));
        userFooter.setOpaque(false);
        userFooter.setBorder(new EmptyBorder(16, 16, 20, 16));

        JPanel userInfo = new JPanel();
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setOpaque(false);

        JLabel lblName = new JLabel(currentAdmin.getStudentName());
        lblName.setFont(UITheme.FONT_BODY_BOLD);
        lblName.setForeground(Color.WHITE);

        JLabel lblDetails = new JLabel("Chief Administrator • " + currentAdmin.getHostelBlock());
        lblDetails.setFont(UITheme.FONT_SMALL);
        lblDetails.setForeground(new Color(148, 163, 184));

        userInfo.add(lblName);
        userInfo.add(Box.createVerticalStrut(2));
        userInfo.add(lblDetails);

        btnNavLogout = new JButton("Logout");
        btnNavLogout.setFont(UITheme.FONT_SMALL);
        btnNavLogout.setForeground(Color.WHITE);
        btnNavLogout.setBackground(new Color(220, 38, 38));
        btnNavLogout.setFocusPainted(false);
        btnNavLogout.setBorderPainted(false);
        btnNavLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNavLogout.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnNavLogout.addActionListener(e -> handleLogout());

        userFooter.add(userInfo, BorderLayout.CENTER);
        userFooter.add(btnNavLogout, BorderLayout.SOUTH);

        sidebar.add(userFooter, BorderLayout.SOUTH);

        return sidebar;
    }

    private JButton createNavButton(String title, String cardName) {
        JButton btn = new JButton(title);
        btn.setFont(UITheme.FONT_BODY_BOLD);
        btn.setForeground(new Color(203, 213, 225));
        btn.setBackground(UITheme.COLOR_PRIMARY_DARK);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        btn.setOpaque(true);

        btn.addActionListener(e -> {
            showCard(cardName);
            setActiveNav(btn);
            if ("DASHBOARD".equals(cardName)) {
                refreshDashboardData();
            } else if ("ALL_COMPLAINTS".equals(cardName)) {
                allComplaintsPanel.loadData();
            } else if ("MANAGE".equals(cardName)) {
                manageComplaintPanel.loadData();
            } else if ("STUDENTS".equals(cardName)) {
                studentRecordsPanel.loadStudents();
            }
        });

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.getBackground() != UITheme.COLOR_SECONDARY) {
                    btn.setBackground(UITheme.COLOR_PRIMARY);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.getBackground() != UITheme.COLOR_SECONDARY) {
                    btn.setBackground(UITheme.COLOR_PRIMARY_DARK);
                }
            }
        });

        return btn;
    }

    private void setActiveNav(JButton activeBtn) {
        JButton[] buttons = {btnNavDashboard, btnNavAllComplaints, btnNavManage, btnNavTrack, btnNavStudents};
        for (JButton b : buttons) {
            b.setBackground(UITheme.COLOR_PRIMARY_DARK);
            b.setForeground(new Color(203, 213, 225));
        }
        activeBtn.setBackground(UITheme.COLOR_SECONDARY);
        activeBtn.setForeground(Color.WHITE);
    }

    private void showCard(String name) {
        contentCardLayout.show(contentContainer, name);
    }

    private JPanel createDashboardHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(UITheme.COLOR_BG_LIGHT);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // 1. Header Banner
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel welcomeBox = new JPanel();
        welcomeBox.setLayout(new BoxLayout(welcomeBox, BoxLayout.Y_AXIS));
        welcomeBox.setOpaque(false);

        JLabel lblWelcome = new JLabel("Administration Command Center");
        lblWelcome.setFont(UITheme.FONT_TITLE_LARGE);
        lblWelcome.setForeground(UITheme.COLOR_PRIMARY_DARK);

        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, MMMM dd, yyyy");
        JLabel lblDate = new JLabel("Hostel Maintenance Operations • " + sdf.format(new Date()));
        lblDate.setFont(UITheme.FONT_BODY);
        lblDate.setForeground(UITheme.TEXT_SECONDARY);

        welcomeBox.add(lblWelcome);
        welcomeBox.add(Box.createVerticalStrut(4));
        welcomeBox.add(lblDate);

        JButton btnManageShortcut = UITheme.createPrimaryButton("Go to Manage Complaints →");
        btnManageShortcut.addActionListener(e -> {
            showCard("MANAGE");
            setActiveNav(btnNavManage);
            manageComplaintPanel.loadData();
        });

        headerPanel.add(welcomeBox, BorderLayout.WEST);
        headerPanel.add(btnManageShortcut, BorderLayout.EAST);
        panel.add(headerPanel, BorderLayout.NORTH);

        // 2. Center Content: Stats + Category Distribution + Recent Table
        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);

        // 5 Metric Cards (Section 8: Total, Open, In Progress, Resolved, Rejected)
        JPanel statsGrid = new JPanel(new GridLayout(1, 5, 14, 0));
        statsGrid.setOpaque(false);

        lblTotalCount = new JLabel("0");
        lblOpenCount = new JLabel("0");
        lblProgressCount = new JLabel("0");
        lblResolvedCount = new JLabel("0");
        lblRejectedCount = new JLabel("0");

        statsGrid.add(createDashboardStatCard("Total Registered", lblTotalCount, UITheme.COLOR_SECONDARY, "📋"));
        statsGrid.add(createDashboardStatCard("Open", lblOpenCount, UITheme.STATUS_OPEN, "⏳"));
        statsGrid.add(createDashboardStatCard("In Progress", lblProgressCount, UITheme.COLOR_ACCENT, "⚙️"));
        statsGrid.add(createDashboardStatCard("Resolved", lblResolvedCount, UITheme.STATUS_RESOLVED, "✅"));
        statsGrid.add(createDashboardStatCard("Rejected", lblRejectedCount, UITheme.STATUS_REJECTED, "❌"));

        // Top section of center: Metric cards + Category breakdown chips
        JPanel topAnalyticsBox = new JPanel(new BorderLayout(0, 12));
        topAnalyticsBox.setOpaque(false);
        topAnalyticsBox.add(statsGrid, BorderLayout.NORTH);

        // Category breakdown card
        JPanel categoryCard = UITheme.createCardPanel();
        categoryCard.setLayout(new BorderLayout(0, 8));

        JLabel lblCatTitle = new JLabel("Complaint Categories Overview:");
        lblCatTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblCatTitle.setForeground(UITheme.TEXT_PRIMARY);
        categoryCard.add(lblCatTitle, BorderLayout.NORTH);

        categoryChipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        categoryChipsPanel.setOpaque(false);
        categoryCard.add(categoryChipsPanel, BorderLayout.CENTER);

        topAnalyticsBox.add(categoryCard, BorderLayout.SOUTH);
        center.add(topAnalyticsBox, BorderLayout.NORTH);

        // Recent Complaints Card
        JPanel recentCard = UITheme.createCardPanel();
        recentCard.setLayout(new BorderLayout(0, 12));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);

        JLabel lblRecentTitle = new JLabel("Latest Reported Issues (All Blocks)");
        lblRecentTitle.setFont(UITheme.FONT_TITLE);
        lblRecentTitle.setForeground(UITheme.COLOR_PRIMARY_DARK);

        JButton btnViewAll = UITheme.createSecondaryButton("View Full Registry →");
        btnViewAll.addActionListener(e -> {
            showCard("ALL_COMPLAINTS");
            setActiveNav(btnNavAllComplaints);
            allComplaintsPanel.loadData();
        });

        recentHeader.add(lblRecentTitle, BorderLayout.WEST);
        recentHeader.add(btnViewAll, BorderLayout.EAST);
        recentCard.add(recentHeader, BorderLayout.NORTH);

        String[] cols = {"ID", "Student ID", "Student Name", "Block", "Room", "Category", "Date", "Status"};
        recentTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable tableRecent = new JTable(recentTableModel);
        UITheme.styleTable(tableRecent);
        tableRecent.getColumnModel().getColumn(7).setCellRenderer(UITheme.getStatusCellRenderer());

        JScrollPane sp = new JScrollPane(tableRecent);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        recentCard.add(sp, BorderLayout.CENTER);

        center.add(recentCard, BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDashboardStatCard(String title, JLabel lblVal, Color barColor, String icon) {
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(10, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel t = new JLabel(title.toUpperCase());
        t.setFont(UITheme.FONT_SMALL);
        t.setForeground(UITheme.TEXT_SECONDARY);

        JLabel ic = new JLabel(icon);
        ic.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        top.add(t, BorderLayout.WEST);
        top.add(ic, BorderLayout.EAST);

        lblVal.setFont(UITheme.FONT_STAT_NUMBER);
        lblVal.setForeground(UITheme.COLOR_PRIMARY_DARK);

        JPanel bar = new JPanel();
        bar.setPreferredSize(new Dimension(80, 4));
        bar.setBackground(barColor);

        card.add(top, BorderLayout.NORTH);
        card.add(lblVal, BorderLayout.CENTER);
        card.add(bar, BorderLayout.SOUTH);

        return card;
    }

    public void refreshDashboardData() {
        // 1. Fetch Stats
        SwingWorker<Map<String, Integer>, Void> statsWorker = new SwingWorker<>() {
            @Override
            protected Map<String, Integer> doInBackground() {
                return complaintDAO.getAdminStatistics();
            }

            @Override
            protected void done() {
                try {
                    Map<String, Integer> stats = get();
                    lblTotalCount.setText(String.valueOf(stats.getOrDefault("total", 0)));
                    lblOpenCount.setText(String.valueOf(stats.getOrDefault("open", 0)));
                    lblProgressCount.setText(String.valueOf(stats.getOrDefault("inProgress", 0)));
                    lblResolvedCount.setText(String.valueOf(stats.getOrDefault("resolved", 0)));
                    lblRejectedCount.setText(String.valueOf(stats.getOrDefault("rejected", 0)));
                } catch (Exception ignored) {
                }
            }
        };
        statsWorker.execute();

        // 2. Fetch Category Breakdown
        SwingWorker<Map<String, Integer>, Void> catWorker = new SwingWorker<>() {
            @Override
            protected Map<String, Integer> doInBackground() {
                return complaintDAO.getCategoryDistribution();
            }

            @Override
            protected void done() {
                try {
                    Map<String, Integer> catMap = get();
                    categoryChipsPanel.removeAll();
                    if (catMap.isEmpty()) {
                        JLabel lblNone = new JLabel("No complaints registered yet.");
                        lblNone.setFont(UITheme.FONT_BODY);
                        lblNone.setForeground(UITheme.TEXT_MUTED);
                        categoryChipsPanel.add(lblNone);
                    } else {
                        for (Map.Entry<String, Integer> entry : catMap.entrySet()) {
                            categoryChipsPanel.add(createCategoryChip(entry.getKey(), entry.getValue()));
                        }
                    }
                    categoryChipsPanel.revalidate();
                    categoryChipsPanel.repaint();
                } catch (Exception ignored) {
                }
            }
        };
        catWorker.execute();

        // 3. Fetch Recent Complaints
        SwingWorker<List<Complaint>, Void> recentWorker = new SwingWorker<>() {
            @Override
            protected List<Complaint> doInBackground() {
                return complaintDAO.getRecentComplaints(6);
            }

            @Override
            protected void done() {
                try {
                    List<Complaint> list = get();
                    recentTableModel.setRowCount(0);
                    for (Complaint c : list) {
                        recentTableModel.addRow(new Object[]{
                                "#" + c.getComplaintId(),
                                c.getStudentId(),
                                c.getStudentName(),
                                c.getHostelBlock(),
                                c.getRoomNumber(),
                                c.getCategory(),
                                c.getFormattedDate(),
                                c.getStatus()
                        });
                    }
                } catch (Exception ignored) {
                }
            }
        };
        recentWorker.execute();
    }

    private JPanel createCategoryChip(String categoryName, int count) {
        JPanel chip = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        chip.setBackground(new Color(241, 245, 249));
        chip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1),
                new EmptyBorder(2, 6, 2, 6)
        ));

        JLabel lblName = new JLabel(categoryName);
        lblName.setFont(UITheme.FONT_BODY_BOLD);
        lblName.setForeground(UITheme.COLOR_PRIMARY);

        JLabel lblBadge = new JLabel(String.valueOf(count));
        lblBadge.setFont(UITheme.FONT_SMALL);
        lblBadge.setForeground(Color.WHITE);
        lblBadge.setBackground(UITheme.COLOR_SECONDARY);
        lblBadge.setOpaque(true);
        lblBadge.setBorder(new EmptyBorder(1, 6, 1, 6));

        chip.add(lblName);
        chip.add(lblBadge);
        return chip;
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out of the Warden Portal?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}
