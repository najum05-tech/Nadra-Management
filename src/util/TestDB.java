package util;

import java.sql.Connection;

public class TestDB {
    public static void main(String[] args) {
        try (Connection con = DBUtil.getConnection()) {
            System.out.println("✅ Connected to MySQL successfully");
        } catch (Exception e) {
            System.out.println("❌ DB Connection failed");
            e.printStackTrace();
        }
    }
}
