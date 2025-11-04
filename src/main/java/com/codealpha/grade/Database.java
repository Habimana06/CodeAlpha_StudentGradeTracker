package com.codealpha.grade;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {
    private static final String PROPERTIES_PATH = "/db.properties";
    private static final Properties properties = new Properties();

    static {
        try (InputStream in = Database.class.getResourceAsStream(PROPERTIES_PATH)) {
            if (in == null) {
                throw new IllegalStateException("Missing db.properties on classpath");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database properties", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = properties.getProperty("url");
        String user = properties.getProperty("user");
        String password = properties.getProperty("password");
        return DriverManager.getConnection(url, user, password);
    }
}


