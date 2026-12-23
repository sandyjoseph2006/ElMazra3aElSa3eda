package farm.world;

/** The kinds of debris that cover the farm. */
public enum ObstacleType {
    WEED("Weed", 1, false), LOG("Log", 2, true), STONE("Stone", 2, true), HARDWOOD_STUMP("Hardwood Stump", 3, true);

    private final String displayName;
    private final int health;
    private final boolean blocksWalking;

    ObstacleType(String displayName, int health, boolean blocksWalking) {
        this.displayName = displayName;
        this.health = health;
        this.blocksWalking = blocksWalking;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getHealth() {
        return health;
    }

    public boolean blocksWalking() {
        return blocksWalking;
    }
}
