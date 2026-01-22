package org.example;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DBConnection {
    public static Connection getConnection() throws Exception {
        Properties cfg = new Properties();
        InputStream stream = DBConnection.class.getClassLoader().getResourceAsStream("db.properties");
        if (stream == null) {
            throw new RuntimeException("Файл db.properties не знайдено");
        }
        cfg.load(stream);

        String url = cfg.getProperty("db.url");
        String user = cfg.getProperty("db.user");
        String pass = cfg.getProperty("db.password");

        return DriverManager.getConnection(url, user, pass);
    }
}
