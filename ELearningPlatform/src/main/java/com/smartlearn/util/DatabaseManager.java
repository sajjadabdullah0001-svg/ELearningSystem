package com.smartlearn.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseManager {
    private static final Path APP_DIR = Paths.get(System.getProperty("user.home"), ".smartlearn");
    private static final Path DB_PATH = APP_DIR.resolve("smartlearn.db");
    private static final String JDBC_URL = "jdbc:sqlite:" + DB_PATH;

    private DatabaseManager() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Files.createDirectories(APP_DIR);
        } catch (Exception ex) {
            throw new SQLException("Cannot create app directory", ex);
        }
        return DriverManager.getConnection(JDBC_URL);
    }
}
