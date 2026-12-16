package com.library.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * PostgreSQL JDBC connection manager.
 * Reads database connection properties from 'config.properties' in the project root.
 */
public final class DatabaseConnection {

    private static final String CONFIG_FILE = "config.properties";
    private static String url;
    private static String username;
    private static String password;
    private static boolean loaded = false;

    private DatabaseConnection() {
    }

    public static synchronized void loadConfig() {
        if (loaded) {
            return;
        }
        Properties props = new Properties();
        Path localConfig = Path.of(CONFIG_FILE);

        if (Files.exists(localConfig)) {
            try (InputStream in = new FileInputStream(localConfig.toFile())) {
                props.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("config.properties okunamadi: " + e.getMessage(), e);
            }
        } else {
            throw new IllegalStateException(
                    "Proje kokunde 'config.properties' dosyasi bulunamadi. "
                            + "Lutfen 'config.properties.example' dosyasini 'config.properties' olarak kopyalayip "
                            + "PostgreSQL bilgilerinizi girin.");
        }

        url = props.getProperty("db.url");
        username = props.getProperty("db.username");
        password = props.getProperty("db.password");

        if (url == null || url.isBlank() || username == null || username.isBlank()) {
            throw new IllegalStateException("config.properties icinde db.url ve db.username tanimli olmalidir.");
        }
        loaded = true;
    }

    public static void configureForTest(String testUrl, String testUser, String testPass) {
        url = testUrl;
        username = testUser;
        password = testPass;
        loaded = true;
    }

    public static Connection getConnection() throws SQLException {
        if (!loaded) {
            loadConfig();
        }
        return DriverManager.getConnection(url, username, password);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && conn.isValid(3);
        } catch (Exception e) {
            return false;
        }
    }
}
