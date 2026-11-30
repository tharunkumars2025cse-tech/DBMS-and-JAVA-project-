import com.formdev.flatlaf.FlatLightLaf;
import database.DBConnection;
import ui.LoginFrame;

import javax.swing.*;
import java.awt.*;

/**
 * Main application entry point for the Hostel Complaint Management System.
 * Initializes FlatLaf modern UI theme, verifies database connectivity, 
 * and starts the desktop application on the Event Dispatch Thread.
 */
public class Main {

    public static void main(String[] args) {
        // 1. Set Modern FlatLaf Look and Feel with graceful fallback
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }

        // Configure UI global properties for high DPI displays
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("ProgressBar.arc", 6);

        // 2. Launch Application on Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            // Verify MySQL Database connection
            boolean dbConnected = DBConnection.testConnection();
            if (!dbConnected) {
                int option = JOptionPane.showOptionDialog(
                        null,
                        "<html><body style='width: 360px;'>" +
                        "<h3 style='color: #DC2626; margin: 0;'>Database Connection Warning</h3><br>" +
                        "Could not connect to MySQL server at: <br><code>" + DBConnection.getDbUrl() + "</code><br><br>" +
                        "Please verify that:<br>" +
                        "1. MySQL Server is running on port 3306.<br>" +
                        "2. Database <b>hostel_complaint_db</b> exists (execute <code>database/hostel_complaint_db.sql</code>).<br>" +
                        "3. Credentials in <code>src/main/resources/db.properties</code> match your local MySQL configuration.<br><br>" +
                        "Would you like to continue to the Login screen anyway?" +
                        "</body></html>",
                        "MySQL Connection Check",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        new Object[]{"Continue to Login", "Configure Credentials"},
                        "Continue to Login"
                );

                if (option == 1) {
                    showDbConfigDialog();
                }
            }

            // Display Login Frame
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }

    /**
     * Helper dialog for adjusting database credentials at runtime if required.
     */
    private static void showDbConfigDialog() {
        JTextField tfUrl = new JTextField(DBConnection.getDbUrl(), 30);
        JTextField tfUser = new JTextField(DBConnection.getDbUser(), 20);
        JPasswordField pfPass = new JPasswordField(DBConnection.getDbPassword(), 20);

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("MySQL JDBC URL:"));
        panel.add(tfUrl);
        panel.add(new JLabel("Username:"));
        panel.add(tfUser);
        panel.add(new JLabel("Password:"));
        panel.add(pfPass);

        int res = JOptionPane.showConfirmDialog(null, panel, "Configure MySQL Credentials", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            DBConnection.configure(tfUrl.getText().trim(), tfUser.getText().trim(), new String(pfPass.getPassword()));
            if (DBConnection.testConnection()) {
                JOptionPane.showMessageDialog(null, "MySQL Connected Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Still unable to connect with new credentials.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
