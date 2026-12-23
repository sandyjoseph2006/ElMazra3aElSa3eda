package farm.system;

/** A goal that belongs to one level and pays gold when it is reached. */
public enum Objective {
    CLEAR_LAND(FarmLevel.HUT, "Clear debris", Stat.DEBRIS_CLEARED, 15, 200),
    FIRST_SALES(FarmLevel.HUT, "Ship crops", Stat.CROPS_SHIPPED, 12, 500),
    BIG_SALES(FarmLevel.COTTAGE, "Ship crops", Stat.CROPS_SHIPPED, 40, 2000),
    BETTER_TOOLS(FarmLevel.COTTAGE, "Upgrade a tool", Stat.TOOLS_UPGRADED, 1, 1500),
    GUARD_CROPS(FarmLevel.HOUSE, "Place a scarecrow", Stat.SCARECROWS_PLACED, 1, 800),
    EXPAND_FARM(FarmLevel.HOUSE, "Break hardwood stumps", Stat.HARDWOOD_CLEARED, 2, 4000),
    JUICE_MAKER(FarmLevel.VILLA, "Ship juices", Stat.JUICES_SHIPPED, 8, 5000);

    private final FarmLevel level;
    private final String description;
    private final Stat stat;
    private final int target;
    private final int reward;

    Objective(FarmLevel level, String description, Stat stat, int target, int reward) {
        this.level = level;
        this.description = description;
        this.stat = stat;
        this.target = target;
        this.reward = reward;
    }

    public FarmLevel getLevel() {
        return level;
    }

    public String getDescription() {
        return description;
    }

    public Stat getStat() {
        return stat;
    }

    public int getTarget() {
        return target;
    }

    public int getReward() {
        return reward;
    }
}
