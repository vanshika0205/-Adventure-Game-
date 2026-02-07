package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class UserDAO {

    public boolean registerUser(String username, String password) {
        String checkSql = "SELECT username FROM users WHERE username = ?";
        String insertSql = "INSERT INTO users (username, password, score) VALUES (?, ?, 0)";
        try (Connection conn = Dbmanager.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                return false; // User already exists
            }

            insertStmt.setString(1, username);
            insertStmt.setString(2, password);
            insertStmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean authenticateUser(String username, String password) {
        String sql = "SELECT password FROM users WHERE username = ?";
        try (Connection conn = Dbmanager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String dbPassword = rs.getString("password");
                return dbPassword.equals(password);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void updateScore(String username, int score) {
        String sql = "UPDATE users SET score = ? WHERE username = ? AND score < ?";
        try (Connection conn = Dbmanager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, score);
            stmt.setString(2, username);
            stmt.setInt(3, score);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int getHighScore(String username) {
        String sql = "SELECT score FROM users WHERE username = ?";
        try (Connection conn = Dbmanager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("score");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void displayHighScores() {
        String sql = "SELECT username, score FROM users ORDER BY score DESC";
        try (Connection conn = Dbmanager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\nHigh Scores:");
            System.out.println("-------------------------");
            while (rs.next()) {
                System.out.printf("%s: %d\n", rs.getString("username"), rs.getInt("score"));
            }
            System.out.println("-------------------------");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
