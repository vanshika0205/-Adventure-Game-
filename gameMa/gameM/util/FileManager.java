package util;

import java.io.*;
import java.nio.file.*;

import model.GameController;
import model.Player;
import model.PrimitiveIntQueue;

public class FileManager {
    private static final String SAVES_DIR = "saves";
    private String gameStateFile;
    private String actionHistoryFile;
    private String username;

    public FileManager(String username) {
        this.username = username;
        this.gameStateFile = SAVES_DIR + "/" + username + "_game_state.txt";
        this.actionHistoryFile = SAVES_DIR + "/" + username + "_action_history.txt";
        createSavesDirectory();
    }

    private void createSavesDirectory() {
        try {
            Path path = Paths.get(SAVES_DIR);
            if (!Files.exists(path)) {
                Files.createDirectory(path);
            }
        } catch (IOException e) {
            System.err.println("Error creating saves directory: " + e.getMessage());
        }
    }

    public void saveGame(GameController game, Player player) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(gameStateFile))) {
            writer.println("=== Game State ===");
            writer.println("Username: " + username);
            writer.println("Player Health: " + game.getPlayerHealth());
            writer.println("Enemy Health: " + game.getEnemyHealth());
            writer.println("Player Position: " + game.getPlayerPosition());
            writer.println("Enemy Position: " + game.getEnemyPosition());
            writer.println("Game Over: " + game.isGameOver());
            writer.println("Enemy State: " + game.getEnemyState());
            writer.println("Enemy Type: " + game.getMonsterType());
            writer.println("Player Special Attacks Used: " + game.getSpecialAttackCount());
            writer.println("Enemy Special Attacks Used: " + game.getEnemySpecialAttackCount());
            writer.println("Monster Special Cooldown: " + game.getMonsterSpecialCooldown());
            writer.println("================");
        } catch (IOException e) {
            System.err.println("Error saving game state: " + e.getMessage());
        }
    }

    public void saveActionHistory(PrimitiveIntQueue actionQueue) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(actionHistoryFile))) {
            writer.println("=== Action History ===");
            writer.println("Username: " + username);
            writer.println("Total Actions: " + actionQueue.size());
            writer.println("\nAction Sequence:");
            int actionNumber = 1;
            while (!actionQueue.isEmpty()) {
                int action = actionQueue.dequeue();
                String actionName = getActionName(action);
                writer.printf("%d. %s\n", actionNumber++, actionName);
            }
            writer.println("====================");
        } catch (IOException e) {
            System.err.println("Error saving action history: " + e.getMessage());
        }
    }

    private String getActionName(int actionType) {
        switch (actionType) {
            case 0: return "MOVE";
            case 1: return "ATTACK";
            case 2: return "DEFEND";
            case 3: return "SPECIAL ATTACK";
            default: return "UNKNOWN ACTION";
        }
    }

    public GameController loadGame() {
        GameController game = new GameController();
        try (BufferedReader reader = new BufferedReader(new FileReader(gameStateFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Username: ")) {
                    String savedUsername = line.substring(10).trim();
                    if (!savedUsername.equals(username)) {
                        System.err.println("Error: This save file belongs to another user!");
                        return null;
                    }
                } else if (line.startsWith("Player Health: ")) {
                    game.setPlayerHealth(Integer.parseInt(line.substring(14).trim()));
                } else if (line.startsWith("Enemy Health: ")) {
                    game.setEnemyHealth(Integer.parseInt(line.substring(13).trim()));
                } else if (line.startsWith("Player Position: ")) {
                    game.setPlayerPosition(Integer.parseInt(line.substring(17).trim()));
                } else if (line.startsWith("Enemy Position: ")) {
                    game.setEnemyPosition(Integer.parseInt(line.substring(15).trim()));
                } else if (line.startsWith("Game Over: ")) {
                    game.setGameOver(Boolean.parseBoolean(line.substring(11).trim()));
                } else if (line.startsWith("Enemy State: ")) {
                    game.setEnemyState(Integer.parseInt(line.substring(13).trim()));
                } else if (line.startsWith("Enemy Type: ")) {
                    game.setMonsterType(Integer.parseInt(line.substring(12).trim()));
                } else if (line.startsWith("Player Special Attacks Used: ")) {
                    game.setSpecialAttackCount(Integer.parseInt(line.substring(28).trim()));
                } else if (line.startsWith("Enemy Special Attacks Used: ")) {
                    game.setEnemySpecialAttackCount(Integer.parseInt(line.substring(27).trim()));
                } else if (line.startsWith("Monster Special Cooldown: ")) {
                    game.setMonsterSpecialCooldown(Integer.parseInt(line.substring(25).trim()));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading game state: " + e.getMessage());
            return null;
        }
        return game;
    }

    public boolean hasSavedGame() {
        return Files.exists(Paths.get(gameStateFile));
    }

    public void displayActionHistory() {
        try (BufferedReader reader = new BufferedReader(new FileReader(actionHistoryFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading action history: " + e.getMessage());
        }
    }
} 