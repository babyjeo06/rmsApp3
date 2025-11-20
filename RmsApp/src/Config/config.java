package Config;

import java.sql.*;
import java.util.*;

public class config {

    public static Connection connectDB() {
        try {
            
            Class.forName("org.sqlite.JDBC");
            Connection con = DriverManager.getConnection("jdbc:sqlite:rms.db");
            System.out.println("Connection Successful");
            return con;
            
            
        } catch (ClassNotFoundException | SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
            return null;
        }
    }

    
    private void executeUpdate(String msg, String sql, Object... values) {
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setPreparedStatementValues(pstmt, values);
            pstmt.executeUpdate();
            System.out.println(msg);

        } catch (SQLException e) {
            System.out.println("Error executing update: " + e.getMessage());
        }
    }

    public void addRecord(String sql, Object... values) {
        executeUpdate("Record added successfully!", sql, values);
    }

    public void updateRecord(String sql, Object... values) {
        executeUpdate("Record updated successfully!", sql, values);
    }

    public void deleteRecord(String sql, Object... values) {
        executeUpdate("Record deleted successfully!", sql, values);
    }


    public List<Map<String, Object>> fetchRecords(String sql, Object... values) {
        List<Map<String, Object>> records = new ArrayList<>();

        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setPreparedStatementValues(pstmt, values);
            ResultSet rs = pstmt.executeQuery();
            ResultSetMetaData meta = rs.getMetaData();
            int colCount = meta.getColumnCount();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= colCount; i++) {
                    row.put(meta.getColumnName(i).toLowerCase(), rs.getObject(i));
                }
                records.add(row);
            }

        } catch (SQLException e) {
            System.out.println("Error fetching records: " + e.getMessage());
        }

        return records;
    }

   

    public void viewRecords(String sql, String[] headers, String[] cols, Object... params) {
        if (headers.length != cols.length) {
            System.out.println("Error: Mismatch between column headers and column names.");
            return;
        }

        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            setPreparedStatementValues(pstmt, params);

            try (ResultSet rs = pstmt.executeQuery()) {
                printTableHeader(headers);

                while (rs.next()) {
                    printTableRow(rs, cols);
                }

                printTableFooter();
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving records: " + e.getMessage());
        }
    }

   
    private void setPreparedStatementValues(PreparedStatement pstmt, Object... values) throws SQLException {
        for (int i = 0; i < values.length; i++) {
            Object val = values[i];

            if (val instanceof Integer) pstmt.setInt(i + 1, (Integer) val);
            else if (val instanceof Double) pstmt.setDouble(i + 1, (Double) val);
            else if (val instanceof Float) pstmt.setFloat(i + 1, (Float) val);
            else if (val instanceof Long) pstmt.setLong(i + 1, (Long) val);
            else if (val instanceof Boolean) pstmt.setBoolean(i + 1, (Boolean) val);
            else if (val instanceof java.sql.Date) pstmt.setDate(i + 1, (java.sql.Date) val);
            else if (val instanceof java.util.Date)
                pstmt.setDate(i + 1, new java.sql.Date(((java.util.Date) val).getTime()));
            else if (val instanceof java.sql.Timestamp) pstmt.setTimestamp(i + 1, (java.sql.Timestamp) val);
            else pstmt.setString(i + 1, String.valueOf(val));
        }
    }

    
    private void printTableHeader(String[] columnHeaders) {
        System.out.println("----------------------------------------------------");
        System.out.print("| ");
        for (String header : columnHeaders) {
            System.out.printf("%-20s | ", header);
        }
        System.out.println("\n----------------------------------------------------");
    }

    private void printTableRow(ResultSet rs, String[] columnNames) throws SQLException {
        System.out.print("| ");
        for (String colName : columnNames) {
            String value = rs.getString(colName);
            System.out.printf("%-20s | ", value != null ? value : "");
        }
        System.out.println();
    }

    private void printTableFooter() {
        System.out.println("----------------------------------------------------");
    }

    public String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();

            for (byte b : hashedBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }

            return hexString.toString();

        } catch (Exception e) {
            System.out.println("Error hashing password: " + e.getMessage());
            return null;
        }
    }

   
    public int getLastInsertId() {
        try (Connection conn = connectDB();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid() AS id")) {

            return rs.next() ? rs.getInt("id") : -1;

        } catch (SQLException e) {
            System.out.println("Error getting last insert ID: " + e.getMessage());
            return -1;
        }
    }
}
