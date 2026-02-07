package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PlayerDAO {

    public void savePlayer(Player player) {
        String sql = """
        INSERT INTO players
          (username, high_score, games_played, wins, losses, health, position, score)
        VALUES (?,?,?,?,?,?,?,?)
        ON DUPLICATE KEY UPDATE
          high_score     = VALUES(high_score),
          games_played   = VALUES(games_played),
          wins           = VALUES(wins),
          losses         = VALUES(losses),
          health         = VALUES(health),
          position       = VALUES(position),
          score          = VALUES(score)
        """;

        try (Connection conn = Dbmanager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, player.getUsername());
            stmt.setInt(2, player.getHighScore());
            stmt.setInt(3, player.getGamesPlayed());
            stmt.setInt(4, player.getWins());
            stmt.setInt(5, player.getLosses());
            stmt.setInt(6, player.getHealth());
            stmt.setInt(7, player.getPosition());
            stmt.setInt(8, player.getScore());

            stmt.executeUpdate();
            System.out.println("Player saved/updated successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}
