package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Dbmanager {
    // MySQL database URL, username, and password
    private static final String URL = "jdbc:mysql://localhost:3306/game_db";
    private static final String USER = "root";                // Replace with your MySQL username
    private static final String PASSWORD = "newpassword";     // Replace with your MySQL password

    // Method to get a database connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
