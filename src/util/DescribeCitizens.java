package util;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DescribeCitizens {
    public static void main(String[] args) {
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SHOW COLUMNS FROM citizens")) {
            while (rs.next()) {
                String field = rs.getString("Field");
                String type = rs.getString("Type");
                String nullable = rs.getString("Null");
                String key = rs.getString("Key");
                String def = rs.getString("Default");
                String extra = rs.getString("Extra");
                System.out.println(field + " | " + type + " | null=" + nullable + " | key=" + key + " | default=" + def + " | extra=" + extra);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


