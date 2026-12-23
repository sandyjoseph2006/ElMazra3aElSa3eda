package farm.item;

import farm.world.GameWorld;

/** Waters the tiles around it every morning. */
public class Sprinkler extends Placeable {
    private final boolean watersDiagonals;

    public Sprinkler(String id, String name, boolean watersDiagonals) {
        super(id, name);
        this.watersDiagonals = watersDiagonals;
    }

    @Override
    public void onMorning(GameWorld world, int row, int col) {
        for (int rowStep = -1; rowStep <= 1; rowStep++) {
            for (int colStep = -1; colStep <= 1; colStep++) {
                boolean isDiagonal = rowStep != 0 && colStep != 0;
                if ((watersDiagonals || !isDiagonal) && world.getMap().isInside(row + rowStep, col + colStep)) {
                    world.getMap().getTile(row + rowStep, col + colStep).water();
                }
            }
        }
    }

    @Override
    public boolean blocksWalking() {
        return false;
    }

    @Override
    public String getDescription() {
        return "Waters " + (watersDiagonals ? 8 : 4) + " tiles around it every morning";
    }
}
