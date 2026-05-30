package com.student.management;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection connect() {
        try {
            Dotenv dotenv = Dotenv.configure()
                    .filename(".env")
                    .ignoreIfMalformed()
                    .load();

            String url = dotenv.get("DB_URL").trim();
            String user = dotenv.get("DB_USER").trim();
            String password = dotenv.get("DB_PASSWORD").trim();

            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            System.err.println("Database Connection Failed! Check driver registration or password.");
            e.printStackTrace();
            return null;
        }
    }
}