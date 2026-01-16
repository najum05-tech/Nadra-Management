package gui;

import dao.CitizenDAO;
import model.Citizen;
import model.CNIC;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.List;

/**
 * Panel to view all citizens using JTable with modern styling.
 */
public class ViewCitizensPanel extends JFrame {
    private final CitizenDAO dao = new CitizenDAO();
    private JTable table;

    public ViewCitizensPanel(Frame owner) {
        super("View All Citizens");
        initUI();
        setSize(1000, 600);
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
        
        JLabel titleLabel = new JLabel("All Registered Citizens");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(12, 78, 121));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        List<Citizen> list = dao.getAllCitizens();
        JLabel countLabel = new JLabel("Total: " + list.size() + " citizens");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        countLabel.setForeground(new Color(100, 100, 100));
        headerPanel.add(countLabel, BorderLayout.EAST);

        // Table setup
        String[] cols = {"Name", "Father Name", "Gender", "DOB", "CNIC", "Address", "Nationality", "Issue Date", "Expiry Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        for (Citizen c : list) {
            CNIC details = c.getCnicDetails();
            String issueDate = (details != null && details.getIssueDate() != null) ? details.getIssueDate() : "";
            String expiryDate = (details != null && details.getExpiryDate() != null) ? details.getExpiryDate() : "";
            model.addRow(new Object[]{
                c.getName() != null ? c.getName() : "",
                c.getFatherName() != null ? c.getFatherName() : "",
                c.getGender() != null ? c.getGender() : "",
                c.getDateOfBirth() != null ? c.getDateOfBirth() : "",
                c.getCnic() != null ? c.getCnic() : "",
                c.getAddress() != null ? c.getAddress() : "",
                c.getNationality() != null ? c.getNationality() : "",
                issueDate,
                expiryDate
            });
        }

        table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.setSelectionBackground(new Color(12, 78, 121));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(220, 220, 220));
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(0, 0));
        
        // Style table header
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(12, 78, 121));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // Enable column resizing and reordering
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        sp.setBackground(Color.WHITE);
        
        // Buttons panel
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JButton refresh = new JButton("🔄 Refresh");
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refresh.setBackground(new Color(25, 118, 210));
        refresh.setForeground(Color.WHITE);
        refresh.setBorderPainted(false);
        refresh.setFocusPainted(false);
        refresh.setPreferredSize(new Dimension(120, 35));
        refresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton export = new JButton("💾 Export CSV");
        export.setFont(new Font("Segoe UI", Font.BOLD, 13));
        export.setBackground(new Color(46, 125, 50));
        export.setForeground(Color.WHITE);
        export.setBorderPainted(false);
        export.setFocusPainted(false);
        export.setPreferredSize(new Dimension(130, 35));
        export.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton close = new JButton("Close");
        close.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        close.setBackground(new Color(200, 200, 200));
        close.setForeground(new Color(80, 80, 80));
        close.setBorderPainted(false);
        close.setFocusPainted(false);
        close.setPreferredSize(new Dimension(100, 35));
        close.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        bottom.add(refresh);
        bottom.add(export);
        bottom.add(close);

        // Hover effects
        refresh.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                refresh.setBackground(new Color(35, 135, 230));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                refresh.setBackground(new Color(25, 118, 210));
            }
        });

        export.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                export.setBackground(new Color(56, 142, 60));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                export.setBackground(new Color(46, 125, 50));
            }
        });

        close.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                close.setBackground(new Color(180, 180, 180));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                close.setBackground(new Color(200, 200, 200));
            }
        });

        refresh.addActionListener(e -> {
            dispose();
            new ViewCitizensPanel((Frame) this.getOwner()).setVisible(true);
        });

        export.addActionListener(e -> {
            List<Citizen> citizens = dao.getAllCitizens();
            if (citizens.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No citizens to export.", 
                    "Export", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            boolean ok = backupToFile(citizens);
            JOptionPane.showMessageDialog(this, 
                ok ? "Data exported successfully to citizens_backup.csv" : "Export failed.", 
                "Export",
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        });

        close.addActionListener(e -> dispose());

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(sp, BorderLayout.CENTER);
        mainPanel.add(bottom, BorderLayout.SOUTH);
        add(mainPanel);
    }

    // Simple CSV backup method
    public static boolean backupToFile(List<Citizen> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("citizens_backup.csv"))) {
            pw.println("name,father_name,gender,dob,cnic,address,nationality,issue_date,expiry_date");
            for (Citizen c : list) {
                CNIC details = c.getCnicDetails();
                String issueDate = (details != null && details.getIssueDate() != null) ? details.getIssueDate() : "";
                String expiryDate = (details != null && details.getExpiryDate() != null) ? details.getExpiryDate() : "";
                pw.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s\n", 
                    escape(c.getName()), escape(c.getFatherName()), escape(c.getGender()), 
                    escape(c.getDateOfBirth()), escape(c.getCnic()), escape(c.getAddress()), 
                    escape(c.getNationality()), escape(issueDate), escape(expiryDate));
            }
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\n", " ").replace(",", " ");
    }
}
