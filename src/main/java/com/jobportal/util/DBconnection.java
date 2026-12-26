package com.jobportal.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBconnection {
    private static final String DEFAULT_URL =
        "jdbc:mysql://localhost:3306/job_portal_db";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private DBconnection() {}

    private static String config(String key, String fallback) {
        String prop = System.getProperty(key);
        if (prop != null && !prop.isBlank()) return prop.trim();
        String env = System.getenv(key);
        if (env != null && !env.isBlank()) return env.trim();
        return fallback;
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found.", e);
        }
        return DriverManager.getConnection(
            config("DB_URL", DEFAULT_URL),
            config("DB_USER", DEFAULT_USER),
            config("DB_PASSWORD", DEFAULT_PASSWORD)
        );
    }
}
