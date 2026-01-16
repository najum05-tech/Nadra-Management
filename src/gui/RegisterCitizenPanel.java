package gui;

import java.awt.*;
import javax.swing.*;
import model.Citizen;
import service.NadraManager;
import util.DBUtil;

public class RegisterCitizenPanel extends JFrame {
    private JTextField nameField, fatherField, genderField, dobField, addressField, nationalityField;
    private final NadraManager manager;

    public RegisterCitizenPanel(Frame owner, NadraManager manager) {
        super("Register New Citizen");
        this.manager = manager;
        initUI();
        setSize(550, 550);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void initUI() {
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        JLabel titleLabel = new JLabel("Register New Citizen");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(12, 78, 121));
        headerPanel.add(titleLabel);

        // Form panel with scroll pane
        JPanel formPanel = new JPanel();
        formPanel.setOpaque(true);
        formPanel.setBackground(Color.WHITE);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        
        // Wrap form panel in scroll pane
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Initialize fields
        nameField = new JTextField(20);
        fatherField = new JTextField(20);
        dobField = new JTextField(20);
        addressField = new JTextField(20);
        nationalityField = new JTextField(20);
        
        // Name field
        JPanel namePanel = createFormField("Name *", nameField);
        namePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(namePanel);
        formPanel.add(Box.createVerticalStrut(15));

        // Father Name field
        JPanel fatherPanel = createFormField("Father Name *", fatherField);
        fatherPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(fatherPanel);
        formPanel.add(Box.createVerticalStrut(15));

        // Gender field with dropdown
        JPanel genderPanel = new JPanel(new BorderLayout(0, 5));
        genderPanel.setOpaque(false);
        genderPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel genderLabel = new JLabel("Gender *");
        genderLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        genderLabel.setForeground(new Color(80, 80, 80));
        genderPanel.add(genderLabel, BorderLayout.NORTH);
        String[] genders = {"", "Male", "Female", "Other"};
        JComboBox<String> genderCombo = new JComboBox<>(genders);
        genderCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        genderCombo.setPreferredSize(new Dimension(200, 40));
        genderCombo.setEditable(true);
        genderField = (JTextField) genderCombo.getEditor().getEditorComponent();
        genderPanel.add(genderCombo, BorderLayout.CENTER);
        formPanel.add(genderPanel);
        formPanel.add(Box.createVerticalStrut(15));

        // Date of Birth field
        JPanel dobPanel = createFormField("Date of Birth (YYYY-MM-DD) *", dobField);
        dobPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(dobPanel);
        formPanel.add(Box.createVerticalStrut(15));

        // Address field
        JPanel addressPanel = createFormField("Address *", addressField);
        addressPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(addressPanel);
        formPanel.add(Box.createVerticalStrut(15));

        // Nationality field
        JPanel nationalityPanel = createFormField("Nationality *", nationalityField);
        nationalityPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(nationalityPanel);
        formPanel.add(Box.createVerticalStrut(25));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JButton submit = new JButton("Register");
        submit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submit.setBackground(new Color(46, 125, 50));
        submit.setForeground(Color.WHITE);
        submit.setBorderPainted(false);
        submit.setFocusPainted(false);
        submit.setPreferredSize(new Dimension(130, 40));
        submit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton cancel = new JButton("Cancel");
        cancel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancel.setBackground(new Color(200, 200, 200));
        cancel.setForeground(new Color(80, 80, 80));
        cancel.setBorderPainted(false);
        cancel.setFocusPainted(false);
        cancel.setPreferredSize(new Dimension(130, 40));
        cancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        buttonPanel.add(submit);
        buttonPanel.add(cancel);

        formPanel.add(buttonPanel);
        formPanel.add(Box.createVerticalGlue());

        // Hover effects
        submit.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                submit.setBackground(new Color(56, 142, 60));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                submit.setBackground(new Color(46, 125, 50));
            }
        });

        cancel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                cancel.setBackground(new Color(180, 180, 180));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                cancel.setBackground(new Color(200, 200, 200));
            }
        });

        submit.addActionListener(e -> {
            try {
                // Validate database connection first
                if (!DBUtil.testConnection()) {
                    JOptionPane.showMessageDialog(RegisterCitizenPanel.this, 
                        "Database connection failed!\n\n" +
                        "Please ensure:\n" +
                        "1. MySQL server is running\n" +
                        "2. Database 'nadra_db' exists\n" +
                        "3. Username and password in DBUtil.java are correct\n\n" +
                        "Check the console for detailed error messages.",
                        "Database Connection Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Validate input fields
                String name = nameField.getText().trim();
                String father = fatherField.getText().trim();
                String gender = genderField.getText().trim();
                String dob = dobField.getText().trim();
                String address = addressField.getText().trim();
                String nationality = nationalityField.getText().trim();

                if (name.isEmpty() || father.isEmpty() || gender.isEmpty() || 
                    dob.isEmpty() || address.isEmpty() || nationality.isEmpty()) {
                    JOptionPane.showMessageDialog(RegisterCitizenPanel.this, 
                        "Please fill in all required fields (*)", 
                        "Validation Error", 
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Validate date format - more flexible
                String dobTrimmed = dob.trim();
                if (!dobTrimmed.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    JOptionPane.showMessageDialog(RegisterCitizenPanel.this, 
                        "Date of Birth must be in format YYYY-MM-DD\n\nExample: 1990-01-15\n\nPlease enter a valid date.", 
                        "Invalid Date Format", 
                        JOptionPane.WARNING_MESSAGE);
                    dobField.requestFocus();
                    dobField.selectAll();
                    return;
                }
                
                // Additional date validation
                try {
                    String[] parts = dobTrimmed.split("-");
                    int year = Integer.parseInt(parts[0]);
                    int month = Integer.parseInt(parts[1]);
                    int day = Integer.parseInt(parts[2]);
                    
                    if (year < 1900 || year > 2024) {
                        throw new NumberFormatException("Year must be between 1900 and 2024");
                    }
                    if (month < 1 || month > 12) {
                        throw new NumberFormatException("Month must be between 01 and 12");
                    }
                    if (day < 1 || day > 31) {
                        throw new NumberFormatException("Day must be between 01 and 31");
                    }
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException ex) {
                    JOptionPane.showMessageDialog(RegisterCitizenPanel.this, 
                        "Invalid date values!\n\nPlease enter a valid date in format YYYY-MM-DD\nExample: 1990-01-15", 
                        "Invalid Date", 
                        JOptionPane.WARNING_MESSAGE);
                    dobField.requestFocus();
                    dobField.selectAll();
                    return;
                }

                // Show processing message
                setCursor(new Cursor(Cursor.WAIT_CURSOR));
                submit.setEnabled(false);
                
                Citizen citizen = new Citizen(name, father, gender, dobTrimmed, address, nationality);
                boolean ok = manager.addCitizen(citizen);
                
                setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                submit.setEnabled(true);
                
                if (ok) {
                    String message = String.format(
                        "Citizen registered successfully!\n\n" +
                        "Name: %s\n" +
                        "CNIC: %s\n\n" +
                        "The citizen has been saved to the database.",
                        name, citizen.getCnic()
                    );
                    JOptionPane.showMessageDialog(RegisterCitizenPanel.this, 
                        message, 
                        "Registration Successful", 
                        JOptionPane.INFORMATION_MESSAGE);
                    // Clear fields
                    nameField.setText("");
                    fatherField.setText("");
                    genderField.setText("");
                    dobField.setText("");
                    addressField.setText("");
                    nationalityField.setText("");
                    nameField.requestFocus();
                } else {
                    String reason = null;
                    try {
                        // Try to fetch detailed error from manager/DAO
                        reason = manager.getLastErrorMessage();
                    } catch (Throwable t) {
                        // ignore
                    }
                    String message = "Registration failed!\n\n";
                    if (reason != null && !reason.trim().isEmpty()) {
                        message += "Reason: " + reason + "\n\n";
                    }
                    message += "Possible fixes:\n" +
                            "• Ensure database connection is OK\n" +
                            "• CNIC may already exist (try again)\n" +
                            "• Check data format\n\n" +
                            "See console logs for details.";
                    JOptionPane.showMessageDialog(RegisterCitizenPanel.this, 
                        message, 
                        "Registration Failed", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                submit.setEnabled(true);
                ex.printStackTrace();
                String errorMsg = ex.getMessage();
                if (errorMsg == null || errorMsg.isEmpty()) {
                    errorMsg = "An unexpected error occurred. Please check the console for details.";
                }
                JOptionPane.showMessageDialog(RegisterCitizenPanel.this, 
                    "Error: " + errorMsg, 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        cancel.addActionListener(e -> dispose());

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        add(mainPanel);
        
        // Set focus to first field
        SwingUtilities.invokeLater(() -> nameField.requestFocus());
    }

    private JPanel createFormField(String labelText, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(80, 80, 80));
        
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        field.setPreferredSize(new Dimension(300, 40));
        field.setMaximumSize(new Dimension(400, 40));
        
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        
        return panel;
    }
}
