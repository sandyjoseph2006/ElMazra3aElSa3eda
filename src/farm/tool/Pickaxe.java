package farm.tool;

import farm.item.ActionResult;
import farm.world.GameWorld;
import farm.world.ObstacleType;
import farm.world.Tile;

/** Breaks rocks, and turns empty tilled soil back into grass. */
public class Pickaxe extends Tool {
    public static final String ID = "pickaxe";

    public Pickaxe() {
        super(ID, "Pickaxe");
    }

    @Override
    protected ActionResult work(GameWorld world, int row, int col) {
        Tile tile = world.getMap().getTile(row, col);
        if (hasObstacle(tile, ObstacleType.STONE) || hasObstacle(tile, ObstacleType.WEED)) {
            return hitObstacle(world, tile);
        }
        if (tile.untill()) {
            return ActionResult.success("");
        }
        return ActionResult.failure("Use the pickaxe on rocks.");
    }

    @Override
    public String getDescription() {
        return "Breaks rocks for stone, coal and ore";
    }
}
