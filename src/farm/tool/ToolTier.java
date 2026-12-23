package farm.tool;

import farm.world.Direction;

import java.util.ArrayList;
import java.util.List;

/** Tool quality. Better tiers hit harder and reach more tiles. */
public enum ToolTier {
    BASIC("Basic", 1, 1, 1), COPPER("Copper", 2, 3, 1), STEEL("Steel", 3, 3, 3);

    private final String displayName;
    private final int power;
    private final int length;
    private final int width;

    ToolTier(String displayName, int power, int length, int width) {
        this.displayName = displayName;
        this.power = power;
        this.length = length;
        this.width = width;
    }

    /** Tiles reached from the target, going away from the farmer: 1x1, 1x3 or 3x3. */
    public List<int[]> getArea(int row, int col, Direction direction) {
        List<int[]> area = new ArrayList<>();
        for (int forward = 0; forward < length; forward++) {
            for (int side = -(width / 2); side <= width / 2; side++) {
                int targetRow = row + direction.getRowStep() * forward + direction.getColStep() * side;
                int targetCol = col + direction.getColStep() * forward + direction.getRowStep() * side;
                area.add(new int[]{targetRow, targetCol});
            }
        }
        return area;
    }

    public boolean isHighest() {
        return this == STEEL;
    }

    public ToolTier next() {
        return isHighest() ? this : values()[ordinal() + 1];
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getPower() {
        return power;
    }
}
