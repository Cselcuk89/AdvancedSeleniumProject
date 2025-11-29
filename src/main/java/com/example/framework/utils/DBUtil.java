package com.example.framework.utils;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Small JDBC helper for simple queries to validate persisted registration records.
 * Usage:
 *   Map<String,String> row = DBUtil.querySingleRow(dbUrl, dbUser, dbPassword, "select firstname,lastname,email from customers where email = ?", email);
 *
 * NOTE: Add JDBC driver dependency for your DB (mysql/postgres) to pom.xml.
 */
public final class DBUtil {
    private DBUtil() {}

    public static Map<String, String> querySingleRow(String dbUrl, String dbUser, String dbPassword, String sql, Object... params) throws SQLException {
        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                ResultSetMetaData md = rs.getMetaData();
                Map<String, String> map = new LinkedHashMap<>();
                for (int i = 1; i <= md.getColumnCount(); i++) {
                    String col = md.getColumnName(i);
                    map.put(col, rs.getString(i));
                }
                return map;
            }
        }
    }
}