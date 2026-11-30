package ui;

import dao.UserDAO;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Administrator panel for browsing registered student accounts securely without exposing passwords.
 */
public class StudentRecordsPanel extends JPanel {

    private final UserDAO userDAO;

    private JTable tableStudents;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JButton btnSearch;
    private JButton btnReset;
    private JLabel lblTotalStudents;

    public StudentRecordsPanel() {
        this.userDAO = new UserDAO();
        initUI();
        loadStudents();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Top Header
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Registered Student Records");
        lblTitle.setFont(UITheme.FONT_TITLE_LARGE);
        lblTitle.setForeground(UITheme.COLOR_PRIMARY_DARK);

        JLabel lblSub = new JLabel("Official roster of hostel residents, block assignments, and room allocations.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_SECONDARY);

        topPanel.add(lblTitle, BorderLayout.NORTH);
        topPanel.add(lblSub, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Center Card
        JPanel centerCard = UITheme.createCardPanel();
        centerCard.setLayout(new BorderLayout(0, 14));

        // Search Bar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);

        JLabel lblSearch = new JLabel("Search Residents:");
        lblSearch.setFont(UITheme.FONT_BODY_BOLD);

        txtSearch = UITheme.createTextField(18);
        txtSearch.setToolTipText("Search by Student ID, Name, Username, Block, or Room");
        txtSearch.addActionListener(e -> searchStudents());

        btnSearch = UITheme.createPrimaryButton("Search");
        btnSearch.setPreferredSize(new Dimension(90, 34));
        btnSearch.addActionListener(e -> searchStudents());

        btnReset = UITheme.createSecondaryButton("Reset");
        btnReset.setPreferredSize(new Dimension(80, 34));
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            loadStudents();
        });

        toolbar.add(lblSearch);
        toolbar.add(txtSearch);
        toolbar.add(btnSearch);
        toolbar.add(btnReset);

        centerCard.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"Student ID", "Full Name", "Username", "Hostel Block", "Room Number", "Registered Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tableStudents = new JTable(tableModel);
        UITheme.styleTable(tableStudents);
        tableStudents.setAutoCreateRowSorter(true);

        tableStudents.getColumnModel().getColumn(0).setPreferredWidth(100);
        tableStudents.getColumnModel().getColumn(1).setPreferredWidth(160);
        tableStudents.getColumnModel().getColumn(2).setPreferredWidth(120);
        tableStudents.getColumnModel().getColumn(3).setPreferredWidth(110);
        tableStudents.getColumnModel().getColumn(4).setPreferredWidth(90);
        tableStudents.getColumnModel().getColumn(5).setPreferredWidth(130);

        JScrollPane scrollPane = new JScrollPane(tableStudents);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        centerCard.add(scrollPane, BorderLayout.CENTER);

        // Bottom footer
        lblTotalStudents = new JLabel("Total registered students: 0");
        lblTotalStudents.setFont(UITheme.FONT_SMALL);
        lblTotalStudents.setForeground(UITheme.TEXT_SECONDARY);
        centerCard.add(lblTotalStudents, BorderLayout.SOUTH);

        add(centerCard, BorderLayout.CENTER);
    }

    public void loadStudents() {
        SwingWorker<List<User>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<User> doInBackground() {
                return userDAO.getAllStudents();
            }

            @Override
            protected void done() {
                try {
                    List<User> list = get();
                    populateTable(list);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(StudentRecordsPanel.this,
                            "Error retrieving student records: " + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void searchStudents() {
        String keyword = txtSearch.getText().trim();
        SwingWorker<List<User>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<User> doInBackground() {
                return userDAO.searchStudents(keyword);
            }

            @Override
            protected void done() {
                try {
                    List<User> list = get();
                    populateTable(list);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(StudentRecordsPanel.this,
                            "Search error: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void populateTable(List<User> list) {
        tableModel.setRowCount(0);
        if (list != null) {
            for (User u : list) {
                tableModel.addRow(new Object[]{
                        u.getStudentId(),
                        u.getStudentName(),
                        u.getUsername(),
                        u.getHostelBlock(),
                        u.getRoomNumber(),
                        u.getCreatedAt() != null ? u.getCreatedAt().toString().substring(0, 16) : "Active"
                });
            }
            lblTotalStudents.setText("Total registered students: " + list.size());
        } else {
            lblTotalStudents.setText("No students registered.");
        }
    }
}
