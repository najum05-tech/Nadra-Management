package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import model.Citizen;
import service.NadraManager;

/**
 * Dashboard frame with navigation buttons - modern design.
 */
public class Dashboard extends JFrame {
    private final NadraManager manager = new NadraManager();

    public Dashboard() {
        super("NADRA Pakistan Management - Dashboard");
        initUI();
    }

    private void initUI() {
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header panel
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(12, 78, 121));
        top.setPreferredSize(new Dimension(900, 80));
        top.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        JLabel title = new JLabel("NADRA Pakistan Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        
        JLabel subtitle = new JLabel("Citizen Registration & Management");
        subtitle.setForeground(new Color(200, 220, 240));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.SOUTH);
        
        top.add(titlePanel, BorderLayout.WEST);
        
        // Logout button
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        logoutBtn.setBackground(new Color(200, 50, 50));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setPreferredSize(new Dimension(100, 35));
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                logoutBtn.setBackground(new Color(220, 70, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                logoutBtn.setBackground(new Color(200, 50, 50));
            }
        });
        logoutBtn.addActionListener(e -> {
            int ans = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", 
                "Logout", JOptionPane.YES_NO_OPTION);
            if (ans == JOptionPane.YES_OPTION) {
                dispose();
                new LoginScreen().setVisible(true);
            }
        });
        top.add(logoutBtn, BorderLayout.EAST);

        // Center panel with buttons
        JPanel center = new JPanel(new GridLayout(3, 3, 20, 20));
        center.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        center.setOpaque(false);

        // Create styled buttons
        JButton btnRegister = createStyledButton("Register New Citizen", new Color(46, 125, 50), "➕");
        JButton btnView = createStyledButton("View All Citizens", new Color(25, 118, 210), "👥");
        JButton btnSearch = createStyledButton("Search Citizen by CNIC", new Color(123, 31, 162), "🔍");
        JButton btnUpdateRequests = createStyledButton("View Update Requests", new Color(255, 152, 0), "📝");
        JButton btnDelete = createStyledButton("Delete Citizen", new Color(198, 40, 40), "🗑️");
        JButton btnBackup = createStyledButton("Backup to File", new Color(100, 100, 100), "💾");
        JButton btnExit = createStyledButton("Exit Application", new Color(80, 80, 80), "🚪");

        center.add(btnRegister);
        center.add(btnView);
        center.add(btnSearch);
        center.add(btnUpdateRequests);
        center.add(btnDelete);
        center.add(btnBackup);
        center.add(btnExit);

        // Button actions
        btnRegister.addActionListener(e -> new RegisterCitizenPanel(this, manager).setVisible(true));

        btnView.addActionListener(e -> new ViewCitizensPanel(this).setVisible(true));

        btnUpdateRequests.addActionListener(e -> new ViewUpdateRequestsPanel(this).setVisible(true));

        btnSearch.addActionListener(e -> {
            String cnic = JOptionPane.showInputDialog(this, 
                "Enter CNIC to search:", 
                "Search Citizen", 
                JOptionPane.QUESTION_MESSAGE);
            if (cnic != null && !cnic.trim().isEmpty()) {
                Citizen c = manager.searchCitizen(cnic.trim());
                if (c != null) {
                    String info = String.format(
                        "Citizen Found:\n\n" +
                        "Name: %s\n" +
                        "Father Name: %s\n" +
                        "CNIC: %s\n" +
                        "Gender: %s\n" +
                        "Date of Birth: %s\n" +
                        "Address: %s\n" +
                        "Nationality: %s",
                        c.getName(), c.getFatherName(), c.getCnic(), 
                        c.getGender(), c.getDateOfBirth(), c.getAddress(), c.getNationality()
                    );
                    JOptionPane.showMessageDialog(this, info, "Citizen Found", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "No citizen found with CNIC: " + cnic, 
                        "Not Found", 
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        btnDelete.addActionListener(e -> {
            String cnic = JOptionPane.showInputDialog(this, 
                "Enter CNIC to delete:", 
                "Delete Citizen", 
                JOptionPane.QUESTION_MESSAGE);
            if (cnic != null && !cnic.trim().isEmpty()) {
                int ans = JOptionPane.showConfirmDialog(this, 
                    "Are you sure you want to delete citizen with CNIC:\n" + cnic + "?", 
                    "Confirm Delete", 
                    JOptionPane.YES_NO_OPTION, 
                    JOptionPane.WARNING_MESSAGE);
                if (ans == JOptionPane.YES_OPTION) {
                    boolean ok = manager.deleteCitizen(cnic.trim());
                    JOptionPane.showMessageDialog(this, 
                        ok ? "Citizen deleted successfully." : "Delete failed. Citizen may not exist.", 
                        ok ? "Success" : "Error",
                        ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnBackup.addActionListener(e -> {
            List<Citizen> list = manager.viewAllCitizens();
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No citizens to backup.", 
                    "Backup", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            boolean ok = ViewCitizensPanel.backupToFile(list);
            JOptionPane.showMessageDialog(this, 
                ok ? "Backup saved successfully to citizens_backup.csv" : "Backup failed.", 
                "Backup",
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        });

        btnExit.addActionListener(e -> {
            int ans = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to exit?", 
                "Exit", 
                JOptionPane.YES_NO_OPTION);
            if (ans == JOptionPane.YES_OPTION) System.exit(0);
        });

        mainPanel.add(top, BorderLayout.NORTH);
        mainPanel.add(center, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JButton createStyledButton(String text, Color bgColor, String icon) {
        JButton btn = new JButton("<html><center>" + icon + "<br>" + text + "</center></html>");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 120));
        
        // Hover effect
        Color hoverColor = new Color(
            Math.min(255, bgColor.getRed() + 20),
            Math.min(255, bgColor.getGreen() + 20),
            Math.min(255, bgColor.getBlue() + 20)
        );
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });
        
        return btn;
    }
}
