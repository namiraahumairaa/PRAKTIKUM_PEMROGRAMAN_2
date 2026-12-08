package Modul_7.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DATABASE = "modul7";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    private static final String URL =
            String.format("jdbc:mariadb://%s:%s/%s", HOST, PORT, DATABASE);

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}