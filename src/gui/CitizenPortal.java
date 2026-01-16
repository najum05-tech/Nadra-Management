package gui;

import dao.CitizenDAO;
import model.Citizen;
import model.CNIC;
import model.UpdateRequest;
import util.UpdateRequestStorage;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Citizen Portal - Public interface for citizens to view their records and request updates.
 */
public class CitizenPortal extends JFrame {
    private CitizenDAO dao = new CitizenDAO();
    private JTextField cnicSearchField;
    private JPanel infoPanel;
    private JPanel statusPanel;
    private JButton viewBtn, requestUpdateBtn, checkStatusBtn;
    private Citizen currentCitizen;

    public CitizenPortal() {
        super("NADRA Pakistan - Citizen Portal");
        initUI();
    }

    private void initUI() {
        setSize(800, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("NADRA Pakistan - Citizen Portal");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(12, 78, 121));
        
        JLabel subtitleLabel = new JLabel("View Your CNIC Information & Request Updates");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);
        headerPanel.add(titlePanel, BorderLayout.WEST);
        
        // Back button
        JButton backBtn = new JButton("← Back to Login");
        backBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        backBtn.setBackground(new Color(200, 200, 200));
        backBtn.setForeground(new Color(80, 80, 80));
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setPreferredSize(new Dimension(140, 35));
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                backBtn.setBackground(new Color(180, 180, 180));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                backBtn.setBackground(new Color(200, 200, 200));
            }
        });
        backBtn.addActionListener(e -> {
            dispose();
            new LoginScreen().setVisible(true);
        });
        headerPanel.add(backBtn, BorderLayout.EAST);

        // Search panel
        JPanel searchPanel = new JPanel();
        searchPanel.setOpaque(true);
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.Y_AXIS));

        JLabel searchLabel = new JLabel("Enter Your CNIC Number to View Your Record");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        searchLabel.setForeground(new Color(12, 78, 121));
        searchLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchPanel.add(searchLabel);
        searchPanel.add(Box.createVerticalStrut(15));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        inputPanel.setOpaque(false);
        
        JLabel cnicLabel = new JLabel("CNIC:");
        cnicLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cnicLabel.setForeground(new Color(80, 80, 80));
        
        cnicSearchField = new JTextField(20);
        cnicSearchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cnicSearchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        cnicSearchField.setPreferredSize(new Dimension(250, 40));
        
        viewBtn = new JButton("View Record");
        viewBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        viewBtn.setBackground(new Color(12, 78, 121));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.setBorderPainted(false);
        viewBtn.setFocusPainted(false);
        viewBtn.setPreferredSize(new Dimension(130, 40));
        viewBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                viewBtn.setBackground(new Color(15, 95, 145));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                viewBtn.setBackground(new Color(12, 78, 121));
            }
        });
        
        inputPanel.add(cnicLabel);
        inputPanel.add(cnicSearchField);
        inputPanel.add(viewBtn);
        inputPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchPanel.add(inputPanel);

        // Info panel (initially hidden)
        infoPanel = new JPanel();
        infoPanel.setOpaque(true);
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setVisible(false);

        // Status panel for update requests (initially hidden)
        statusPanel = new JPanel();
        statusPanel.setOpaque(true);
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusPanel.setVisible(false);

        // View button action
        viewBtn.addActionListener(e -> viewCitizenRecord());

        // Enter key support
        cnicSearchField.addActionListener(e -> viewCitizenRecord());

        // Container for info and status panels
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.add(infoPanel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(statusPanel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(searchPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.SOUTH);
        add(mainPanel);
        
        // Set focus
        SwingUtilities.invokeLater(() -> cnicSearchField.requestFocus());
    }

    private void viewCitizenRecord() {
        String cnic = cnicSearchField.getText().trim();
        
        if (cnic.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter your CNIC number", 
                "Input Required", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validate CNIC format (13 digits)
        if (!cnic.matches("\\d{13}")) {
            JOptionPane.showMessageDialog(this, 
                "Invalid CNIC format!\n\nCNIC must be 13 digits.\nExample: 1234512345678", 
                "Invalid CNIC", 
                JOptionPane.WARNING_MESSAGE);
            cnicSearchField.requestFocus();
            cnicSearchField.selectAll();
            return;
        }

        try {
            setCursor(new Cursor(Cursor.WAIT_CURSOR));
            viewBtn.setEnabled(false);
            
            Citizen citizen = dao.getCitizenByCNIC(cnic);
            
            setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            viewBtn.setEnabled(true);
            
            if (citizen == null) {
                infoPanel.setVisible(false);
                statusPanel.setVisible(false);
                JOptionPane.showMessageDialog(this, 
                    "No record found for CNIC: " + cnic + "\n\nPlease verify your CNIC number and try again.", 
                    "Record Not Found", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            currentCitizen = citizen;
            displayCitizenInfo(citizen);
            displayUpdateRequestStatus(cnic);
            
        } catch (Exception ex) {
            setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            viewBtn.setEnabled(true);
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error retrieving record: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayCitizenInfo(Citizen citizen) {
        infoPanel.removeAll();
        
        JLabel infoTitle = new JLabel("Your CNIC Information");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        infoTitle.setForeground(new Color(12, 78, 121));
        infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(infoTitle);
        infoPanel.add(Box.createVerticalStrut(20));

        // Create info display
        String[][] info = {
            {"Name", citizen.getName() != null ? citizen.getName() : "N/A"},
            {"Father Name", citizen.getFatherName() != null ? citizen.getFatherName() : "N/A"},
            {"Gender", citizen.getGender() != null ? citizen.getGender() : "N/A"},
            {"Date of Birth", citizen.getDateOfBirth() != null ? citizen.getDateOfBirth() : "N/A"},
            {"CNIC Number", citizen.getCnic() != null ? citizen.getCnic() : "N/A"},
            {"Address", citizen.getAddress() != null ? citizen.getAddress() : "N/A"},
            {"Nationality", citizen.getNationality() != null ? citizen.getNationality() : "N/A"}
        };

        CNIC cnicDetails = citizen.getCnicDetails();
        if (cnicDetails != null) {
            if (cnicDetails.getIssueDate() != null && !cnicDetails.getIssueDate().isEmpty()) {
                infoPanel.add(createInfoRow("Issue Date", formatDate(cnicDetails.getIssueDate())));
            }
            if (cnicDetails.getExpiryDate() != null && !cnicDetails.getExpiryDate().isEmpty()) {
                infoPanel.add(createInfoRow("Expiry Date", formatDate(cnicDetails.getExpiryDate())));
            }
        }

        for (String[] row : info) {
            infoPanel.add(createInfoRow(row[0], row[1]));
            infoPanel.add(Box.createVerticalStrut(10));
        }

        infoPanel.add(Box.createVerticalStrut(20));

        // Request update button
        requestUpdateBtn = new JButton("Request Information Update");
        requestUpdateBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        requestUpdateBtn.setBackground(new Color(255, 152, 0));
        requestUpdateBtn.setForeground(Color.WHITE);
        requestUpdateBtn.setBorderPainted(false);
        requestUpdateBtn.setFocusPainted(false);
        requestUpdateBtn.setPreferredSize(new Dimension(250, 45));
        requestUpdateBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        requestUpdateBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        requestUpdateBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                requestUpdateBtn.setBackground(new Color(255, 167, 38));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                requestUpdateBtn.setBackground(new Color(255, 152, 0));
            }
        });
        
        requestUpdateBtn.addActionListener(e -> requestUpdate(citizen));
        infoPanel.add(requestUpdateBtn);

        infoPanel.setVisible(true);
        revalidate();
        repaint();
    }

    private void displayUpdateRequestStatus(String cnic) {
        statusPanel.removeAll();
        
        // Get all requests for this CNIC
        List<UpdateRequest> userRequests = UpdateRequestStorage.getAllRequests().stream()
            .filter(r -> cnic.equals(r.getCnic()))
            .collect(Collectors.toList());

        if (userRequests.isEmpty()) {
            statusPanel.setVisible(false);
            return;
        }

        JLabel statusTitle = new JLabel("Your Update Requests Status");
        statusTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        statusTitle.setForeground(new Color(12, 78, 121));
        statusTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusPanel.add(statusTitle);
        statusPanel.add(Box.createVerticalStrut(15));

        // Create status table
        String[] columns = {"Request ID", "Date", "Status", "Message"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (UpdateRequest req : userRequests) {
            String statusDisplay = getStatusDisplay(req.getStatus());
            String shortMessage = req.getRequestMessage();
            if (shortMessage.length() > 50) {
                shortMessage = shortMessage.substring(0, 50) + "...";
            }
            
            model.addRow(new Object[]{
                req.getRequestId(),
                req.getRequestDate(),
                statusDisplay,
                shortMessage
            });
        }

        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(12, 78, 121));
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(12, 78, 121));
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(700, 150));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusPanel.add(scrollPane);

        // Status legend
        statusPanel.add(Box.createVerticalStrut(15));
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        legendPanel.setOpaque(false);
        legendPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        legendPanel.add(createLegendLabel("⏳ Pending", new Color(255, 152, 0)));
        legendPanel.add(createLegendLabel("✓ Approved", new Color(46, 125, 50)));
        legendPanel.add(createLegendLabel("✗ Rejected", new Color(198, 40, 40)));
        
        statusPanel.add(legendPanel);

        statusPanel.setVisible(true);
        revalidate();
        repaint();
    }

    private JLabel createLegendLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        label.setForeground(color);
        return label;
    }

    private String getStatusDisplay(String status) {
        if ("PENDING".equals(status)) {
            return "⏳ Pending";
        } else if ("APPROVED".equals(status)) {
            return "✓ Approved";
        } else if ("REJECTED".equals(status)) {
            return "✗ Rejected";
        }
        return status;
    }

    private JPanel createInfoRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel labelComp = new JLabel(label + ":");
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 13));
        labelComp.setForeground(new Color(80, 80, 80));
        labelComp.setPreferredSize(new Dimension(150, 25));
        
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        valueComp.setForeground(new Color(20, 20, 20));
        
        row.add(labelComp, BorderLayout.WEST);
        row.add(valueComp, BorderLayout.CENTER);
        
        return row;
    }

    private String formatDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return "N/A";
        // Try to format timestamp if it contains time
        if (dateStr.contains(" ")) {
            try {
                LocalDateTime dateTime = LocalDateTime.parse(dateStr.replace(" ", "T"));
                return dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            } catch (Exception e) {
                return dateStr;
            }
        }
        return dateStr;
    }

    private void requestUpdate(Citizen citizen) {
        JPanel updatePanel = new JPanel();
        updatePanel.setLayout(new BoxLayout(updatePanel, BoxLayout.Y_AXIS));
        updatePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel messageLabel = new JLabel("<html><b>Request Information Update</b><br><br>" +
            "To request changes to your CNIC information, please provide:<br>" +
            "• Your current CNIC: <b>" + citizen.getCnic() + "</b><br>" +
            "• What information needs to be updated<br>" +
            "• Reason for the update<br><br>" +
            "Your request will be reviewed by NADRA administrators.</html>");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        updatePanel.add(messageLabel);

        updatePanel.add(Box.createVerticalStrut(15));

        JTextArea updateRequestArea = new JTextArea(8, 40);
        updateRequestArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        updateRequestArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        updateRequestArea.setLineWrap(true);
        updateRequestArea.setWrapStyleWord(true);
        updateRequestArea.setText("Please describe what information needs to be updated and why...");
        updateRequestArea.setCaretPosition(updateRequestArea.getText().length());
        updateRequestArea.selectAll();
        
        JScrollPane scrollPane = new JScrollPane(updateRequestArea);
        scrollPane.setPreferredSize(new Dimension(500, 150));
        updatePanel.add(scrollPane);

        int result = JOptionPane.showConfirmDialog(this, updatePanel, 
            "Request Information Update", 
            JOptionPane.OK_CANCEL_OPTION, 
            JOptionPane.INFORMATION_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String request = updateRequestArea.getText().trim();
            if (request.isEmpty() || request.equals("Please describe what information needs to be updated and why...")) {
                JOptionPane.showMessageDialog(this, 
                    "Please provide details about the update request.", 
                    "Request Required", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Save the update request
            UpdateRequest updateRequest = new UpdateRequest(
                citizen.getCnic(), 
                citizen.getName(), 
                request
            );
            UpdateRequestStorage.addRequest(updateRequest);

            String confirmation = String.format(
                "Update Request Submitted Successfully!\n\n" +
                "Request ID: %s\n" +
                "CNIC: %s\n" +
                "Name: %s\n\n" +
                "Your request has been received and will be reviewed by NADRA administrators.\n" +
                "You can check the status in the 'Update Requests Status' section below.",
                updateRequest.getRequestId(), citizen.getCnic(), citizen.getName()
            );

            JOptionPane.showMessageDialog(this, confirmation, 
                "Request Submitted", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Refresh the status display
            displayUpdateRequestStatus(citizen.getCnic());
        }
    }
}