package gui;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.UpdateRequest;
import util.UpdateRequestStorage;


/**
 * Panel to view and manage citizen update requests.
 */
public class ViewUpdateRequestsPanel extends JFrame {
    private JTable table;
    private DefaultTableModel model;

    public ViewUpdateRequestsPanel(Frame owner) {
        super("Citizen Update Requests");
        initUI();
        setSize(900, 600);
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel("Citizen Update Requests");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(12, 78, 121));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        updateRequestCount();

        // Table setup
        String[] cols = {"Request ID", "CNIC", "Citizen Name", "Request Date", "Status", "Message"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            @Override
            public Class<?> getColumnClass(int column) {
                return String.class;
            }
        };
        
        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(60);
        table.setSelectionBackground(new Color(12, 78, 121));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        
        // Enable word wrapping for message column
        table.getColumnModel().getColumn(5).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JTextArea textArea = new JTextArea(value != null ? value.toString() : "");
                textArea.setWrapStyleWord(true);
                textArea.setLineWrap(true);
                textArea.setFont(table.getFont());
                textArea.setSize(table.getColumnModel().getColumn(column).getWidth(), getPreferredSize().height);
                if (isSelected) {
                    textArea.setBackground(table.getSelectionBackground());
                    textArea.setForeground(table.getSelectionForeground());
                } else {
                    textArea.setBackground(table.getBackground());
                    textArea.setForeground(table.getForeground());
                }
                return textArea;
            }
        });
        
        // Style table header
        javax.swing.table.JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(12, 78, 121));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // Set column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(300);
        
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        sp.setBackground(Color.WHITE);
        
        // Buttons panel
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JButton viewDetails = new JButton("📋 View Details");
        viewDetails.setFont(new Font("Segoe UI", Font.BOLD, 13));
        viewDetails.setBackground(new Color(25, 118, 210));
        viewDetails.setForeground(Color.WHITE);
        viewDetails.setBorderPainted(false);
        viewDetails.setFocusPainted(false);
        viewDetails.setPreferredSize(new Dimension(140, 35));
        viewDetails.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton approve = new JButton("✓ Approve");
        approve.setFont(new Font("Segoe UI", Font.BOLD, 13));
        approve.setBackground(new Color(46, 125, 50));
        approve.setForeground(Color.WHITE);
        approve.setBorderPainted(false);
        approve.setFocusPainted(false);
        approve.setPreferredSize(new Dimension(120, 35));
        approve.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton reject = new JButton("✗ Reject");
        reject.setFont(new Font("Segoe UI", Font.BOLD, 13));
        reject.setBackground(new Color(198, 40, 40));
        reject.setForeground(Color.WHITE);
        reject.setBorderPainted(false);
        reject.setFocusPainted(false);
        reject.setPreferredSize(new Dimension(120, 35));
        reject.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton refresh = new JButton("🔄 Refresh");
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refresh.setBackground(new Color(255, 152, 0));
        refresh.setForeground(Color.WHITE);
        refresh.setBorderPainted(false);
        refresh.setFocusPainted(false);
        refresh.setPreferredSize(new Dimension(120, 35));
        refresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton close = new JButton("Close");
        close.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        close.setBackground(new Color(200, 200, 200));
        close.setForeground(new Color(80, 80, 80));
        close.setBorderPainted(false);
        close.setFocusPainted(false);
        close.setPreferredSize(new Dimension(100, 35));
        close.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        bottom.add(viewDetails);
        bottom.add(approve);
        bottom.add(reject);
        bottom.add(refresh);
        bottom.add(close);

        // Add hover effects and actions
        addHoverEffect(viewDetails, new Color(35, 135, 230));
        addHoverEffect(approve, new Color(56, 142, 60));
        addHoverEffect(reject, new Color(220, 60, 70));
        addHoverEffect(refresh, new Color(255, 167, 38));
        addHoverEffect(close, new Color(180, 180, 180));

        viewDetails.addActionListener(e -> viewRequestDetails());
        approve.addActionListener(e -> updateRequestStatus("APPROVED"));
        reject.addActionListener(e -> updateRequestStatus("REJECTED"));
        refresh.addActionListener(e -> refreshTable());
        close.addActionListener(e -> dispose());

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(sp, BorderLayout.CENTER);
        mainPanel.add(bottom, BorderLayout.SOUTH);
        add(mainPanel);
        
        refreshTable();
    }

    private void updateRequestCount() {
        List<UpdateRequest> pending = UpdateRequestStorage.getPendingRequests();
        JLabel countLabel = new JLabel("Pending: " + pending.size() + " requests");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        countLabel.setForeground(new Color(100, 100, 100));
    }

    private void addHoverEffect(JButton btn, Color hoverColor) {
        Color originalColor = btn.getBackground();
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(originalColor);
            }
        });
    }

    private void refreshTable() {
        model.setRowCount(0);
        List<UpdateRequest> requests = UpdateRequestStorage.getAllRequests();
        for (UpdateRequest req : requests) {
            String status = req.getStatus();
            String statusDisplay = status;
            if ("PENDING".equals(status)) {
                statusDisplay = "⏳ Pending";
            } else if ("APPROVED".equals(status)) {
                statusDisplay = "✓ Approved";
            } else if ("REJECTED".equals(status)) {
                statusDisplay = "✗ Rejected";
            }
            
            String message = req.getRequestMessage();
            if (message.length() > 100) {
                message = message.substring(0, 100) + "...";
            }
            
            model.addRow(new Object[]{
                req.getRequestId(),
                req.getCnic(),
                req.getCitizenName(),
                req.getRequestDate(),
                statusDisplay,
                message
            });
        }
        updateRequestCount();
    }

    private UpdateRequest getSelectedRequest() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, 
                "Please select a request from the table", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String requestId = (String) model.getValueAt(row, 0);
        return UpdateRequestStorage.getRequestById(requestId);
    }

    private void viewRequestDetails() {
        UpdateRequest request = getSelectedRequest();
        if (request == null) return;

        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        StringBuilder details = new StringBuilder();
        details.append("<html><body style='font-family: Segoe UI; font-size: 12px;'>");
        details.append("<h2>Request Details</h2>");
        details.append("<p><b>Request ID:</b> ").append(request.getRequestId()).append("</p>");
        details.append("<p><b>CNIC:</b> ").append(request.getCnic()).append("</p>");
        details.append("<p><b>Citizen Name:</b> ").append(request.getCitizenName()).append("</p>");
        details.append("<p><b>Request Date:</b> ").append(request.getRequestDate()).append("</p>");
        details.append("<p><b>Status:</b> ").append(request.getStatus()).append("</p>");
        details.append("<p><b>Request Message:</b></p>");
        details.append("<p style='border: 1px solid #ddd; padding: 10px; background-color: #f5f5f5;'>")
               .append(request.getRequestMessage().replace("\n", "<br>"))
               .append("</p>");
        details.append("</body></html>");

        JLabel detailsLabel = new JLabel(details.toString());
        detailsPanel.add(detailsLabel, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(detailsPanel);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, 
            "Update Request Details", 
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateRequestStatus(String newStatus) {
        UpdateRequest request = getSelectedRequest();
        if (request == null) return;

        String action = "APPROVED".equals(newStatus) ? "approve" : "reject";
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to " + action + " this request?\n\n" +
            "Request ID: " + request.getRequestId() + "\n" +
            "Citizen: " + request.getCitizenName() + " (" + request.getCnic() + ")",
            "Confirm " + (action.equals("approve") ? "Approval" : "Rejection"),
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            UpdateRequestStorage.updateRequestStatus(request.getRequestId(), newStatus);
            refreshTable();
            JOptionPane.showMessageDialog(this, 
                "Request " + newStatus.toLowerCase() + " successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
}

