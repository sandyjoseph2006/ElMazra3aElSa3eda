package farm.item;

import farm.system.Stat;
import farm.world.GameWorld;

/** Keeps crows away from an 8x8 area of crops. */
public class Scarecrow extends Placeable {
    private static final int TILES_BEFORE = 4;
    private static final int TILES_AFTER = 3;

    public Scarecrow() {
        super("scarecrow", "Scarecrow");
    }

    @Override
    public boolean protectsFromCrows(int row, int col, int cropRow, int cropCol) {
        return isInRange(row, cropRow) && isInRange(col, cropCol);
    }

    private boolean isInRange(int centre, int value) {
        return value >= centre - TILES_BEFORE && value <= centre + TILES_AFTER;
    }

    @Override
    public boolean blocksWalking() {
        return true;
    }

    @Override
    protected void onPlaced(GameWorld world) {
        world.getProgress().add(Stat.SCARECROWS_PLACED, 1);
    }

    @Override
    public String getDescription() {
        return "Protects an 8x8 area from hungry crows";
    }
}
