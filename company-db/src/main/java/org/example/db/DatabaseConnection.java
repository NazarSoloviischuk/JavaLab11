package org.example.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Створює з'єднання з базою даних.
 * Параметри з'єднання (url, користувач, пароль) беруться з файлу db.properties у ресурсах.
 */
public class DatabaseConnection {

    private static final String PROPERTIES_FILE = "/db.properties";

    private final String url;
    private final String user;
    private final String password;

    public DatabaseConnection() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (input == null) {
                throw new IllegalStateException("Не знайдено файл " + PROPERTIES_FILE);
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Не вдалося прочитати файл " + PROPERTIES_FILE, e);
        }

        this.url = require(properties, "db.url");
        this.user = require(properties, "db.user");
        this.password = properties.getProperty("db.password", "");
    }

    private static String require(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("У файлі " + PROPERTIES_FILE + " не задано параметр " + key);
        }
        return value.trim();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getUrl() {
        return url;
    }
}
