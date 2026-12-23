package farm.world;

import farm.item.Inventory;

/** The player's character: position, energy, gold, skill and inventory. */
public class Farmer {
    public static final int MAX_ENERGY = 100;
    private static final double WALK_SPEED = 4.2;
    private static final double EXHAUSTED_FACTOR = 0.5;
    private static final double BODY_HALF_WIDTH = 0.28;
    private static final double BODY_HALF_HEIGHT = 0.2;
    private static final int XP_PER_SKILL_LEVEL = 100;
    private static final int MAX_SKILL_LEVEL = 10;

    private final String name;
    private final Inventory inventory = new Inventory();
    private double x = FarmMap.START_COL + 0.5;
    private double y = FarmMap.START_ROW + 0.5;
    private Direction direction = Direction.DOWN;
    private boolean walking;
    private double walkTime;
    private boolean riding;
    private int energy = MAX_ENERGY;
    private boolean exhausted;
    private int gold;
    private int farmingXp;

    public Farmer(String name, int gold) {
        this.name = name;
        this.gold = gold;
    }

    /** Moves the farmer, sliding along anything that blocks the way. */
    public void move(FarmMap map, int xStep, int yStep, double seconds, double vehicleSpeed) {
        walking = xStep != 0 || yStep != 0;
        if (!walking) {
            walkTime = 0;
            return;
        }
        walkTime += seconds;
        if (xStep != 0) {
            direction = xStep < 0 ? Direction.LEFT : Direction.RIGHT;
        } else {
            direction = yStep < 0 ? Direction.UP : Direction.DOWN;
        }
        double distance = WALK_SPEED * seconds * (riding ? vehicleSpeed : 1);
        if (exhausted) {
            distance *= EXHAUSTED_FACTOR;
        }
        if (xStep != 0 && yStep != 0) {
            distance /= Math.sqrt(2);
        }
        if (canStandAt(map, x + xStep * distance, y)) {
            x += xStep * distance;
        }
        if (canStandAt(map, x, y + yStep * distance)) {
            y += yStep * distance;
        }
    }

    private boolean canStandAt(FarmMap map, double newX, double newY) {
        double[] xOffsets = {-BODY_HALF_WIDTH, BODY_HALF_WIDTH};
        double[] yOffsets = {-BODY_HALF_HEIGHT, BODY_HALF_HEIGHT};
        for (double xOffset : xOffsets) {
            for (double yOffset : yOffsets) {
                int row = (int) Math.floor(newY + yOffset);
                int col = (int) Math.floor(newX + xOffset);
                if (!map.isWalkable(row, col) && !isTouching(row, col)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Lets the farmer step away from an object that was just placed against the body. */
    private boolean isTouching(int row, int col) {
        return x + BODY_HALF_WIDTH > col && x - BODY_HALF_WIDTH < col + 1
                && y + BODY_HALF_HEIGHT > row && y - BODY_HALF_HEIGHT < row + 1;
    }

    /** Working with no energy left makes the farmer exhausted: slow now and tired tomorrow. */
    public void spendEnergy(int amount) {
        if (energy <= 0) {
            exhausted = true;
        }
        energy = Math.max(0, energy - amount);
    }

    public void restoreEnergy(int amount) {
        energy = Math.min(MAX_ENERGY, energy + amount);
    }

    /** Wakes up rested, or with half energy after a bad day. */
    public void wakeUp(boolean fainted) {
        energy = fainted || exhausted ? MAX_ENERGY / 2 : MAX_ENERGY;
        exhausted = false;
        riding = false;
        x = FarmMap.START_COL + 0.5;
        y = FarmMap.START_ROW + 0.5;
        direction = Direction.DOWN;
    }

    public boolean spendGold(int amount) {
        if (gold < amount) {
            return false;
        }
        gold -= amount;
        return true;
    }

    public void earnGold(int amount) {
        gold += amount;
    }

    public void gainFarmingXp(int amount) {
        farmingXp += amount;
    }

    public int getFarmingLevel() {
        return Math.min(MAX_SKILL_LEVEL, 1 + farmingXp / XP_PER_SKILL_LEVEL);
    }

    /** Puts back values read from a save file. */
    public void restore(double savedX, double savedY, int savedEnergy, boolean savedExhausted, int savedXp) {
        x = savedX;
        y = savedY;
        energy = savedEnergy;
        exhausted = savedExhausted;
        farmingXp = savedXp;
    }

    public int getRow() {
        return (int) Math.floor(y);
    }

    public int getCol() {
        return (int) Math.floor(x);
    }

    public int getFacingRow() {
        return getRow() + direction.getRowStep();
    }

    public int getFacingCol() {
        return getCol() + direction.getColStep();
    }

    public String getName() {
        return name;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public boolean isWalking() {
        return walking;
    }

    public double getWalkTime() {
        return walkTime;
    }

    public boolean isRiding() {
        return riding;
    }

    public void setRiding(boolean riding) {
        this.riding = riding;
    }

    public int getEnergy() {
        return energy;
    }

    public boolean isExhausted() {
        return exhausted;
    }

    public int getGold() {
        return gold;
    }

    public int getFarmingXp() {
        return farmingXp;
    }
}
