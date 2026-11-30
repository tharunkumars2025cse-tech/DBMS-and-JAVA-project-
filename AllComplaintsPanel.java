package ui;

import dao.ComplaintDAO;
import model.Complaint;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel for Wardens/Administrators to inspect all complaints across all hostel blocks.
 */
public class AllComplaintsPanel extends JPanel {

    private final ComplaintDAO complaintDAO;

    private JTable tableComplaints;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JComboBox<String> comboCategoryFilter;
    private JComboBox<String> comboStatusFilter;
    private JButton btnSearch;
    private JButton btnReset;
    private JButton btnViewDetails;
    private JLabel lblCount;

    private List<Complaint> currentList;

    public AllComplaintsPanel() {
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

        JLabel lblTitle = new JLabel("All Hostel Complaints");
        lblTitle.setFont(UITheme.FONT_TITLE_LARGE);
        lblTitle.setForeground(UITheme.COLOR_PRIMARY_DARK);

        JLabel lblSub = new JLabel("Central registry of all reported issues across campus hostel blocks.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_SECONDARY);

        topPanel.add(lblTitle, BorderLayout.NORTH);
        topPanel.add(lblSub, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Center Card
        JPanel centerCard = UITheme.createCardPanel();
        centerCard.setLayout(new BorderLayout(0, 14));

        // Filter / Search Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        toolbar.setOpaque(false);

        JLabel lblSearch = new JLabel("Search:");
        lblSearch.setFont(UITheme.FONT_BODY_BOLD);
        txtSearch = UITheme.createTextField(14);
        txtSearch.setToolTipText("Search by Complaint ID, Student ID, Name, Room, or Issue");

        JLabel lblCat = new JLabel("Category:");
        lblCat.setFont(UITheme.FONT_BODY_BOLD);
        String[] categories = {
                "ALL", "Room Maintenance", "Water Supply", "Electricity", 
                "Cleanliness", "Food", "Wi-Fi", "Noise", "Other"
        };
        comboCategoryFilter = new JComboBox<>(categories);
        comboCategoryFilter.setFont(UITheme.FONT_BODY);
        comboCategoryFilter.setBackground(Color.WHITE);

        JLabel lblStatus = new JLabel("Status:");
        lblStatus.setFont(UITheme.FONT_BODY_BOLD);
        String[] statuses = {"ALL", "OPEN", "IN_PROGRESS", "RESOLVED", "REJECTED"};
        comboStatusFilter = new JComboBox<>(statuses);
        comboStatusFilter.setFont(UITheme.FONT_BODY);
        comboStatusFilter.setBackground(Color.WHITE);

        btnSearch = UITheme.createPrimaryButton("Filter");
        btnSearch.setPreferredSize(new Dimension(80, 34));
        btnSearch.addActionListener(e -> applyFilter());
        txtSearch.addActionListener(e -> applyFilter());
        comboCategoryFilter.addActionListener(e -> applyFilter());
        comboStatusFilter.addActionListener(e -> applyFilter());

        btnReset = UITheme.createSecondaryButton("Reset");
        btnReset.setPreferredSize(new Dimension(80, 34));
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            comboCategoryFilter.setSelectedIndex(0);
            comboStatusFilter.setSelectedIndex(0);
            loadData();
        });

        btnViewDetails = UITheme.createSecondaryButton("View Full Details");
        btnViewDetails.setPreferredSize(new Dimension(140, 34));
        btnViewDetails.addActionListener(e -> showSelectedDetails());

        toolbar.add(lblSearch);
        toolbar.add(txtSearch);
        toolbar.add(lblCat);
        toolbar.add(comboCategoryFilter);
        toolbar.add(lblStatus);
        toolbar.add(comboStatusFilter);
        toolbar.add(btnSearch);
        toolbar.add(btnReset);
        toolbar.add(btnViewDetails);

        centerCard.add(toolbar, BorderLayout.NORTH);

        // JTable
        String[] columns = {
                "Complaint ID", "Student ID", "Student Name", "Block", "Room", 
                "Category", "Description", "Complaint Date", "Status", "Resolution Note"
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

        // Status badge on Status column (Index 8)
        tableComplaints.getColumnModel().getColumn(8).setCellRenderer(UITheme.getStatusCellRenderer());

        tableComplaints.getColumnModel().getColumn(0).setPreferredWidth(90);
        tableComplaints.getColumnModel().getColumn(1).setPreferredWidth(80);
        tableComplaints.getColumnModel().getColumn(2).setPreferredWidth(120);
        tableComplaints.getColumnModel().getColumn(3).setPreferredWidth(70);
        tableComplaints.getColumnModel().getColumn(4).setPreferredWidth(60);
        tableComplaints.getColumnModel().getColumn(5).setPreferredWidth(110);
        tableComplaints.getColumnModel().getColumn(6).setPreferredWidth(200);
        tableComplaints.getColumnModel().getColumn(7).setPreferredWidth(120);
        tableComplaints.getColumnModel().getColumn(8).setPreferredWidth(100);
        tableComplaints.getColumnModel().getColumn(9).setPreferredWidth(160);

        tableComplaints.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showSelectedDetails();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableComplaints);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        centerCard.add(scrollPane, BorderLayout.CENTER);

        // Bottom count label
        lblCount = new JLabel("Total complaints found: 0");
        lblCount.setFont(UITheme.FONT_SMALL);
        lblCount.setForeground(UITheme.TEXT_SECONDARY);
        centerCard.add(lblCount, BorderLayout.SOUTH);

        add(centerCard, BorderLayout.CENTER);
    }

    public void loadData() {
        SwingWorker<List<Complaint>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Complaint> doInBackground() {
                return complaintDAO.getAllComplaints();
            }

            @Override
            protected void done() {
                try {
                    currentList = get();
                    populateTable(currentList);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AllComplaintsPanel.this,
                            "Error retrieving complaints: " + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void applyFilter() {
        String keyword = txtSearch.getText().trim();
        String category = (String) comboCategoryFilter.getSelectedItem();
        String status = (String) comboStatusFilter.getSelectedItem();

        SwingWorker<List<Complaint>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Complaint> doInBackground() {
                return complaintDAO.searchAllComplaints(keyword, category, status);
            }

            @Override
            protected void done() {
                try {
                    currentList = get();
                    populateTable(currentList);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AllComplaintsPanel.this,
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
                        c.getStudentId(),
                        c.getStudentName(),
                        c.getHostelBlock(),
                        c.getRoomNumber(),
                        c.getCategory(),
                        c.getDescription(),
                        c.getFormattedDate(),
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
                    "Please select a complaint row to view complete details.",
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
