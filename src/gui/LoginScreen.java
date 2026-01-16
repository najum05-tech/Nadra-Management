package gui;

import java.awt.*;
import javax.swing.*;
import service.AuthService;

/**
 * LoginScreen - Updated with optimized layout to prevent component overlapping.
 */
public class LoginScreen extends JFrame {
    private JTextField userField;
    private JPasswordField passField;
    private final AuthService authService;

    public LoginScreen() {
        super("NADRA Pakistan Management - Login");
        authService = new AuthService();
        initUI();
    }

    private void initUI() {
        setSize(550, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel - Reduced top/bottom padding to 20 to save vertical space
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Header panel - Compacted struts and padding
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Logo/Icon placeholder - Reduced height slightly
        JPanel logoPanel = new JPanel();
        logoPanel.setOpaque(false);
        logoPanel.setPreferredSize(new Dimension(80, 80));
        logoPanel.setMaximumSize(new Dimension(80, 80));
        logoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(12, 78, 121), 2),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        logoPanel.setLayout(new BorderLayout());
        JLabel logoLabel = new JLabel("NADRA", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logoLabel.setForeground(new Color(12, 78, 121));
        logoPanel.add(logoLabel, BorderLayout.CENTER);
        logoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel titleLabel = new JLabel("NADRA Pakistan");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(12, 78, 121));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        headerPanel.add(logoPanel);
        headerPanel.add(Box.createVerticalStrut(10));
        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);

        // Login form panel - Reduced internal vertical padding to 25
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(true);
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(25, 35, 25, 35)
        ));

        JLabel loginTitle = new JLabel("Admin Login");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        loginTitle.setForeground(new Color(12, 78, 121));
        loginTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(loginTitle);
        formPanel.add(Box.createVerticalStrut(20));

        // Username field
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLabel.setForeground(new Color(80, 80, 80));
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(userLabel);
        formPanel.add(Box.createVerticalStrut(5));
        
        userField = new JTextField(20);
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        userField.setPreferredSize(new Dimension(300, 40));
        userField.setMaximumSize(new Dimension(400, 40));
        userField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(userField);
        formPanel.add(Box.createVerticalStrut(15));

        // Password field
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passLabel.setForeground(new Color(80, 80, 80));
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(passLabel);
        formPanel.add(Box.createVerticalStrut(5));
        
        passField = new JPasswordField(20);
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        passField.setPreferredSize(new Dimension(300, 40));
        passField.setMaximumSize(new Dimension(400, 40));
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(passField);
        formPanel.add(Box.createVerticalStrut(25));

        // Buttons panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        
        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        loginBtn.setBackground(new Color(12, 78, 121));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setBorderPainted(false);
        loginBtn.setFocusPainted(false);
        loginBtn.setPreferredSize(new Dimension(130, 42));
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton exitBtn = new JButton("Exit");
        exitBtn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        exitBtn.setBackground(new Color(200, 200, 200));
        exitBtn.setForeground(new Color(80, 80, 80));
        exitBtn.setBorderPainted(false);
        exitBtn.setFocusPainted(false);
        exitBtn.setPreferredSize(new Dimension(130, 42));
        exitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        buttonPanel.add(loginBtn);
        buttonPanel.add(exitBtn);
        formPanel.add(buttonPanel);

        // Citizen Portal link - Adjusted padding
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        
        JButton citizenPortalBtn = new JButton("<html><u>Citizen Portal - View Your Record</u></html>");
        citizenPortalBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        citizenPortalBtn.setForeground(new Color(12, 78, 121));
        citizenPortalBtn.setContentAreaFilled(false);
        citizenPortalBtn.setBorderPainted(false);
        citizenPortalBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // --- Listeners & Effects ---

        loginBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { loginBtn.setBackground(new Color(15, 95, 145)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { loginBtn.setBackground(new Color(12, 78, 121)); }
        });

        exitBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { exitBtn.setBackground(new Color(180, 180, 180)); }
            public void mouseExited(java.awt.event.MouseEvent evt) { exitBtn.setBackground(new Color(200, 200, 200)); }
        });

        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both credentials", "Input Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (authService.login(user, pass)) {
                dispose();
                new Dashboard().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password", "Login Failed", JOptionPane.ERROR_MESSAGE);
                passField.setText("");
            }
        });

        exitBtn.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Exit?", "Exit", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) 
                System.exit(0);
        });

        passField.addActionListener(e -> loginBtn.doClick());

        citizenPortalBtn.addActionListener(e -> {
            dispose();
            new CitizenPortal().setVisible(true);
        });

        bottomPanel.add(citizenPortalBtn);

        // Assembly
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(mainPanel);
        
        SwingUtilities.invokeLater(() -> userField.requestFocus());
    }
}