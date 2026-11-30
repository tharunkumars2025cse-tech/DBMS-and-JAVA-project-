package ui;

import dao.ComplaintDAO;
import model.Complaint;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Management console for Wardens to review, change status, and append resolution remarks.
 */
public class ManageComplaintPanel extends JPanel {

    private final ComplaintDAO complaintDAO;
    private final Runnable onStatusUpdated;

    private JTable tableComplaints;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JComboBox<String> comboFilterStatus;

    // Detail/Action editor fields
    private JLabel lblSelectedId;
    private JLabel lblSelectedStudent;
    private JLabel lblSelectedCategory;
    private JLabel lblSelectedLocation;
    private JTextArea taIssueDescription;
    private JComboBox<String> comboNewStatus;
    private JTextArea taResolutionNote;
    private JButton btnSaveUpdate;

    private List<Complaint> currentList;
    private Complaint selectedComplaint;

    public ManageComplaintPanel(Runnable onStatusUpdated) {
        this.complaintDAO = new ComplaintDAO();
        this.onStatusUpdated = onStatusUpdated;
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

        JLabel lblTitle = new JLabel("Manage & Resolve Complaints");
        lblTitle.setFont(UITheme.FONT_TITLE_LARGE);
        lblTitle.setForeground(UITheme.COLOR_PRIMARY_DARK);

        JLabel lblSub = new JLabel("Select any complaint to inspect details, assign technicians, update lifecycle status, and add resolution remarks.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_SECONDARY);

        topPanel.add(lblTitle, BorderLayout.NORTH);
        topPanel.add(lblSub, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Split Layout: Left Table (60%), Right Action Panel (40%)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.58);
        splitPane.setBorder(null);
        splitPane.setDividerSize(8);

        // 1. Left Panel (Table + Search)
        JPanel leftPanel = UITheme.createCardPanel();
        leftPanel.setLayout(new BorderLayout(0, 10));

        JPanel tableToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tableToolbar.setOpaque(false);

        txtSearch = UITheme.createTextField(10);
        txtSearch.setToolTipText("Filter by ID, Student, or Issue");
        txtSearch.addActionListener(e -> applyFilter());

        String[] statuses = {"ALL", "OPEN", "IN_PROGRESS", "RESOLVED", "REJECTED"};
        comboFilterStatus = new JComboBox<>(statuses);
        comboFilterStatus.setFont(UITheme.FONT_BODY);
        comboFilterStatus.setBackground(Color.WHITE);
        comboFilterStatus.addActionListener(e -> applyFilter());

        JButton btnFilter = UITheme.createPrimaryButton("Filter");
        btnFilter.setPreferredSize(new Dimension(75, 32));
        btnFilter.addActionListener(e -> applyFilter());

        JButton btnReload = UITheme.createSecondaryButton("Reload");
        btnReload.setPreferredSize(new Dimension(80, 32));
        btnReload.addActionListener(e -> {
            txtSearch.setText("");
            comboFilterStatus.setSelectedIndex(0);
            loadData();
        });

        tableToolbar.add(new JLabel("Search:"));
        tableToolbar.add(txtSearch);
        tableToolbar.add(new JLabel("Status:"));
        tableToolbar.add(comboFilterStatus);
        tableToolbar.add(btnFilter);
        tableToolbar.add(btnReload);

        leftPanel.add(tableToolbar, BorderLayout.NORTH);

        String[] cols = {"ID", "Student", "Category", "Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tableComplaints = new JTable(tableModel);
        UITheme.styleTable(tableComplaints);
        tableComplaints.getColumnModel().getColumn(4).setCellRenderer(UITheme.getStatusCellRenderer());
        tableComplaints.getColumnModel().getColumn(0).setPreferredWidth(55);
        tableComplaints.getColumnModel().getColumn(1).setPreferredWidth(100);
        tableComplaints.getColumnModel().getColumn(2).setPreferredWidth(110);
        tableComplaints.getColumnModel().getColumn(3).setPreferredWidth(100);
        tableComplaints.getColumnModel().getColumn(4).setPreferredWidth(95);

        tableComplaints.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                handleRowSelected();
            }
        });

        JScrollPane spTable = new JScrollPane(tableComplaints);
        spTable.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        leftPanel.add(spTable, BorderLayout.CENTER);

        splitPane.setLeftComponent(leftPanel);

        // 2. Right Panel (Action/Status Update Editor)
        JPanel rightPanel = UITheme.createCardPanel();
        rightPanel.setLayout(new BorderLayout(0, 14));

        JLabel lblEditorTitle = new JLabel("Status & Resolution Editor");
        lblEditorTitle.setFont(UITheme.FONT_TITLE);
        lblEditorTitle.setForeground(UITheme.COLOR_PRIMARY_DARK);
        rightPanel.add(lblEditorTitle, BorderLayout.NORTH);

        JPanel editorBody = new JPanel();
        editorBody.setLayout(new BoxLayout(editorBody, BoxLayout.Y_AXIS));
        editorBody.setOpaque(false);

        // Selected Info Card
        JPanel infoBox = new JPanel(new GridLayout(2, 2, 8, 6));
        infoBox.setBackground(new Color(248, 250, 252));
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));

        lblSelectedId = new JLabel("Complaint ID: —");
        lblSelectedId.setFont(UITheme.FONT_BODY_BOLD);

        lblSelectedStudent = new JLabel("Student: —");
        lblSelectedStudent.setFont(UITheme.FONT_BODY);

        lblSelectedCategory = new JLabel("Category: —");
        lblSelectedCategory.setFont(UITheme.FONT_BODY);

        lblSelectedLocation = new JLabel("Room: —");
        lblSelectedLocation.setFont(UITheme.FONT_BODY);

        infoBox.add(lblSelectedId);
        infoBox.add(lblSelectedStudent);
        infoBox.add(lblSelectedCategory);
        infoBox.add(lblSelectedLocation);

        editorBody.add(infoBox);
        editorBody.add(Box.createVerticalStrut(12));

        // Description preview
        JLabel lblDesc = new JLabel("Student Description:");
        lblDesc.setFont(UITheme.FONT_BODY_BOLD);
        editorBody.add(lblDesc);
        editorBody.add(Box.createVerticalStrut(4));

        taIssueDescription = new JTextArea(4, 25);
        taIssueDescription.setFont(UITheme.FONT_BODY);
        taIssueDescription.setEditable(false);
        taIssueDescription.setLineWrap(true);
        taIssueDescription.setWrapStyleWord(true);
        taIssueDescription.setBackground(new Color(241, 245, 249));
        taIssueDescription.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane spDesc = new JScrollPane(taIssueDescription);
        spDesc.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        editorBody.add(spDesc);
        editorBody.add(Box.createVerticalStrut(12));

        // Status Selector
        JLabel lblStatusEdit = new JLabel("Update Complaint Status: *");
        lblStatusEdit.setFont(UITheme.FONT_BODY_BOLD);
        editorBody.add(lblStatusEdit);
        editorBody.add(Box.createVerticalStrut(4));

        String[] updateOptions = {"OPEN", "IN_PROGRESS", "RESOLVED", "REJECTED"};
        comboNewStatus = new JComboBox<>(updateOptions);
        comboNewStatus.setFont(UITheme.FONT_BODY_BOLD);
        comboNewStatus.setBackground(Color.WHITE);
        comboNewStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        editorBody.add(comboNewStatus);
        editorBody.add(Box.createVerticalStrut(12));

        // Resolution Notes
        JLabel lblNotes = new JLabel("Resolution Remarks & Technician Notes:");
        lblNotes.setFont(UITheme.FONT_BODY_BOLD);
        editorBody.add(lblNotes);
        editorBody.add(Box.createVerticalStrut(4));

        taResolutionNote = new JTextArea(4, 25);
        taResolutionNote.setFont(UITheme.FONT_BODY);
        taResolutionNote.setLineWrap(true);
        taResolutionNote.setWrapStyleWord(true);
        taResolutionNote.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane spNotes = new JScrollPane(taResolutionNote);
        spNotes.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        editorBody.add(spNotes);

        JScrollPane editorScroll = new JScrollPane(editorBody);
        editorScroll.setBorder(null);
        rightPanel.add(editorScroll, BorderLayout.CENTER);

        // Save Button Footer
        JPanel actionFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actionFooter.setOpaque(false);

        btnSaveUpdate = UITheme.createPrimaryButton("Save Changes to Database");
        btnSaveUpdate.setEnabled(false);
        btnSaveUpdate.addActionListener(e -> saveComplaintUpdate());
        actionFooter.add(btnSaveUpdate);

        rightPanel.add(actionFooter, BorderLayout.SOUTH);

        splitPane.setRightComponent(rightPanel);
        add(splitPane, BorderLayout.CENTER);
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
                    JOptionPane.showMessageDialog(ManageComplaintPanel.this,
                            "Error loading complaints: " + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void applyFilter() {
        String keyword = txtSearch.getText().trim();
        String status = (String) comboFilterStatus.getSelectedItem();

        SwingWorker<List<Complaint>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Complaint> doInBackground() {
                return complaintDAO.searchAllComplaints(keyword, "ALL", status);
            }

            @Override
            protected void done() {
                try {
                    currentList = get();
                    populateTable(currentList);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ManageComplaintPanel.this,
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
                        c.getStudentName(),
                        c.getCategory(),
                        c.getFormattedDate(),
                        c.getStatus()
                });
            }
        }
    }

    private void handleRowSelected() {
        int selectedRow = tableComplaints.getSelectedRow();
        if (selectedRow == -1 || currentList == null) {
            clearEditor();
            return;
        }

        int modelRow = tableComplaints.convertRowIndexToModel(selectedRow);
        if (modelRow >= 0 && modelRow < currentList.size()) {
            selectedComplaint = currentList.get(modelRow);

            lblSelectedId.setText("Complaint ID: #" + selectedComplaint.getComplaintId());
            lblSelectedStudent.setText("Student: " + selectedComplaint.getStudentName() + " (" + selectedComplaint.getStudentId() + ")");
            lblSelectedCategory.setText("Category: " + selectedComplaint.getCategory());
            lblSelectedLocation.setText("Location: " + selectedComplaint.getHostelBlock() + " - " + selectedComplaint.getRoomNumber());

            taIssueDescription.setText(selectedComplaint.getDescription());
            comboNewStatus.setSelectedItem(selectedComplaint.getStatus());
            taResolutionNote.setText(selectedComplaint.getResolutionNote() != null ? selectedComplaint.getResolutionNote() : "");

            btnSaveUpdate.setEnabled(true);
        }
    }

    private void clearEditor() {
        selectedComplaint = null;
        lblSelectedId.setText("Complaint ID: —");
        lblSelectedStudent.setText("Student: —");
        lblSelectedCategory.setText("Category: —");
        lblSelectedLocation.setText("Room: —");
        taIssueDescription.setText("");
        comboNewStatus.setSelectedIndex(0);
        taResolutionNote.setText("");
        btnSaveUpdate.setEnabled(false);
    }

    private void saveComplaintUpdate() {
        if (selectedComplaint == null) return;

        String newStatus = (String) comboNewStatus.getSelectedItem();
        String note = taResolutionNote.getText().trim();

        btnSaveUpdate.setEnabled(false);
        btnSaveUpdate.setText("Updating...");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return complaintDAO.updateComplaintStatus(selectedComplaint.getComplaintId(), newStatus, note);
            }

            @Override
            protected void done() {
                btnSaveUpdate.setEnabled(true);
                btnSaveUpdate.setText("Save Changes to Database");
                try {
                    boolean success = get();
                    if (success) {
                        JOptionPane.showMessageDialog(ManageComplaintPanel.this,
                                "<html>Complaint <b>#" + selectedComplaint.getComplaintId() + "</b> updated successfully!<br>" +
                                "New Status: <b>" + newStatus + "</b><br>" +
                                "Resolution note recorded in database.</html>",
                                "Update Confirmed", JOptionPane.INFORMATION_MESSAGE);

                        // Reload table
                        loadData();
                        if (onStatusUpdated != null) {
                            onStatusUpdated.run();
                        }
                    } else {
                        JOptionPane.showMessageDialog(ManageComplaintPanel.this,
                                "Failed to update complaint record in MySQL.",
                                "Update Failed", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ManageComplaintPanel.this,
                            "Database error: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
