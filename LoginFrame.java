package ui;

import dao.UserDAO;
import model.User;
import utils.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern, professional login window supporting Student and Warden / Admin authentication.
 */
public class LoginFrame extends JFrame {

    private final UserDAO userDAO;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPassword;
    private JButton btnLogin;
    private JButton btnClear;
    private JComboBox<String> comboQuickLogin;

    public LoginFrame() {
        this.userDAO = new UserDAO();
        initUI();
    }

    private void initUI() {
        setTitle("Hostel Complaint Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 560);
        setMinimumSize(new Dimension(800, 520));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.COLOR_BG_LIGHT);

        // Main 2-column layout (Left Branding Panel, Right Login Card)
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(UITheme.COLOR_BG_LIGHT);
        GridBagConstraints gbc = new GridBagConstraints();

        // 1. Left Branding Panel
        JPanel leftBrandPanel = createBrandPanel();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.45;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        mainPanel.add(leftBrandPanel, gbc);

        // 2. Right Login Form Panel
        JPanel rightLoginPanel = createLoginFormPanel();
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.weightx = 0.55;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        mainPanel.add(rightLoginPanel, gbc);

        add(mainPanel);
    }

    private JPanel createBrandPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Subtle gradient dark navy
                GradientPaint gp = new GradientPaint(
                        0, 0, UITheme.COLOR_PRIMARY_DARK,
                        0, getHeight(), new Color(30, 58, 138)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(50, 40, 50, 40));

        JLabel lblBadge = new JLabel("CAMPUS HOUSING");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBadge.setForeground(UITheme.COLOR_ACCENT);

        JLabel lblTitle = new JLabel("<html>Hostel Complaint<br>Management<br>System</html>");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("<html>A unified digital desk for students and wardens to report, track, and resolve hostel maintenance requests efficiently.</html>");
        lblSubtitle.setFont(UITheme.FONT_BODY);
        lblSubtitle.setForeground(new Color(203, 213, 225));

        // Feature checklist
        JPanel featureBox = new JPanel();
        featureBox.setLayout(new BoxLayout(featureBox, BoxLayout.Y_AXIS));
        featureBox.setOpaque(false);

        String[] features = {
                "✓ Real-time status tracking",
                "✓ Category-based routing (Water, Power, Wi-Fi)",
                "✓ Role-based access control",
                "✓ Warden resolution remarks"
        };
        for (String feat : features) {
            JLabel lf = new JLabel(feat);
            lf.setFont(UITheme.FONT_BODY);
            lf.setForeground(new Color(226, 232, 240));
            lf.setBorder(new EmptyBorder(4, 0, 4, 0));
            featureBox.add(lf);
        }

        JLabel lblFooter = new JLabel("Secure College Academic Edition • v1.0");
        lblFooter.setFont(UITheme.FONT_SMALL);
        lblFooter.setForeground(UITheme.TEXT_MUTED);

        panel.add(lblBadge);
        panel.add(Box.createVerticalStrut(15));
        panel.add(lblTitle);
        panel.add(Box.createVerticalStrut(15));
        panel.add(lblSubtitle);
        panel.add(Box.createVerticalStrut(30));
        panel.add(featureBox);
        panel.add(Box.createVerticalGlue());
        panel.add(lblFooter);

        return panel;
    }

    private JPanel createLoginFormPanel() {
        JPanel outerPanel = new JPanel(new GridBagLayout());
        outerPanel.setBackground(UITheme.COLOR_BG_LIGHT);

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(380, 460));
        card.setBorder(new EmptyBorder(30, 32, 30, 32));

        JLabel lblHeader = new JLabel("Welcome Back");
        lblHeader.setFont(UITheme.FONT_TITLE_LARGE);
        lblHeader.setForeground(UITheme.COLOR_PRIMARY_DARK);
        lblHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Sign in to your hostel portal account");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_SECONDARY);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Username
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UITheme.FONT_BODY_BOLD);
        lblUser.setForeground(UITheme.TEXT_PRIMARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername = UITheme.createTextField(20);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UITheme.FONT_BODY_BOLD);
        lblPass.setForeground(UITheme.TEXT_PRIMARY);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword = UITheme.createPasswordField(20);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Show/Hide Password Checkbox
        chkShowPassword = new JCheckBox("Show Password");
        chkShowPassword.setFont(UITheme.FONT_SMALL);
        chkShowPassword.setForeground(UITheme.TEXT_SECONDARY);
        chkShowPassword.setOpaque(false);
        chkShowPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShowPassword.addActionListener(e -> {
            if (chkShowPassword.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar('•');
            }
        });

        // Quick Demo Accounts Dropdown (Super helpful for demonstration)
        JPanel demoPanel = new JPanel(new BorderLayout(5, 0));
        demoPanel.setOpaque(false);
        demoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        demoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDemo = new JLabel("Quick Demo Fill:");
        lblDemo.setFont(UITheme.FONT_SMALL);
        lblDemo.setForeground(UITheme.TEXT_SECONDARY);

        String[] demoAccounts = {
                "-- Select Test Role --",
                "Student (student1 / student123)",
                "Student (student2 / student123)",
                "Warden / Admin (admin / admin123)",
                "Warden / Admin (warden / warden123)"
        };
        comboQuickLogin = new JComboBox<>(demoAccounts);
        comboQuickLogin.setFont(UITheme.FONT_SMALL);
        comboQuickLogin.addActionListener(e -> {
            int idx = comboQuickLogin.getSelectedIndex();
            if (idx == 1) {
                txtUsername.setText("student1");
                txtPassword.setText("student123");
            } else if (idx == 2) {
                txtUsername.setText("student2");
                txtPassword.setText("student123");
            } else if (idx == 3) {
                txtUsername.setText("admin");
                txtPassword.setText("admin123");
            } else if (idx == 4) {
                txtUsername.setText("warden");
                txtPassword.setText("warden123");
            }
        });
        demoPanel.add(lblDemo, BorderLayout.WEST);
        demoPanel.add(comboQuickLogin, BorderLayout.CENTER);

        // Buttons
        btnLogin = UITheme.createPrimaryButton("Sign In");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnClear = UITheme.createSecondaryButton("Clear Fields");
        btnClear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnClear.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Actions
        btnLogin.addActionListener(e -> handleLogin());
        btnClear.addActionListener(e -> {
            txtUsername.setText("");
            txtPassword.setText("");
            comboQuickLogin.setSelectedIndex(0);
            txtUsername.requestFocus();
        });

        // Enter key submits login
        txtPassword.addActionListener(e -> handleLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocus());

        // Assemble Card
        card.add(lblHeader);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSub);
        card.add(Box.createVerticalStrut(20));
        card.add(lblUser);
        card.add(Box.createVerticalStrut(5));
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(14));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(5));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(6));
        card.add(chkShowPassword);
        card.add(Box.createVerticalStrut(12));
        card.add(demoPanel);
        card.add(Box.createVerticalStrut(18));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(8));
        card.add(btnClear);

        outerPanel.add(card);
        return outerPanel;
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (ValidationUtil.isEmpty(username)) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your username.",
                    "Input Required", JOptionPane.WARNING_MESSAGE);
            txtUsername.requestFocus();
            return;
        }

        if (ValidationUtil.isEmpty(password)) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your password.",
                    "Input Required", JOptionPane.WARNING_MESSAGE);
            txtPassword.requestFocus();
            return;
        }

        // Disable button while processing
        btnLogin.setEnabled(false);
        btnLogin.setText("Signing In...");

        SwingWorker<User, Void> worker = new SwingWorker<>() {
            @Override
            protected User doInBackground() {
                return userDAO.authenticate(username, password);
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                btnLogin.setText("Sign In");
                try {
                    User authenticatedUser = get();
                    if (authenticatedUser != null) {
                        // Successful login
                        dispose(); // Close login frame

                        if (authenticatedUser.isStudent()) {
                            // Launch Student Dashboard
                            SwingUtilities.invokeLater(() -> new StudentDashboard(authenticatedUser).setVisible(true));
                        } else if (authenticatedUser.isAdmin()) {
                            // Launch Warden / Admin Dashboard
                            SwingUtilities.invokeLater(() -> new WardenDashboard(authenticatedUser).setVisible(true));
                        } else {
                            JOptionPane.showMessageDialog(LoginFrame.this,
                                    "Unrecognized user role: " + authenticatedUser.getRole(),
                                    "Access Denied", JOptionPane.ERROR_MESSAGE);
                        }
                    } else {
                        JOptionPane.showMessageDialog(LoginFrame.this,
                                "Invalid username or password.\nPlease check your credentials and try again.",
                                "Authentication Failed", JOptionPane.ERROR_MESSAGE);
                        txtPassword.setText("");
                        txtPassword.requestFocus();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            "Database error during authentication: " + ex.getMessage(),
                            "Connection Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
