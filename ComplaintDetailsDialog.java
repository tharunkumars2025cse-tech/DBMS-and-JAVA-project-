package ui;

import model.Complaint;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Modal dialog presenting comprehensive details of a complaint including warden resolution remarks.
 */
public class ComplaintDetailsDialog extends JDialog {

    public ComplaintDetailsDialog(Frame owner, Complaint complaint) {
        super(owner, "Complaint Details - #" + complaint.getComplaintId(), true);
        initUI(complaint);
    }

    private void initUI(Complaint c) {
        setSize(580, 560);
        setLocationRelativeTo(getOwner());
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.COLOR_BG_LIGHT);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.COLOR_PRIMARY_DARK);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel lblTitle = new JLabel("Complaint Reference #" + c.getComplaintId());
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);

        JLabel lblStatus = new JLabel("  " + c.getStatus() + "  ");
        lblStatus.setFont(UITheme.FONT_BODY_BOLD);
        lblStatus.setOpaque(true);
        lblStatus.setBorder(new EmptyBorder(4, 8, 4, 8));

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

        header.add(lblTitle, BorderLayout.WEST);
        header.add(lblStatus, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Content
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        body.add(createRow("Student ID:", c.getStudentId()));
        body.add(createRow("Student Name:", c.getStudentName()));
        body.add(createRow("Hostel Location:", c.getHostelBlock() + " — Room " + c.getRoomNumber()));
        body.add(createRow("Category:", c.getCategory()));
        body.add(createRow("Date Submitted:", c.getFormattedDate()));
        body.add(Box.createVerticalStrut(12));

        // Description Box
        JLabel lblDescTitle = new JLabel("Description of Issue:");
        lblDescTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblDescTitle.setForeground(UITheme.TEXT_PRIMARY);
        body.add(lblDescTitle);
        body.add(Box.createVerticalStrut(4));

        JTextArea taDesc = new JTextArea(c.getDescription());
        taDesc.setFont(UITheme.FONT_BODY);
        taDesc.setEditable(false);
        taDesc.setLineWrap(true);
        taDesc.setWrapStyleWord(true);
        taDesc.setBackground(new Color(248, 250, 252));
        taDesc.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane spDesc = new JScrollPane(taDesc);
        spDesc.setPreferredSize(new Dimension(500, 90));
        spDesc.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        body.add(spDesc);
        body.add(Box.createVerticalStrut(14));

        // Resolution Note Box
        JLabel lblResTitle = new JLabel("Warden Resolution & Remarks:");
        lblResTitle.setFont(UITheme.FONT_BODY_BOLD);
        lblResTitle.setForeground(UITheme.TEXT_PRIMARY);
        body.add(lblResTitle);
        body.add(Box.createVerticalStrut(4));

        String noteText = (c.getResolutionNote() != null && !c.getResolutionNote().trim().isEmpty())
                ? c.getResolutionNote()
                : "No resolution notes posted yet. The warden/maintenance team will update this record once inspected.";

        JTextArea taRes = new JTextArea(noteText);
        taRes.setFont(UITheme.FONT_BODY);
        taRes.setEditable(false);
        taRes.setLineWrap(true);
        taRes.setWrapStyleWord(true);
        taRes.setBackground(new Color(241, 245, 249));
        taRes.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane spRes = new JScrollPane(taRes);
        spRes.setPreferredSize(new Dimension(500, 90));
        spRes.setBorder(BorderFactory.createLineBorder(UITheme.COLOR_BORDER, 1));
        body.add(spRes);

        JScrollPane mainSp = new JScrollPane(body);
        mainSp.setBorder(null);
        add(mainSp, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        footer.setBackground(UITheme.COLOR_BG_PANEL);

        JButton btnClose = UITheme.createPrimaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        footer.add(btnClose);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel createRow(String label, String value) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BODY_BOLD);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setPreferredSize(new Dimension(130, 22));

        JLabel val = new JLabel(value != null ? value : "—");
        val.setFont(UITheme.FONT_BODY);
        val.setForeground(UITheme.TEXT_PRIMARY);

        p.add(lbl, BorderLayout.WEST);
        p.add(val, BorderLayout.CENTER);
        return p;
    }
}
