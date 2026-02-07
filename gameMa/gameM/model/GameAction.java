package model;

public class GameAction {
    private final int type;  // 0: MOVE, 1: ATTACK, 2: DEFEND, 3: SPECIAL
    private final int target;

    public GameAction(int type, int target) {
        this.type = type;
        this.target = target;
    }

    public int getType() {
        return type;
    }

    public int getTarget() {
        return target;
    }

    @Override
    public String toString() {
        String typeStr;
        switch (type) {
            case 0: typeStr = "MOVE"; break;
            case 1: typeStr = "ATTACK"; break;
            case 2: typeStr = "DEFEND"; break;
            case 3: typeStr = "SPECIAL"; break;
            default: typeStr = "UNKNOWN";
        }
        return String.format("%s(%d)", typeStr, target);
    }
} 