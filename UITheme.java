package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern design system and reusable UI theme constants and components
 * matching Section 2 of requirements:
 * Primary: Dark Navy Blue (#0F172A, #1E293B)
 * Secondary: Royal Blue (#2563EB, #1D4ED8)
 * Background: White (#FFFFFF) & Light Grey (#F8FAFC)
 * Accent: Light Blue (#38BDF8, #60A5FA)
 */
public class UITheme {

    // Color Palette
    public static final Color COLOR_PRIMARY_DARK = new Color(15, 23, 42);    // #0F172A Dark Navy
    public static final Color COLOR_PRIMARY = new Color(30, 41, 59);          // #1E293B Navy Slate
    public static final Color COLOR_SECONDARY = new Color(37, 99, 235);       // #2563EB Royal Blue
    public static final Color COLOR_SECONDARY_HOVER = new Color(29, 78, 216); // #1D4ED8
    public static final Color COLOR_ACCENT = new Color(56, 189, 248);         // #38BDF8 Sky Accent
    public static final Color COLOR_BG_LIGHT = new Color(248, 250, 252);      // #F8FAFC Light Grey Background
    public static final Color COLOR_BG_PANEL = new Color(241, 245, 249);      // #F1F5F9 Soft Panel
    public static final Color COLOR_CARD_BG = Color.WHITE;
    public static final Color COLOR_BORDER = new Color(226, 232, 240);        // #E2E8F0 Subtle Border
    
    // Text Colors
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);           // #0F172A
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);      // #64748B
    public static final Color TEXT_MUTED = new Color(148, 163, 184);          // #94A3B8
    public static final Color TEXT_WHITE = Color.WHITE;

    // Status Colors
    public static final Color STATUS_OPEN = new Color(217, 119, 6);           // Amber
    public static final Color STATUS_OPEN_BG = new Color(254, 243, 199);
    public static final Color STATUS_IN_PROGRESS = new Color(37, 99, 235);    // Royal Blue
    public static final Color STATUS_IN_PROGRESS_BG = new Color(219, 234, 254);
    public static final Color STATUS_RESOLVED = new Color(16, 149, 93);       // Emerald
    public static final Color STATUS_RESOLVED_BG = new Color(209, 250, 229);
    public static final Color STATUS_REJECTED = new Color(220, 38, 38);       // Crimson
    public static final Color STATUS_REJECTED_BG = new Color(254, 226, 226);

    // Fonts
    public static final Font FONT_TITLE_LARGE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_STAT_NUMBER = new Font("Segoe UI", Font.BOLD, 28);

    /**
     * Creates a styled modern primary button with hover effect.
     */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(COLOR_SECONDARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        btn.setOpaque(true);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(COLOR_SECONDARY_HOVER);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(COLOR_SECONDARY);
            }
        });
        return btn;
    }

    /**
     * Creates a styled secondary/outline button.
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(COLOR_PRIMARY);
        btn.setBackground(new Color(241, 245, 249));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                new EmptyBorder(9, 17, 9, 17)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(226, 232, 240));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(241, 245, 249));
            }
        });
        return btn;
    }

    /**
     * Creates a modern styled text field.
     */
    public static JTextField createTextField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(FONT_BODY);
        tf.setForeground(TEXT_PRIMARY);
        tf.setBackground(Color.WHITE);
        tf.setCaretColor(COLOR_SECONDARY);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return tf;
    }

    /**
     * Creates a modern styled password field.
     */
    public static JPasswordField createPasswordField(int columns) {
        JPasswordField pf = new JPasswordField(columns);
        pf.setFont(FONT_BODY);
        pf.setForeground(TEXT_PRIMARY);
        pf.setBackground(Color.WHITE);
        pf.setCaretColor(COLOR_SECONDARY);
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return pf;
    }

    /**
     * Creates a white card container with rounded look and subtle border.
     */
    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(COLOR_CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                new EmptyBorder(16, 18, 16, 18)
        ));
        return card;
    }

    /**
     * Creates a modern dashboard metric/stat card.
     */
    public static JPanel createStatCard(String title, String countValue, Color accentColor, String iconText) {
        JPanel card = new JPanel(new BorderLayout(10, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDER, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        // Top Row: Title + Icon Badge
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(FONT_SMALL);
        lblTitle.setForeground(TEXT_SECONDARY);

        JLabel lblIcon = new JLabel(iconText);
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblIcon.setForeground(accentColor);

        topRow.add(lblTitle, BorderLayout.WEST);
        topRow.add(lblIcon, BorderLayout.EAST);

        // Center Row: Value
        JLabel lblValue = new JLabel(countValue);
        lblValue.setFont(FONT_STAT_NUMBER);
        lblValue.setForeground(COLOR_PRIMARY_DARK);

        // Bottom Accent line
        JPanel accentBar = new JPanel();
        accentBar.setPreferredSize(new Dimension(100, 4));
        accentBar.setBackground(accentColor);

        card.add(topRow, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        card.add(accentBar, BorderLayout.SOUTH);

        return card;
    }

    /**
     * Applies modern styling to a JTable (alternating row colors, bold header, padding, custom status renderer).
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setShowGrid(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(COLOR_PRIMARY_DARK);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        // Header Styling
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BODY_BOLD);
        header.setBackground(COLOR_PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setReorderingAllowed(false);

        // Alternating row background & cell padding renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, 
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        });
    }

    /**
     * Creates a custom status badge renderer for table columns displaying Complaint Status.
     */
    public static DefaultTableCellRenderer getStatusCellRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, 
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                String status = value != null ? value.toString().toUpperCase() : "";

                label.setOpaque(true);
                label.setFont(FONT_SMALL);
                label.setBorder(new EmptyBorder(4, 8, 4, 8));

                if (isSelected) {
                    label.setBackground(table.getSelectionBackground());
                    label.setForeground(table.getSelectionForeground());
                    return label;
                }

                switch (status) {
                    case "OPEN":
                        label.setBackground(STATUS_OPEN_BG);
                        label.setForeground(STATUS_OPEN);
                        break;
                    case "IN_PROGRESS":
                        label.setBackground(STATUS_IN_PROGRESS_BG);
                        label.setForeground(STATUS_IN_PROGRESS);
                        break;
                    case "RESOLVED":
                        label.setBackground(STATUS_RESOLVED_BG);
                        label.setForeground(STATUS_RESOLVED);
                        break;
                    case "REJECTED":
                        label.setBackground(STATUS_REJECTED_BG);
                        label.setForeground(STATUS_REJECTED);
                        break;
                    default:
                        label.setBackground(COLOR_BG_PANEL);
                        label.setForeground(TEXT_SECONDARY);
                        break;
                }
                return label;
            }
        };
    }
}
