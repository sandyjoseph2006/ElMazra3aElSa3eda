package farm.tool;

import farm.item.ActionResult;
import farm.world.GameWorld;
import farm.world.ObstacleType;
import farm.world.Tile;

/** Turns grass into soil that seeds can be planted in. */
public class Hoe extends Tool {
    public static final String ID = "hoe";

    public Hoe() {
        super(ID, "Hoe");
    }

    @Override
    protected ActionResult work(GameWorld world, int row, int col) {
        Tile target = world.getMap().getTile(row, col);
        if (hasObstacle(target, ObstacleType.WEED)) {
            return hitObstacle(world, target);
        }
        int tilled = 0;
        for (int[] position : getTier().getArea(row, col, world.getFarmer().getDirection())) {
            if (world.getMap().isInside(position[0], position[1])
                    && world.getMap().getTile(position[0], position[1]).till()) {
                tilled++;
            }
        }
        return tilled > 0 ? ActionResult.success("") : ActionResult.failure("This tile can't be tilled.");
    }

    @Override
    public String getDescription() {
        return "Tills grass so you can plant seeds";
    }
}
