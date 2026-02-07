import java.util.Scanner;
import model.PlayerDAO;
import model.GameAction;
import model.GameController;
import model.Player;
import model.GameDataDAO;
import model.UserDAO;


public class GameMain {
    private static UserDAO userDAO;
    private static String currentUser;

    public static void main(String[] args) {
        userDAO = new UserDAO();

        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to the Primitive Game!");

        // Login or Register
        while (true) {
            System.out.println("\n1. Login");
            System.out.println("2. Register");
            System.out.println("3. View High Scores");
            System.out.println("4. Exit");
            System.out.print("Choose an option (1-4): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    if (login(scanner)) {
                        startGame(scanner);
                    }
                    break;
                case "2":
                    if (register(scanner)) {
                        startGame(scanner);
                    }
                    break;
                case "3":
                    displayHighScores();
                    break;
                case "4":
                    System.out.println("Thanks for playing!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid option! Please try again.");
            }
        }
    }

    private static boolean login(Scanner scanner) {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        if (userDAO.authenticateUser(username, password)) {
            currentUser = username;
            System.out.println("Login successful!");
            return true;
        } else {
            System.out.println("Invalid username or password!");
            return false;
        }
    }

    private static boolean register(Scanner scanner) {
        System.out.print("Enter new username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter new password: ");
        String password = scanner.nextLine().trim();

        if (userDAO.registerUser(username, password)) {
            currentUser = username;
            System.out.println("Registration successful!");

            // Create a new player in the database
            Player newPlayer = new Player(username);
            PlayerDAO playerDAO = new PlayerDAO();
            playerDAO.savePlayer(newPlayer);

            return true;
        } else {
            System.out.println("Username already exists!");
            return false;
        }
    }

    private static void displayHighScores() {
        userDAO.displayHighScores();
    }

    private static void startGame(Scanner scanner) {
        GameController game = null;
        GameDataDAO gameDataDAO = new GameDataDAO();
        PlayerDAO playerDAO = new PlayerDAO();

        // Try loading saved game
        GameController loadedGame = gameDataDAO.loadGameState(currentUser);
        if (loadedGame != null && !loadedGame.isGameOver()) {
            System.out.println("\nA saved game was found!");
            System.out.print("Would you like to load it? (y/n): ");
            String choice = scanner.nextLine().trim().toLowerCase();
            if (choice.equals("y")) {
                game = loadedGame;
                System.out.println("Game loaded successfully!");
            }
        }

        if (game == null) {
            game = selectMonster(scanner);
        }

        displayHelp();

        while (!game.isGameOver()) {
            System.out.println("\n" + game.getGameState());
            System.out.print("\nEnter command: ");

            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("q")) {
                // Ask if player wants to save before quitting
                System.out.print("Would you like to save the game before quitting? (y/n): ");
                String saveChoice = scanner.nextLine().trim().toLowerCase();
                if (saveChoice.equals("y")) {
                    gameDataDAO.saveGameState(currentUser, game);
                    gameDataDAO.saveActionHistory(currentUser, game.getActionQueue());

                    Player player = new Player(currentUser);
                    player.setHealth(game.getPlayerHealth());
                    player.setPosition(game.getPlayerPosition());
                    player.setHighScore(userDAO.getHighScore(currentUser));
                    playerDAO.savePlayer(player);

                    System.out.println("Game saved successfully!");
                }
                return;
            }

            if (input.equals("help")) {
                displayHelp();
                continue;
            }

            if (input.equals("save")) {
                gameDataDAO.saveGameState(currentUser, game);
                gameDataDAO.saveActionHistory(currentUser, game.getActionQueue());

                Player player = new Player(currentUser);
                player.setHealth(game.getPlayerHealth());
                player.setPosition(game.getPlayerPosition());
                player.setHighScore(userDAO.getHighScore(currentUser));
                playerDAO.savePlayer(player);

                System.out.println("Game saved successfully!");
                continue;
            }

            String[] parts = input.split(" ");
            if (parts.length == 0) continue;

            GameAction action = null;
            switch (parts[0]) {
                case "m":
                    if (parts.length == 2) {
                        try {
                            int position = Integer.parseInt(parts[1]);
                            if (position >= 1 && position <= 10) {
                                action = new GameAction(0, position); // MOVE
                            } else {
                                System.out.println("Position must be between 1 and 10!");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid position! Please enter a number between 1 and 10.");
                        }
                    } else {
                        System.out.println("Invalid move command! Use: m <position>");
                    }
                    break;
                case "a":
                    action = new GameAction(1, 0); // ATTACK
                    break;
                case "d":
                    action = new GameAction(2, 0); // DEFEND
                    break;
                case "s":
                    action = new GameAction(3, 0); // SPECIAL
                    break;
                default:
                    System.out.println("Invalid command! Type 'help' for available commands.");
                    continue;
            }

            if (action != null) {
                game.processAction(action);
            }
        }

        if (game.isGameOver()) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("                    GAME OVER!");
            System.out.println("=".repeat(50));

            if (game.getPlayerHealth() <= 0) {
                System.out.println("\n╔══════════════════════════════════════════════════════════╗");
                System.out.println("║                     YOU WERE DEFEATED!                    ║");
                System.out.println("╚══════════════════════════════════════════════════════════╝");
                System.out.println("\nThe " + game.getMonsterName() + " has emerged victorious!");

                Player player = new Player(currentUser);
                player.incrementLosses();
                player.incrementGamesPlayed();
                playerDAO.savePlayer(player);
            } else {
                System.out.println("\n╔══════════════════════════════════════════════════════════╗");
                System.out.println("║                        VICTORY!                           ║");
                System.out.println("╚══════════════════════════════════════════════════════════╝");
                System.out.println("\nYou have defeated the " + game.getMonsterName() + "!");

                int score = game.getPlayerHealth() * 10;
                userDAO.updateScore(currentUser, score);
                System.out.println("\nFinal Score: " + score);
                System.out.println("New High Score: " + userDAO.getHighScore(currentUser));

                Player player = new Player(currentUser);
                player.setHighScore(score);
                player.incrementWins();
                player.incrementGamesPlayed();
                playerDAO.savePlayer(player);
            }

            System.out.println("\nFinal Battle Statistics:");
            System.out.println("-".repeat(50));
            System.out.println(game.getGameState());
            System.out.println("-".repeat(50));

            System.out.print("\nWould you like to save the final game state? (y/n): ");
            String saveChoice = scanner.nextLine().trim().toLowerCase();
            if (saveChoice.equals("y")) {
                gameDataDAO.saveGameState(currentUser, game);
                gameDataDAO.saveActionHistory(currentUser, game.getActionQueue());

                Player player = new Player(currentUser);
                player.setHealth(game.getPlayerHealth());
                player.setPosition(game.getPlayerPosition());
                player.setHighScore(userDAO.getHighScore(currentUser));
                playerDAO.savePlayer(player);

                System.out.println("Game saved successfully!");
            }

            System.out.println("\nWhat would you like to do?");
            System.out.println("1. Play Again");
            System.out.println("2. Exit to Login");
            System.out.print("Enter your choice (1-2): ");

            String choice = scanner.nextLine().trim();
            if (choice.equals("1")) {
                startGame(scanner);
            } else {
                return;
            }
        }
    }

    private static GameController selectMonster(Scanner scanner) {
        System.out.println("\nChoose your opponent:");
        System.out.println("1. Ancient Dragon");
        System.out.println("2. Goblin Chief");
        System.out.println("3. Skeleton Lord");
        System.out.print("\nEnter your choice (1-3): ");
        String choice = scanner.nextLine().trim();

        GameController game = new GameController(new Player(currentUser));

        switch (choice) {
            case "1": game.setMonsterType(0); break;
            case "2": game.setMonsterType(1); break;
            case "3": game.setMonsterType(2); break;
            default:
                System.out.println("Invalid choice! Random monster selected.");
                game.setMonsterType((int) (Math.random() * 3));
                break;
        }
        return game;
    }

    private static void displayHelp() {
        System.out.println("\nGame Rules:");
        System.out.println("- You start with 100 health, enemies start with 110–160 health");
        System.out.println("- Commands:");
        System.out.println("  m <pos> - Move to position 1–10");
        System.out.println("  a       - Attack (within 1 unit range)");
        System.out.println("  d       - Defend (heals 15 HP)");
        System.out.println("  s       - Special attack (within 2 units)");
        System.out.println("  save    - Save game to MySQL");
        System.out.println("  q       - Quit game");
    }
}
