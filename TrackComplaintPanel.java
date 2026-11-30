package ui;

import dao.ComplaintDAO;
import model.Complaint;
import model.User;
import utils.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Panel dedicated to tracking real-time complaint status and warden resolution notes.
 */
public class TrackComplaintPanel extends JPanel {

    private final User currentUser;
    private final ComplaintDAO complaintDAO;

    private JTextField txtComplaintId;
    private JButton btnTrack;
    private JPanel resultContainer;
    private CardLayout resultCardLayout;

    public TrackComplaintPanel(User user) {
        this.currentUser = user;
        this.complaintDAO = new ComplaintDAO();
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(UITheme.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Top Header
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Track Complaint Status");
        lblTitle.setFont(UITheme.FONT_TITLE_LARGE);
        lblTitle.setForeground(UITheme.COLOR_PRIMARY_DARK);

        JLabel lblSub = new JLabel("Enter your numerical Complaint ID to inspect live progress, review stage, and technician notes.");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_SECONDARY);

        topPanel.add(lblTitle, BorderLayout.NORTH);
        topPanel.add(lblSub, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Center Area: Top Search Bar + Result Box
        JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
        centerPanel.setOpaque(false);

        // Search Card
        JPanel searchCard = UITheme.createCardPanel();
        searchCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));

        JLabel lblEnter = new JLabel("Enter Complaint ID:");
        lblEnter.setFont(UITheme.FONT_BODY_BOLD);
        lblEnter.setForeground(UITheme.TEXT_PRIMARY);

        txtComplaintId = UITheme.createTextField(14);
        txtComplaintId.setToolTipText("e.g. 1, 2, 3...");

        btnTrack = UITheme.createPrimaryButton("Track Complaint");
        btnTrack.addActionListener(e -> trackComplaint());
        txtComplaintId.addActionListener(e -> trackComplaint());

        JButton btnClear = UITheme.createSecondaryButton("Clear");
        btnClear.addActionListener(e -> {
            txtComplaintId.setText("");
            resultCardLayout.show(resultContainer, "EMPTY");
            txtComplaintId.requestFocus();
        });

        searchCard.add(lblEnter);
        searchCard.add(txtComplaintId);
        searchCard.add(btnTrack);
        searchCard.add(btnClear);

        centerPanel.add(searchCard, BorderLayout.NORTH);

        // Result container with CardLayout (EMPTY, DETAILS, NOT_FOUND)
        resultCardLayout = new CardLayout();
        resultContainer = new JPanel(resultCardLayout);
        resultContainer.setOpaque(false);

        // 1. EMPTY placeholder
        JPanel emptyPanel = UITheme.createCardPanel();
        emptyPanel.setLayout(new GridBagLayout());
        JLabel lblPrompt = new JLabel("<html><center><b style='font-size: 14px; color: #475569;'>No Complaint Selected</b><br><span style='color: #94A3B8;'>Please enter a Complaint ID above and click 'Track Complaint'</span></center></html>");
        emptyPanel.add(lblPrompt);

        resultContainer.add(emptyPanel, "EMPTY");
        centerPanel.add(resultContainer, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    private void trackComplaint() {
        String input = txtComplaintId.getText().trim();
        if (input.startsWith("#")) {
            input = input.substring(1).trim();
        }

        if (ValidationUtil.isEmpty(input)) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid numeric Complaint ID.",
                    "Input Required", JOptionPane.WARNING_MESSAGE);
            txtComplaintId.requestFocus();
            return;
        }

        int id;
        try {
            id = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid Complaint ID format. Please enter a valid number (e.g., 1, 2, 3).",
                    "Invalid Format", JOptionPane.ERROR_MESSAGE);
            txtComplaintId.requestFocus();
            return;
        }

        btnTrack.setEnabled(false);
        btnTrack.setText("Searching...");

        SwingWorker<Complaint, Void> worker = new SwingWorker<>() {
            @Override
            protected Complaint doInBackground() {
                return complaintDAO.getComplaintById(id);
            }

            @Override
            protected void done() {
                btnTrack.setEnabled(true);
                btnTrack.setText("Track Complaint");
                try {
                    Complaint c = get();

                    if (c == null) {
                        displayNotFound("Complaint ID #" + id + " does not exist in the database.");
                        return;
                    }

                    // Security check: If student, verify that complaint belongs to this student
                    if (currentUser.isStudent() && !c.getStudentId().equalsIgnoreCase(currentUser.getStudentId())) {
                        displayNotFound("Access Denied: Complaint #" + id + " was registered by another student.\nYou can only track your own complaints.");
                        return;
                    }

                    // Display details
                    displayDetails(c);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TrackComplaintPanel.this,
                            "Error querying database: " + ex.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void displayNotFound(String message) {
        JPanel nfPanel = UITheme.createCardPanel();
        nfPanel.setLayout(new GridBagLayout());
        JLabel lbl = new JLabel("<html><center><b style='font-size: 15px; color: #DC2626;'>Complaint Not Found</b><br><br><span style='color: #64748B;'>" + message + "</span></center></html>");
        nfPanel.add(lbl);

        resultContainer.add(nfPanel, "NOT_FOUND");
        resultCardLayout.show(resultContainer, "NOT_FOUND");
    }

    private void displayDetails(Complaint c) {
        JPanel detailCard = UITheme.createCardPanel();
        detailCard.setLayout(new BorderLayout(0, 16));

        // Card Header: ID + Status Badge
        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);

        JLabel lblId = new JLabel("Complaint Record #" + c.getComplaintId());
        lblId.setFont(UITheme.FONT_TITLE);
        lblId.setForeground(UITheme.COLOR_PRIMARY_DARK);

        JLabel lblStatus = new JLabel("  STATUS: " + c.getStatus() + "  ");
        lblStatus.setFont(UITheme.FONT_BODY_BOLD);
        lblStatus.setOpaque(true);
        lblStatus.setBorder(new EmptyBorder(6, 12, 6, 12));

        switch (c.getStatus().toUpperCase()) {
            case "OPEN":
                lblStatus.setBackground(UITheme.STATUS_OPEN_BG);
                lblStatus.setForeground(UITheme.STATUS_OPEN);
                break;
            case "IN_PROGRESS":
                lblStatus.setBackground(UITheme.STATUS_IN_PROGRESS_BG);
                lblStatus.setForeground(UITheme.STATUS_IN_PROGRESS);
                break;
            case "RESOLVED":
                lblStatus.setBackground(UITheme.STATUS_RESOLVED_BG);
                lblStatus.setForeground(UITheme.STATUS_RESOLVED);
                break;
            case "REJECTED":
                lblStatus.setBackground(UITheme.STATUS_REJECTED_BG);
                lblStatus.setForeground(UITheme.STATUS_REJECTED);
                break;
        }

        cardHeader.add(lblId, BorderLayout.WEST);
        cardHeader.add(lblStatus, BorderLayout.EAST);
        detailCard.add(cardHeader, BorderLayout.NORTH);

        // Card Content Grid
        JPanel infoGrid = new JPanel(new GridLayout(3, 2, 16, 12));
        infoGrid.setOpaque(false);

        infoGrid.add(createFieldItem("Student Name", c.getStudentName() + " (" + c.getStudentId() + ")"));
        infoGrid.add(createFieldItem("Submission Date", c.getFormattedDate()));
        infoGrid.add(createFieldItem("Hostel Room", c.getHostelBlock() + " — Room " + c.getRoomNumber()));
        infoGrid.add(createFieldItem("Category", c.getCategory()));

        // Middle Section: Grid + Description + Resolution
        JPanel middle = new JPanel();
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        middle.setOpaque(false);
        middle.add(infoGrid);
        middle.add(Box.createVerticalStrut(16));

        // Description Box
        JLabel lblDescTitle = new JLabel("Issue Description:");
        lblDescTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblDescTitle.setForeground(UITheme.TEXT_PRIMARY);
        middle.add(lblDescTitle);
        middle.add(Box.createVerticalStrut(4));

        JTextArea taDesc = new JTextArea(c.getDescription());
        taDesc.setFont(UITheme.FONT_BODY);
        taDesc.setEditable(false);
        taDesc.setLineWrap(true);
        taDesc.setWrapStyleWord(true);
        taDesc.setBackground(new Color(248, 250, 252));
        taDesc.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane spDesc = new JScrollPane(taDesc);
        spDesc.setPreferredSize(new Dimension(500, 80));
        spDesc.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        middle.add(spDesc);
        middle.add(Box.createVerticalStrut(16));

        // Resolution Notes Box
        JLabel lblResTitle = new JLabel("Resolution Remarks (From Warden):");
        lblResTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblResTitle.setForeground(UITheme.TEXT_PRIMARY);
        middle.add(lblResTitle);
        middle.add(Box.createVerticalStrut(4));

        String note = (c.getResolutionNote() != null && !c.getResolutionNote().trim().isEmpty())
                ? c.getResolutionNote()
                : "No resolution note has been added yet. Your complaint is currently being reviewed.";

        JTextArea taRes = new JTextArea(note);
        taRes.setFont(UITheme.FONT_BODY);
        taRes.setEditable(false);
        taRes.setLineWrap(true);
        taRes.setWrapStyleWord(true);
        taRes.setBackground(new Color(241, 245, 249));
        taRes.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane spRes = new JScrollPane(taRes);
        spRes.setPreferredSize(new Dimension(500, 80));
        spRes.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        middle.add(spRes);

        detailCard.add(middle, BorderLayout.CENTER);

        resultContainer.add(detailCard, "DETAILS");
        resultCardLayout.show(resultContainer, "DETAILS");
    }

    private JPanel createFieldItem(String label, String value) {
        JPanel p = new JPanel(new BorderLayout(4, 2));
        p.setOpaque(false);

        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_SECONDARY);

        JLabel v = new JLabel(value != null ? value : "—");
        v.setFont(UITheme.FONT_BODY_BOLD);
        v.setForeground(UITheme.TEXT_PRIMARY);

        p.add(l, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }
}
