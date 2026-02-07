package util;

import java.io.*;
import java.nio.file.*;

public class UserManager {
    private static final String USERS_FILE = "data/users.txt";
    private static final String SCORES_FILE = "data/scores.txt";
    private static final String DATA_DIR = "data";
    private static final int MAX_USERS = 100;
    
    private String[] usernames;
    private String[] passwords;
    private int[] scores;
    private int userCount;

    public UserManager() {
        usernames = new String[MAX_USERS];
        passwords = new String[MAX_USERS];
        scores = new int[MAX_USERS];
        userCount = 0;
        createDataDirectory();
        loadUsers();
        loadScores();
    }

    private void createDataDirectory() {
        try {
            Path path = Paths.get(DATA_DIR);
            if (!Files.exists(path)) {
                Files.createDirectory(path);
            }
        } catch (IOException e) {
            System.err.println("Error creating data directory: " + e.getMessage());
        }
    }

    private void loadUsers() {
        try {
            if (Files.exists(Paths.get(USERS_FILE))) {
                try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
                    String line;
                    while ((line = reader.readLine()) != null && userCount < MAX_USERS) {
                        String[] parts = line.split(",");
                        if (parts.length == 2) {
                            usernames[userCount] = parts[0];
                            passwords[userCount] = parts[1];
                            userCount++;
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }

    private void loadScores() {
        try {
            if (Files.exists(Paths.get(SCORES_FILE))) {
                try (BufferedReader reader = new BufferedReader(new FileReader(SCORES_FILE))) {
                    String line;
                    int i = 0;
                    while ((line = reader.readLine()) != null && i < userCount) {
                        String[] parts = line.split(",");
                        if (parts.length == 2) {
                            scores[i] = Integer.parseInt(parts[1]);
                            i++;
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading scores: " + e.getMessage());
        }
    }

    private void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (int i = 0; i < userCount; i++) {
                writer.println(usernames[i] + "," + passwords[i]);
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    private void saveScores() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SCORES_FILE))) {
            for (int i = 0; i < userCount; i++) {
                writer.println(usernames[i] + "," + scores[i]);
            }
        } catch (IOException e) {
            System.err.println("Error saving scores: " + e.getMessage());
        }
    }

    private int findUserIndex(String username) {
        for (int i = 0; i < userCount; i++) {
            if (usernames[i].equals(username)) {
                return i;
            }
        }
        return -1;
    }

    public boolean registerUser(String username, String password) {
        if (userCount >= MAX_USERS) {
            System.err.println("Maximum number of users reached!");
            return false;
        }

        if (findUserIndex(username) != -1) {
            return false; // Username already exists
        }

        usernames[userCount] = username;
        passwords[userCount] = password; // Store password as is
        scores[userCount] = 0;
        userCount++;
        saveUsers();
        saveScores();
        return true;
    }

    public boolean authenticateUser(String username, String password) {
        int index = findUserIndex(username);
        if (index == -1) {
            return false; // User doesn't exist
        }
        return passwords[index].equals(password);
    }

    public void updateScore(String username, int score) {
        int index = findUserIndex(username);
        if (index != -1 && score > scores[index]) {
            scores[index] = score;
            saveScores();
        }
    }

    public int getHighScore(String username) {
        int index = findUserIndex(username);
        return index != -1 ? scores[index] : 0;
    }

    public void displayHighScores() {
        // Create arrays for sorting
        String[] sortedUsernames = new String[userCount];
        int[] sortedScores = new int[userCount];
        System.arraycopy(usernames, 0, sortedUsernames, 0, userCount);
        System.arraycopy(scores, 0, sortedScores, 0, userCount);

        // Sort scores in descending order using bubble sort
        for (int i = 0; i < userCount - 1; i++) {
            for (int j = 0; j < userCount - i - 1; j++) {
                if (sortedScores[j] < sortedScores[j + 1]) {
                    // Swap scores
                    int tempScore = sortedScores[j];
                    sortedScores[j] = sortedScores[j + 1];
                    sortedScores[j + 1] = tempScore;
                    // Swap usernames
                    String tempUser = sortedUsernames[j];
                    sortedUsernames[j] = sortedUsernames[j + 1];
                    sortedUsernames[j + 1] = tempUser;
                }
            }
        }

        // Display sorted scores
        System.out.println("\nHigh Scores:");
        System.out.println("----------------");
        for (int i = 0; i < userCount; i++) {
            System.out.printf("%s: %d\n", sortedUsernames[i], sortedScores[i]);
        }
        System.out.println("----------------");
    }
} 