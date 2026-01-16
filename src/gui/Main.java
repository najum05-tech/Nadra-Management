package gui;

import javax.swing.*;
import util.DBUtil;

/**
 * Main launcher for the NADRA application.
 *
 * Behavior:
 * - By default opens the `LoginScreen`.
 * - If environment variable `NADRA_AUTO_LOGIN=true` is set, opens `Dashboard` directly (useful for testing).
 * - If environment variable `NADRA_SHOW_DB=true` is set, prints DB connection info to console.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Test database connection on startup
            if (!DBUtil.testConnection()) {
                JOptionPane.showMessageDialog(null, 
                    "Database connection failed!\n\n" +
                    "Please ensure:\n" +
                    "1. MySQL server is running\n" +
                    "2. Database 'nadra_db' exists (run create_db.sql)\n" +
                    "3. Connection settings in DBUtil.java are correct\n\n" +
                    "The application will continue but database operations may fail.",
                    "Database Connection Error", 
                    JOptionPane.WARNING_MESSAGE);
            } else {
                // Ensure schema has required columns (issue_date, expiry_date)
                DBUtil.ensureCitizenSchema();
            }
            
            // optional: show DB connection info for debugging
            try {
                if ("true".equalsIgnoreCase(System.getenv("NADRA_SHOW_DB"))) {
                    System.out.println(DBUtil.getConnection().getMetaData().getURL());
                }
            } catch (Exception ex) {
                System.err.println("DB info: " + ex.getMessage());
            }

            boolean auto = "true".equalsIgnoreCase(System.getenv("NADRA_AUTO_LOGIN"));
            boolean citizen = "true".equalsIgnoreCase(System.getenv("NADRA_CITIZEN_PORTAL"));
            if (auto) {
                new Dashboard().setVisible(true);
            } else if (citizen) {
                new CitizenPortal().setVisible(true);
            } else {
                LoginScreen ls = new LoginScreen();
                ls.setVisible(true);
            }
        });
    }
}
