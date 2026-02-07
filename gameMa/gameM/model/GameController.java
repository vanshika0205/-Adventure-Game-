package model;
import model.PlayerDAO;

public class GameController {
    private Player player;
    private static final int MAX_HEALTH = 100;
    private static final int MAX_POSITION = 10;
    private static final int MIN_POSITION = 1;
    private static final int ATTACK_DAMAGE = 20;
    private static final int SPECIAL_DAMAGE = 35;
    private static final int ENEMY_DAMAGE = 12;
    private static final int DEFEND_HEAL = 15;
    private static final int POSITION_HEAL = 8;
    
    // Monster types and their characteristics
    private static final int MONSTER_DRAGON = 0;
    private static final int MONSTER_GOBLIN = 1;
    private static final int MONSTER_SKELETON = 2;
    
    private static final int MAX_SPECIAL_ATTACKS = 2; // Maximum number of special attacks allowed
    private int specialAttackCount = 0; // Counter for player's special attacks
    private int enemySpecialAttackCount = 0; // Counter for enemy's special attacks
    private boolean playerUsedSpecial = false;
    
    private int playerHealth;
    private int playerPosition;
    private int enemyHealth;
    private int enemyPosition;
    private PrimitiveIntQueue actionQueue;
    private PrimitiveIntStack moveHistory; // Stack to store move history
    private PrimitiveIntList validPositions; // List to store valid positions for special attacks
    private boolean gameOver;
    private int enemyState; // 0: Normal, 1: Aggressive, 2: Defensive
    private int monsterType;
    private String monsterName;
    private int monsterSpecialCooldown;
    private int playerDefenseBonus;
    private boolean hasSpecialAttack;
    public GameController(Player player) {
        this();
        this.player = player;
        this.actionQueue = new PrimitiveIntQueue();
        // existing setup...
    }

    public GameController() {
        playerHealth = MAX_HEALTH;
        playerPosition = MIN_POSITION;
        enemyHealth = MAX_HEALTH + 10; // Increased base health by 10
        enemyPosition = MAX_POSITION;
        actionQueue = new PrimitiveIntQueue();
        moveHistory = new PrimitiveIntStack();
        validPositions = new PrimitiveIntList();
        gameOver = false;
        enemyState = 0;
        playerDefenseBonus = 0;
        monsterSpecialCooldown = 0;
        hasSpecialAttack = false;
        
        // Initialize valid positions for special attacks (1-10)
        for (int i = MIN_POSITION; i <= MAX_POSITION; i++) {
            validPositions.add(i);
        }
        
        // Randomly select monster type
        monsterType = (int)(Math.random() * 3);
        switch (monsterType) {
            case MONSTER_DRAGON:
                monsterName = "Ancient Dragon";
                enemyHealth = 160; // Increased from 150
                break;
            case MONSTER_GOBLIN:
                monsterName = "Goblin Chief";
                enemyHealth = 90; // Increased from 80
                break;
            case MONSTER_SKELETON:
                monsterName = "Skeleton Lord";
                enemyHealth = 110; // Increased from 100
                break;
        }
    }

    public void processAction(GameAction action) {
        if (gameOver) return;

        // Add action to queue
        actionQueue.enqueue(action.getType());

        // Process player action
        switch (action.getType()) {
            case 0: // MOVE
                movePlayer(action.getTarget());
                playerUsedSpecial = false;
                hasSpecialAttack = false; // Reset special attack state after move
                return;
            case 1: // ATTACK
                if (!hasSpecialAttack && Math.abs(playerPosition - enemyPosition) <= 1) {
                    int damage = ATTACK_DAMAGE;
                    if (monsterType == MONSTER_SKELETON) {
                        damage = (int)(damage * 0.9);
                    }
                    enemyHealth = Math.max(0, enemyHealth - damage);
                    checkGameOver(); // Check game over after attack
                    if (gameOver) return;
                }
                playerUsedSpecial = false;
                hasSpecialAttack = false; // Reset special attack state after attack
                break;
            case 2: // DEFEND
                playerHealth = Math.min(playerHealth + DEFEND_HEAL, MAX_HEALTH);
                playerDefenseBonus = 2; // Defense bonus lasts for one turn
                playerUsedSpecial = false;
                hasSpecialAttack = false; // Reset special attack state after defend
                break;
            case 3: // SPECIAL
                if (specialAttackCount < MAX_SPECIAL_ATTACKS && Math.abs(playerPosition - enemyPosition) <= 2) {
                    int damage = SPECIAL_DAMAGE;
                    if (monsterType == MONSTER_DRAGON) {
                        damage = (int)(damage * 1.3);
                    }
                    enemyHealth = Math.max(0, enemyHealth - damage);
                    hasSpecialAttack = true;
                    specialAttackCount++;
                    playerUsedSpecial = true;
                    checkGameOver(); // Check game over after special attack
                    if (gameOver) return;
                }
                break;
        }

        // Only process enemy turn if game is not over after player's action and player didn't use special attack
        if (!gameOver && !playerUsedSpecial) {
            // Process enemy turn
            processEnemyTurn();

            // Reset defense bonus
            playerDefenseBonus = 0;

            // Decrease special cooldown
            if (monsterSpecialCooldown > 0) {
                monsterSpecialCooldown--;
            }

            checkGameOver();
        }
    }

    public PrimitiveIntQueue getActionQueue() {
        return actionQueue;
    }

    private void movePlayer(int targetPosition) {
        // Check if target position is within valid range
        if (targetPosition < MIN_POSITION || targetPosition > MAX_POSITION) {
            return;
        }

        // Check if trying to move through or beyond enemy
        if ((playerPosition < enemyPosition && targetPosition > enemyPosition) ||
            (playerPosition > enemyPosition && targetPosition < enemyPosition)) {
            System.out.println("Cannot move through the enemy!");
            return;
        }

        // Store current position in move history before moving
        moveHistory.push(playerPosition);
        playerPosition = targetPosition;
        
        // Heal player based on position parity
        if (playerPosition % 2 == 0) { // Even position
            playerHealth = Math.min(playerHealth + POSITION_HEAL, MAX_HEALTH);
        }
    }

    private void processEnemyTurn() {
        // Don't process enemy turn if game is over
        if (gameOver) return;

        // Update enemy state based on health and monster type
        if (enemyHealth < 20) {
            enemyState = 2; // Defensive
        } else if (enemyHealth < 60) {
            enemyState = 1; // Aggressive
        } else {
            enemyState = 0; // Normal
        }

        // Monster-specific behavior
        switch (monsterType) {
            case MONSTER_DRAGON:
                processDragonTurn();
                break;
            case MONSTER_GOBLIN:
                processGoblinTurn();
                break;
            case MONSTER_SKELETON:
                processSkeletonTurn();
                break;
        }

        // Check game over after enemy turn
        checkGameOver();
    }

    private void processDragonTurn() {
        int distance = Math.abs(playerPosition - enemyPosition);
        
        switch (enemyState) {
            case 0: // Normal
                if (distance <= 2) {
                    // Attack if in range
                    int damage = ENEMY_DAMAGE + 8;
                    if (playerDefenseBonus > 0) damage = (int)(damage * 0.7);
                    playerHealth = Math.max(0, playerHealth - damage);
                } else {
                    // Move towards player, prioritizing even positions
                    int nextPosition = enemyPosition + (playerPosition > enemyPosition ? 1 : -1);
                    if (nextPosition % 2 == 0 && Math.abs(nextPosition - playerPosition) <= 2) {
                        moveEnemy(nextPosition);
                    } else {
                        moveEnemy(Math.max(MIN_POSITION, Math.min(MAX_POSITION, enemyPosition + (playerPosition > enemyPosition ? 1 : -1))));
                    }
                }
                break;
                
            case 1: // Aggressive
                if (monsterSpecialCooldown == 0 && distance <= 2 && enemySpecialAttackCount < MAX_SPECIAL_ATTACKS) {
                    // Use special attack if in range, ready, and has uses remaining
                    System.out.println("\nWARNING: Dragon is using Fire Breath! You can only defend!");
                    playerHealth = Math.max(0, playerHealth - 40);
                    monsterSpecialCooldown = 2;
                    hasSpecialAttack = true;
                    enemySpecialAttackCount++;
                } else if (distance <= 2) {
                    // Strong attack if in range
                    playerHealth = Math.max(0, playerHealth - (ENEMY_DAMAGE + 12));
                } else {
                    // Move faster towards player, prioritizing even positions
                    int nextPosition = enemyPosition + (playerPosition > enemyPosition ? 2 : -2);
                    if (nextPosition % 2 == 0 && Math.abs(nextPosition - playerPosition) <= 2) {
                        moveEnemy(nextPosition);
                    } else {
                        moveEnemy(Math.max(MIN_POSITION, Math.min(MAX_POSITION, enemyPosition + (playerPosition > enemyPosition ? 2 : -2))));
                    }
                }
                break;
                
            case 2: // Defensive
                if (enemyHealth < 50 && enemyHealth > 20) {
                    // Heal if health is low but not too low
                    enemyHealth = Math.min(MAX_HEALTH, enemyHealth + 25);
                } else if (distance <= 2) {
                    // Attack if in range
                    playerHealth = Math.max(0, playerHealth - (ENEMY_DAMAGE + 5));
                } else {
                    // Move cautiously, but still try to block healing
                    int nextPosition = enemyPosition + (playerPosition > enemyPosition ? 1 : -1);
                    if (nextPosition % 2 == 0 && Math.abs(nextPosition - playerPosition) <= 2) {
                        moveEnemy(nextPosition);
                    } else {
                        moveEnemy(Math.max(MIN_POSITION, Math.min(MAX_POSITION, enemyPosition + (playerPosition > enemyPosition ? 1 : -1))));
                    }
                }
                break;
        }
    }

    private void processGoblinTurn() {
        int distance = Math.abs(playerPosition - enemyPosition);
        
        switch (enemyState) {
            case 0: // Normal
                if (distance <= 1) {
                    // Attack if in range
                    int damage = ENEMY_DAMAGE;
                    if (playerDefenseBonus > 0) damage = (int)(damage * 0.5);
                    playerHealth = Math.max(0, playerHealth - damage);
                } else {
                    // Move faster than normal, prioritizing even positions
                    int nextPosition = enemyPosition + (playerPosition > enemyPosition ? 2 : -2);
                    if (nextPosition % 2 == 0 && Math.abs(nextPosition - playerPosition) <= 2) {
                        moveEnemy(nextPosition);
                    } else {
                        moveEnemy(Math.max(MIN_POSITION, Math.min(MAX_POSITION, enemyPosition + (playerPosition > enemyPosition ? 2 : -2))));
                    }
                }
                break;
                
            case 1: // Aggressive
                if (monsterSpecialCooldown == 0 && distance <= 1 && enemySpecialAttackCount < MAX_SPECIAL_ATTACKS) {
                    // Use special attack if in range, ready, and has uses remaining
                    System.out.println("\nWARNING: Goblin is using Quick Strike! You can only defend!");
                    playerHealth = Math.max(0, playerHealth - 30);
                    monsterSpecialCooldown = 2;
                    hasSpecialAttack = true;
                    enemySpecialAttackCount++;
                } else if (distance <= 1) {
                    // Strong attack if in range
                    playerHealth = Math.max(0, playerHealth - (ENEMY_DAMAGE + 8));
                } else {
                    // Move very fast towards player, prioritizing even positions
                    int nextPosition = enemyPosition + (playerPosition > enemyPosition ? 2 : -2);
                    if (nextPosition % 2 == 0 && Math.abs(nextPosition - playerPosition) <= 2) {
                        moveEnemy(nextPosition);
                    } else {
                        moveEnemy(Math.max(MIN_POSITION, Math.min(MAX_POSITION, enemyPosition + (playerPosition > enemyPosition ? 2 : -2))));
                    }
                }
                break;
                
            case 2: // Defensive
                if (enemyHealth < 40 && enemyHealth > 15) {
                    // Heal if health is low but not too low
                    enemyHealth = Math.min(MAX_HEALTH, enemyHealth + 20);
                } else if (distance <= 1) {
                    // Attack if in range
                    playerHealth = Math.max(0, playerHealth - ENEMY_DAMAGE);
                } else {
                    // Move faster than normal, prioritizing even positions
                    int nextPosition = enemyPosition + (playerPosition > enemyPosition ? 2 : -2);
                    if (nextPosition % 2 == 0 && Math.abs(nextPosition - playerPosition) <= 2) {
                        moveEnemy(nextPosition);
                    } else {
                        moveEnemy(Math.max(MIN_POSITION, Math.min(MAX_POSITION, enemyPosition + (playerPosition > enemyPosition ? 2 : -2))));
                    }
                }
                break;
        }
    }

    private void processSkeletonTurn() {
        int distance = Math.abs(playerPosition - enemyPosition);
        
        switch (enemyState) {
            case 0: // Normal
                if (distance <= 1) {
                    // Attack if in range
                    int damage = ENEMY_DAMAGE + 4;
                    if (playerDefenseBonus > 0) damage = (int)(damage * 0.8);
                    playerHealth = Math.max(0, playerHealth - damage);
                } else {
                    // Move towards player, prioritizing even positions
                    int nextPosition = enemyPosition + (playerPosition > enemyPosition ? 1 : -1);
                    if (nextPosition % 2 == 0 && Math.abs(nextPosition - playerPosition) <= 2) {
                        moveEnemy(nextPosition);
                    } else {
                        moveEnemy(Math.max(MIN_POSITION, Math.min(MAX_POSITION, enemyPosition + (playerPosition > enemyPosition ? 1 : -1))));
                    }
                }
                break;
                
            case 1: // Aggressive
                if (monsterSpecialCooldown == 0 && distance <= 1 && enemySpecialAttackCount < MAX_SPECIAL_ATTACKS) {
                    // Use special attack if in range, ready, and has uses remaining
                    System.out.println("\nWARNING: Skeleton is using Life Drain! You can only defend!");
                    playerHealth = Math.max(0, playerHealth - 35);
                    enemyHealth = Math.min(MAX_HEALTH, enemyHealth + 15);
                    monsterSpecialCooldown = 2;
                    hasSpecialAttack = true;
                    enemySpecialAttackCount++;
                } else if (distance <= 1) {
                    // Strong attack if in range
                    playerHealth = Math.max(0, playerHealth - (ENEMY_DAMAGE + 4));
                } else {
                    // Move towards player, prioritizing even positions
                    int nextPosition = enemyPosition + (playerPosition > enemyPosition ? 1 : -1);
                    if (nextPosition % 2 == 0 && Math.abs(nextPosition - playerPosition) <= 2) {
                        moveEnemy(nextPosition);
                    } else {
                        moveEnemy(Math.max(MIN_POSITION, Math.min(MAX_POSITION, enemyPosition + (playerPosition > enemyPosition ? 1 : -1))));
                    }
                }
                break;
                
            case 2: // Defensive
                if (enemyHealth < 50 && enemyHealth > 20) {
                    // Heal if health is low but not too low
                    enemyHealth = Math.min(MAX_HEALTH, enemyHealth + 15);
                } else if (distance <= 1) {
                    // Attack if in range
                    playerHealth = Math.max(0, playerHealth - ENEMY_DAMAGE);
                } else {
                    // Move towards player, prioritizing even positions
                    int nextPosition = enemyPosition + (playerPosition > enemyPosition ? 1 : -1);
                    if (nextPosition % 2 == 0 && Math.abs(nextPosition - playerPosition) <= 2) {
                        moveEnemy(nextPosition);
                    } else {
                        moveEnemy(Math.max(MIN_POSITION, Math.min(MAX_POSITION, enemyPosition + (playerPosition > enemyPosition ? 1 : -1))));
                    }
                }
                break;
        }
    }

    private void checkGameOver() {
        if (playerHealth <= 0 || enemyHealth <= 0) {
            gameOver = true;
            player.setHealth(playerHealth);
            player.setPosition(playerPosition);
            player.addScore(player.getScore()); // optional, if not tracked elsewhere
            savePlayerData(player);  // <-- Save to MySQL here
        }
    }


    public boolean isGameOver() {
        return gameOver;
    }

    public String getGameState() {
        StringBuilder sb = new StringBuilder();
        sb.append("Fighting: ").append(monsterName).append("\n");
        sb.append("Player Health: ").append(playerHealth)
          .append(", Position: ").append(playerPosition)
          .append(" (").append(playerPosition % 2 == 0 ? "Even" : "Odd").append(")")
          .append("\nEnemy Health: ").append(enemyHealth)
          .append(", Position: ").append(enemyPosition)
          .append("\nGame Over: ").append(gameOver)
          .append("\nDistance to enemy: ").append(Math.abs(playerPosition - enemyPosition))
          .append("\nEnemy State: ").append(getEnemyStateName())
          .append("\nSpecial Attacks Remaining: ").append(MAX_SPECIAL_ATTACKS - specialAttackCount)
          .append("\nEnemy Special Attacks Remaining: ").append(MAX_SPECIAL_ATTACKS - enemySpecialAttackCount);
        
        if (hasSpecialAttack) {
            sb.append("\nWARNING: Special Attack Active - You can only defend!");
        }
        
        // Add monster-specific information
        switch (monsterType) {
            case MONSTER_DRAGON:
                sb.append("\nDragon's Fire Breath: ").append(monsterSpecialCooldown == 0 ? "Ready" : "Cooldown: " + monsterSpecialCooldown);
                break;
            case MONSTER_GOBLIN:
                sb.append("\nGoblin's Quick Strike: ").append(monsterSpecialCooldown == 0 ? "Ready" : "Cooldown: " + monsterSpecialCooldown);
                break;
            case MONSTER_SKELETON:
                sb.append("\nSkeleton's Life Drain: ").append(monsterSpecialCooldown == 0 ? "Ready" : "Cooldown: " + monsterSpecialCooldown);
                break;
        }
        
        // Add attack range information
        if (!hasSpecialAttack && Math.abs(playerPosition - enemyPosition) <= 1) {
            sb.append(" (Can attack)");
        } else if (Math.abs(playerPosition - enemyPosition) <= 2) {
            sb.append(" (Can use special attack)");
        }
        
        return sb.toString();
    }

    // Game state getters and setters
    public int getPlayerHealth() {
        return playerHealth;
    }

    public void setPlayerHealth(int health) {
        this.playerHealth = health;
    }

    public int getPlayerPosition() {
        return playerPosition;
    }

    public void setPlayerPosition(int position) {
        this.playerPosition = position;
    }

    public int getEnemyHealth() {
        return enemyHealth;
    }

    public void setEnemyHealth(int health) {
        this.enemyHealth = health;
    }

    public int getEnemyPosition() {
        return enemyPosition;
    }

    public void setEnemyPosition(int position) {
        this.enemyPosition = position;
    }

    public void setGameOver(boolean gameOver) {
        this.gameOver = gameOver;
    }

    public int getEnemyState() {
        return enemyState;
    }

    public void setEnemyState(int state) {
        this.enemyState = state;
    }

    private String getEnemyStateName() {
        switch (enemyState) {
            case 0: return "Normal";
            case 1: return "Aggressive";
            case 2: return "Defensive";
            default: return "Unknown";
        }
    }

    public void setMonsterType(int type) {
        this.monsterType = type;
        switch (monsterType) {
            case MONSTER_DRAGON:
                monsterName = "Ancient Dragon";
                enemyHealth = 160; // Increased from 150
                break;
            case MONSTER_GOBLIN:
                monsterName = "Goblin Chief";
                enemyHealth = 90; // Increased from 80
                break;
            case MONSTER_SKELETON:
                monsterName = "Skeleton Lord";
                enemyHealth = 110; // Increased from 100
                break;
        }
    }

    // Add getters for the new data structures
    public PrimitiveIntStack getMoveHistory() {
        return moveHistory;
    }

    public PrimitiveIntList getValidPositions() {
        return validPositions;
    }

    public int getSpecialAttackCount() {
        return specialAttackCount;
    }

    public int getEnemySpecialAttackCount() {
        return enemySpecialAttackCount;
    }

    public int getMonsterSpecialCooldown() {
        return monsterSpecialCooldown;
    }

    public int getMonsterType() {
        return monsterType;
    }

    public String getMonsterName() {
        switch (monsterType) {
            case MONSTER_DRAGON:
                return "Ancient Dragon";
            case MONSTER_GOBLIN:
                return "Goblin Chief";
            case MONSTER_SKELETON:
                return "Skeleton Lord";
            default:
                return "Unknown Monster";
        }
    }

    public void setSpecialAttackCount(int count) {
        this.specialAttackCount = count;
    }

    public void setEnemySpecialAttackCount(int count) {
        this.enemySpecialAttackCount = count;
    }

    public void setMonsterSpecialCooldown(int cooldown) {
        this.monsterSpecialCooldown = cooldown;
    }

    private void moveEnemy(int targetPosition) {
        // Check if target position is within valid range
        if (targetPosition < MIN_POSITION || targetPosition > MAX_POSITION) {
            return;
        }

        // Check if trying to move through or beyond player
        if ((enemyPosition < playerPosition && targetPosition > playerPosition) ||
            (enemyPosition > playerPosition && targetPosition < playerPosition)) {
            return;
        }

        enemyPosition = targetPosition;
    }
    private void savePlayerData(Player player) {
        PlayerDAO dao = new PlayerDAO();
        dao.savePlayer(player);
    }
}
