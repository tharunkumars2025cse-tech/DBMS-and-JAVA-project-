package ui;

import dao.ComplaintDAO;
import model.Complaint;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel allowing students to view, search, and filter all their previously submitted complaints.
 */
public class MyComplaintsPanel extends JPanel {

    private final User currentUser;
    private final ComplaintDAO complaintDAO;

    private JTable tableComplaints;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JComboBox<String> comboStatusFilter;
    private JButton btnRefresh;
    private JButton btnViewDetails;
    private JLabel lblCount;

    private List<Complaint> currentList;

    public MyComplaintsPanel(User user) {
        this.currentUser = user;
        this.complaintDAO = new ComplaintDAO();
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Top Header
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("My Submitted Complaints");
        lblTitle.setFont(UITheme.FONT_TITLE_LARGE);
        lblTitle.setForeground(UITheme.COLOR_PRIMARY_DARK);

        JLabel lblSub = new JLabel("Review history, active statuses, and warden resolution feedback for your requests.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_SECONDARY);

        topPanel.add(lblTitle, BorderLayout.NORTH);
        topPanel.add(lblSub, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Center Content Card
        JPanel centerCard = UITheme.createCardPanel();
        centerCard.setLayout(new BorderLayout(0, 14));

        // Filter / Search Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        toolbar.setOpaque(false);

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(UITheme.FONT_BODY_BOLD);
        txtSearch = UITheme.createTextField(14);
        txtSearch.setToolTipText("Search by Complaint ID, Category, or Description");

        JLabel lblStatus = new JLabel("Status:");
        lblStatus.setFont(UITheme.FONT_BODY_BOLD);
        String[] statuses = {"ALL", "OPEN", "IN_PROGRESS", "RESOLVED", "REJECTED"};
        comboStatusFilter = new JComboBox<>(statuses);
        comboStatusFilter.setFont(UITheme.FONT_BODY);
        comboStatusFilter.setBackground(Color.WHITE);

        JButton btnFilter = UITheme.createPrimaryButton("Search");
        btnFilter.setPreferredSize(new Dimension(90, 34));
        btnFilter.addActionListener(e -> applyFilter());
        txtSearch.addActionListener(e -> applyFilter());
        comboStatusFilter.addActionListener(e -> applyFilter());

        btnRefresh = UITheme.createSecondaryButton("Refresh");
        btnRefresh.setPreferredSize(new Dimension(90, 34));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            comboStatusFilter.setSelectedIndex(0);
            loadData();
        });

        btnViewDetails = UITheme.createSecondaryButton("View Full Details");
        btnViewDetails.setPreferredSize(new Dimension(140, 34));
        btnViewDetails.addActionListener(e -> showSelectedDetails());

        toolbar.add(lblSearch);
        toolbar.add(txtSearch);
        toolbar.add(lblStatus);
        toolbar.add(comboStatusFilter);
        toolbar.add(btnFilter);
        toolbar.add(btnRefresh);
        toolbar.add(btnViewDetails);

        centerCard.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {
                "Complaint ID", "Date Submitted", "Category", "Description", 
                "Block", "Room", "Status", "Resolution Note"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableComplaints = new JTable(tableModel);
        UITheme.styleTable(tableComplaints);
        tableComplaints.setAutoCreateRowSorter(true);

        // Apply Status pill badge to Status column (Index 6)
        tableComplaints.getColumnModel().getColumn(6).setCellRenderer(UITheme.getStatusCellRenderer());

        // Column widths
        tableComplaints.getColumnModel().getColumn(0).setPreferredWidth(100);
        tableComplaints.getColumnModel().getColumn(1).setPreferredWidth(130);
        tableComplaints.getColumnModel().getColumn(2).setPreferredWidth(120);
        tableComplaints.getColumnModel().getColumn(3).setPreferredWidth(220);
        tableComplaints.getColumnModel().getColumn(4).setPreferredWidth(70);
        tableComplaints.getColumnModel().getColumn(5).setPreferredWidth(60);
        tableComplaints.getColumnModel().getColumn(6).setPreferredWidth(110);
        tableComplaints.getColumnModel().getColumn(7).setPreferredWidth(200);

        tableComplaints.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showSelectedDetails();
                }
            }
        });

        JScrollPane scrollTable = new JScrollPane(tableComplaints);
        scrollTable.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        centerCard.add(scrollTable, BorderLayout.CENTER);

        // Bottom status count
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);
        lblCount = new JLabel("Total complaints found: 0");
        lblCount.setFont(UITheme.FONT_SMALL);
        lblCount.setForeground(UITheme.TEXT_SECONDARY);
        bottomBar.add(lblCount, BorderLayout.WEST);
        centerCard.add(bottomBar, BorderLayout.SOUTH);

        add(centerCard, BorderLayout.CENTER);
    }

    public void loadData() {
        SwingWorker<List<Complaint>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Complaint> doInBackground() {
                return complaintDAO.getComplaintsByStudentId(currentUser.getStudentId());
            }

            @Override
            protected void done() {
                try {
                    currentList = get();
                    populateTable(currentList);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MyComplaintsPanel.this,
                            "Error loading complaints: " + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void applyFilter() {
        String keyword = txtSearch.getText().trim();
        String status = (String) comboStatusFilter.getSelectedItem();

        SwingWorker<List<Complaint>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Complaint> doInBackground() {
                return complaintDAO.searchStudentComplaints(currentUser.getStudentId(), keyword, status);
            }

            @Override
            protected void done() {
                try {
                    currentList = get();
                    populateTable(currentList);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MyComplaintsPanel.this,
                            "Filter error: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void populateTable(List<Complaint> list) {
        tableModel.setRowCount(0);
        if (list != null) {
            for (Complaint c : list) {
                tableModel.addRow(new Object[]{
                        "#" + c.getComplaintId(),
                        c.getFormattedDate(),
                        c.getCategory(),
                        c.getDescription(),
                        c.getHostelBlock(),
                        c.getRoomNumber(),
                        c.getStatus(),
                        c.getResolutionNote() != null ? c.getResolutionNote() : "—"
                });
            }
            lblCount.setText("Showing " + list.size() + " complaint record(s)");
        } else {
            lblCount.setText("No complaints found");
        }
    }

    private void showSelectedDetails() {
        int selectedRow = tableComplaints.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a complaint from the table to view details.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int modelRow = tableComplaints.convertRowIndexToModel(selectedRow);
        if (currentList != null && modelRow < currentList.size()) {
            Complaint c = currentList.get(modelRow);
            ComplaintDetailsDialog dialog = new ComplaintDetailsDialog(
                    (Frame) SwingUtilities.getWindowAncestor(this), c);
            dialog.setVisible(true);
        }
    }
}
