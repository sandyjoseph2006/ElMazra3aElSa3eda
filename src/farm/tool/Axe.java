package farm.tool;

import farm.item.ActionResult;
import farm.world.GameWorld;
import farm.world.ObstacleType;
import farm.world.Tile;

/** Chops logs. Only the steel axe can break hardwood stumps. */
public class Axe extends Tool {
    public static final String ID = "axe";

    public Axe() {
        super(ID, "Axe");
    }

    @Override
    protected ActionResult work(GameWorld world, int row, int col) {
        Tile tile = world.getMap().getTile(row, col);
        if (hasObstacle(tile, ObstacleType.HARDWOOD_STUMP) && getTier() != ToolTier.STEEL) {
            return ActionResult.failure("This hardwood stump needs a Steel Axe.");
        }
        if (hasObstacle(tile, ObstacleType.LOG) || hasObstacle(tile, ObstacleType.WEED)
                || hasObstacle(tile, ObstacleType.HARDWOOD_STUMP)) {
            return hitObstacle(world, tile);
        }
        return ActionResult.failure("Use the axe on logs and stumps.");
    }

    @Override
    public String getDescription() {
        return "Chops logs for wood";
    }
}
