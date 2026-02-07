package model;

import java.sql.*;

public class GameDataDAO {

    public void saveGameState(String username, GameController game) {
        String sql = "REPLACE INTO game_state VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Dbmanager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setInt(2, game.getPlayerHealth());
            stmt.setInt(3, game.getEnemyHealth());
            stmt.setInt(4, game.getPlayerPosition());
            stmt.setInt(5, game.getEnemyPosition());
            stmt.setBoolean(6, game.isGameOver());
            stmt.setInt(7, game.getEnemyState());
            stmt.setInt(8, game.getMonsterType());
            stmt.setInt(9, game.getSpecialAttackCount());
            stmt.setInt(10, game.getEnemySpecialAttackCount());
            stmt.setInt(11, game.getMonsterSpecialCooldown());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public GameController loadGameState(String username) {
        String sql = "SELECT * FROM game_state WHERE username = ?";
        try (Connection conn = Dbmanager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // ✅ Create Player and pass to GameController
                Player player = new Player(username);
                GameController game = new GameController(player); // use proper constructor

                game.setPlayerHealth(rs.getInt("player_health"));
                game.setEnemyHealth(rs.getInt("enemy_health"));
                game.setPlayerPosition(rs.getInt("player_position"));
                game.setEnemyPosition(rs.getInt("enemy_position"));
                game.setGameOver(rs.getBoolean("game_over"));
                game.setEnemyState(rs.getInt("enemy_state"));
                game.setMonsterType(rs.getInt("enemy_type"));
                game.setSpecialAttackCount(rs.getInt("player_special_used"));
                game.setEnemySpecialAttackCount(rs.getInt("enemy_special_used"));
                game.setMonsterSpecialCooldown(rs.getInt("monster_special_cooldown"));

                return game;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


    public void saveActionHistory(String username, PrimitiveIntQueue actionQueue) {
        String deleteSql = "DELETE FROM action_history WHERE username = ?";
        String insertSql = "INSERT INTO action_history (username, action_number, action_type) VALUES (?, ?, ?)";

        try (Connection conn = Dbmanager.getConnection();
             PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
             PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            deleteStmt.setString(1, username);
            deleteStmt.executeUpdate();

            int actionNumber = 1;
            while (!actionQueue.isEmpty()) {
                int actionType = actionQueue.dequeue();

                insertStmt.setString(1, username);
                insertStmt.setInt(2, actionNumber++);
                insertStmt.setInt(3, actionType);
                insertStmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void displayActionHistory(String username) {
        String sql = "SELECT action_number, action_type FROM action_history WHERE username = ? ORDER BY action_number";

        try (Connection conn = Dbmanager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            System.out.println("=== Action History ===");
            while (rs.next()) {
                int num = rs.getInt("action_number");
                int type = rs.getInt("action_type");
                System.out.printf("%d. %s%n", num, getActionName(type));
            }
            System.out.println("======================");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String getActionName(int actionType) {
        return switch (actionType) {
            case 0 -> "MOVE";
            case 1 -> "ATTACK";
            case 2 -> "DEFEND";
            case 3 -> "SPECIAL ATTACK";
            default -> "UNKNOWN";
        };
    }
}
