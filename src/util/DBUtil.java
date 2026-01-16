package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

public class DBUtil {

    private static final String URL =
        getOrDefault("NADRA_DB_URL",
            "jdbc:mysql://localhost:3306/nadra_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
    private static final String USER = getOrDefault("NADRA_DB_USER", "root");
    private static final String PASSWORD = getOrDefault("NADRA_DB_PASS", "");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL Driver Loaded");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL Driver NOT Found");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            // Test the connection
            if (conn != null && !conn.isClosed()) {
                System.out.println("Database connection established successfully");
                System.out.println("Using DB URL: " + URL);
                System.out.println("Using DB USER: " + USER);
            }
            return conn;
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            System.err.println("Please ensure:");
            System.err.println("1. MySQL server is running");
            System.err.println("2. Database 'nadra_db' exists (run create_db.sql)");
            System.err.println("3. Username and password are correct");
            System.err.println("Current configured DB URL: " + URL);
            System.err.println("Current configured DB USER: " + USER);
            throw e;
        }
    }

    public static void ensureCitizenSchema() {
        // Make schema tolerant to older tables that don't have issue_date/expiry_date columns.
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            // Fix common typo: isuue_date -> issue_date
            try {
                st.executeUpdate("ALTER TABLE citizens CHANGE COLUMN isuue_date issue_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
                System.out.println("Schema update: renamed citizens.isuue_date -> issue_date");
            } catch (SQLException e) {
                // Ignore if column doesn't exist / already correct
            }

            // If typo column still exists and is NOT NULL with no default, make it easier to insert into.
            // (We also still populate it in code, but this prevents failures if schema differs.)
            try {
                st.executeUpdate("ALTER TABLE citizens MODIFY COLUMN isuue_date VARCHAR(20) NULL");
                System.out.println("Schema update: made citizens.isuue_date nullable");
            } catch (SQLException e) {
                // ignore
            }

            // Ensure id is AUTO_INCREMENT (some schemas may have plain INT id)
            try {
                st.executeUpdate("ALTER TABLE citizens MODIFY COLUMN id INT NOT NULL AUTO_INCREMENT");
                System.out.println("Schema update: ensured citizens.id is AUTO_INCREMENT");
            } catch (SQLException e) {
                // Ignore if not applicable / already auto_increment
                System.err.println("Schema update (id AUTO_INCREMENT) skipped/failed: " + e.getMessage());
            }

            // Ensure PRIMARY KEY on id
            try {
                st.executeUpdate("ALTER TABLE citizens ADD PRIMARY KEY (id)");
                System.out.println("Schema update: ensured citizens.id is PRIMARY KEY");
            } catch (SQLException e) {
                // Ignore if already primary key
                // 1068/1061 are common for already having a primary key / duplicate key name
                if (e.getErrorCode() != 1068 && e.getErrorCode() != 1061) {
                    System.err.println("Schema update (primary key) skipped/failed: " + e.getMessage());
                }
            }

            // Add issue_date if missing
            try {
                st.executeUpdate("ALTER TABLE citizens ADD COLUMN issue_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
                System.out.println("Schema update: added citizens.issue_date");
            } catch (SQLException e) {
                // 1060 = Duplicate column name
                if (e.getErrorCode() != 1060) {
                    System.err.println("Schema update (issue_date) skipped/failed: " + e.getMessage());
                }
            }

            // Add expiry_date if missing
            try {
                st.executeUpdate("ALTER TABLE citizens ADD COLUMN expiry_date TIMESTAMP NULL");
                System.out.println("Schema update: added citizens.expiry_date");
            } catch (SQLException e) {
                if (e.getErrorCode() != 1060) {
                    System.err.println("Schema update (expiry_date) skipped/failed: " + e.getMessage());
                }
            }
        } catch (SQLException e) {
            System.err.println("Schema check failed: " + e.getMessage());
        }
    }
    
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                // Test if database exists by trying to query
                try {
                    conn.getMetaData().getCatalogs();
                    System.out.println("Database connection test: SUCCESS");
                    return true;
                } catch (SQLException e) {
                    System.err.println("Database exists but cannot access: " + e.getMessage());
                    return false;
                }
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Database connection test: FAILED - " + e.getMessage());
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.contains("Unknown database")) {
                System.err.println("ERROR: Database 'nadra_db' does not exist!");
                System.err.println("Please run the create_db.sql script to create the database.");
            } else if (msg.contains("Access denied")) {
                System.err.println("ERROR: Access denied. Please check username and password.");
            } else if (msg.contains("Communications link failure")) {
                System.err.println("ERROR: Cannot connect to MySQL server. Is it running?");
            }
            return false;
        }
    }

    private static String getOrDefault(String key, String defaultValue) {
        String env = System.getenv(key);
        if (env != null && !env.trim().isEmpty()) return env.trim();
        String prop = System.getProperty(key);
        if (prop != null && !prop.trim().isEmpty()) return prop.trim();
        return defaultValue;
    }
}
