package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.CNIC;
import model.Citizen;
import util.DBUtil;

/**
 * JDBC-based DAO for Citizen.
 */
public class CitizenDAO {

    private String lastErrorMessage;
    private boolean schemaChecked = false;
    private boolean hasIssueDate = true;
    private boolean hasExpiryDate = true;
    private String issueDateColumn = "issue_date";
    private String expiryDateColumn = "expiry_date";
    private boolean hasLegacyIssueDate = false; // common typo column: isuue_date

    private void ensureSchemaFlags(Connection conn) {
        if (schemaChecked) return;
        try {
            // Use information_schema (more reliable across MySQL setups than DatabaseMetaData patterns)
            boolean hasIssue = columnExists(conn, "issue_date");
            boolean hasTypoIssue = columnExists(conn, "isuue_date");
            hasLegacyIssueDate = hasTypoIssue;
            if (hasIssue) {
                hasIssueDate = true;
                issueDateColumn = "issue_date";
            } else {
                // No new issue_date column; fall back to legacy typo column if present
                if (hasTypoIssue) {
                    hasIssueDate = true;
                    issueDateColumn = "isuue_date";
                } else {
                    hasIssueDate = false;
                    issueDateColumn = "issue_date";
                }
            }

            boolean hasExpiry = columnExists(conn, "expiry_date");
            boolean hasTypoExpiry = columnExists(conn, "expairy_date");
            if (hasExpiry) {
                hasExpiryDate = true;
                expiryDateColumn = "expiry_date";
            } else if (hasTypoExpiry) {
                hasExpiryDate = true;
                expiryDateColumn = "expairy_date";
            } else {
                hasExpiryDate = false;
                expiryDateColumn = "expiry_date";
            }
        } catch (SQLException e) {
            // If we can't check, assume present and let SQL fail with a clear message.
            hasIssueDate = true;
            hasExpiryDate = true;
            issueDateColumn = "issue_date";
            expiryDateColumn = "expiry_date";
        } finally {
            schemaChecked = true;
        }
    }

    private boolean columnExists(Connection conn, String columnName) throws SQLException {
        String sql = "SELECT 1 FROM information_schema.COLUMNS " +
                "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'citizens' AND COLUMN_NAME = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean insertCitizen(Citizen c) {
        try (Connection conn = DBUtil.getConnection()) {
            ensureSchemaFlags(conn);

            // Build SQL dynamically based on which columns actually exist
            StringBuilder cols = new StringBuilder("name, father_name, gender, dob, cnic, address, nationality");
            StringBuilder vals = new StringBuilder("?, ?, ?, ?, ?, ?, ?");
            // If both issue_date and legacy isuue_date exist, we must populate BOTH (legacy is often NOT NULL)
            boolean includeIssue = hasIssueDate;
            boolean includeLegacyIssue = hasLegacyIssueDate && !"isuue_date".equals(issueDateColumn);
            boolean includeExpiry = hasExpiryDate;
            if (includeIssue) {
                cols.append(", ").append(issueDateColumn);
                vals.append(", ?");
            }
            if (includeLegacyIssue) {
                cols.append(", isuue_date");
                vals.append(", ?");
            }
            if (includeExpiry) {
                cols.append(", ").append(expiryDateColumn);
                vals.append(", ?");
            }
            String sql = "INSERT INTO citizens (" + cols + ") VALUES (" + vals + ")";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getFatherName());
            ps.setString(3, c.getGender());
            ps.setString(4, c.getDateOfBirth());
            ps.setString(5, c.getCnic());
            ps.setString(6, c.getAddress());
            ps.setString(7, c.getNationality());
            int idx = 8;
            if (includeIssue || includeExpiry) {
                CNIC details = c.getCnicDetails();
                if (details == null) details = new CNIC();
                if (includeIssue) {
                    ps.setString(idx++, details.getIssueDate());
                }
                if (includeLegacyIssue) {
                    ps.setString(idx++, details.getIssueDate());
                }
                if (includeExpiry) {
                    ps.setString(idx, details.getExpiryDate());
                }
            }
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Citizen inserted successfully: " + c.getName() + " (CNIC: " + c.getCnic() + ")");
                lastErrorMessage = null;
            }
            return rows > 0;
            }
        } catch (SQLException ex) {
            System.err.println("Error inserting citizen: " + ex.getMessage());
            if (ex.getErrorCode() == 1062) { // Duplicate entry
                System.err.println("CNIC already exists in database");
            }
            // If schema is missing columns, mark flags and guide user
            if (ex.getMessage() != null && ex.getMessage().contains("Unknown column") && ex.getMessage().contains("issue_date")) {
                hasIssueDate = false;
                hasExpiryDate = false;
                schemaChecked = true;
                System.err.println("Detected older citizens table schema (missing issue_date/expiry_date).");
                System.err.println("The app will fall back, but you should run the updated create_db.sql or allow schema migration.");
            }
            ex.printStackTrace();
            lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    public boolean deleteCitizen(String cnic) {
        String sql = "DELETE FROM citizens WHERE cnic = ?";
        try (Connection conn = DBUtil.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cnic);
            int rows = ps.executeUpdate();
            lastErrorMessage = null;
            return rows > 0;
        } catch (SQLException ex) {
            ex.printStackTrace();
            lastErrorMessage = ex.getMessage();
            return false;
        }
    }

    public Citizen getCitizenByCNIC(String cnic) {
        String sql = "SELECT * FROM citizens WHERE cnic = ?";
        try (Connection conn = DBUtil.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cnic);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRowToCitizen(rs);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            lastErrorMessage = ex.getMessage();
        }
        return null;
    }

    public List<Citizen> getAllCitizens() {
        List<Citizen> list = new ArrayList<>();
        String sql = "SELECT * FROM citizens";
        try (Connection conn = DBUtil.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRowToCitizen(rs));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            lastErrorMessage = ex.getMessage();
        }
        return list;
    }

    private Citizen mapRowToCitizen(ResultSet rs) throws SQLException {
        Citizen c = new Citizen();
        c.setName(rs.getString("name"));
        c.setFatherName(rs.getString("father_name"));
        c.setGender(rs.getString("gender"));
        c.setDateOfBirth(rs.getString("dob"));
        c.setCnic(rs.getString("cnic"));
        c.setAddress(rs.getString("address"));
        c.setNationality(rs.getString("nationality"));
        String issue = null;
        String expiry = null;
        try { issue = rs.getString("issue_date"); } catch (SQLException ignored) {}
        if (issue == null) {
            try { issue = rs.getString("isuue_date"); } catch (SQLException ignored) {}
        }
        try { expiry = rs.getString("expiry_date"); } catch (SQLException ignored) {}
        if (expiry == null) {
            try { expiry = rs.getString("expairy_date"); } catch (SQLException ignored) {}
        }
        CNIC details = new CNIC(rs.getString("cnic"), issue, expiry);
        c.setCnicDetails(details);
        return c;
    }

    public String getLastErrorMessage() {
        return lastErrorMessage;
    }
}
