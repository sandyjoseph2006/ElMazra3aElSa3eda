package farm.item;

import farm.world.GameWorld;
import farm.world.Tile;

/** A crafted object that stands on a tile and helps the farm. */
public abstract class Placeable extends Item {

    protected Placeable(String id, String name) {
        super(id, name, 0);
    }

    /** Runs every morning for each placed object. Does nothing unless overridden. */
    public void onMorning(GameWorld world, int row, int col) {
    }

    /** True if an object standing at (row, col) keeps crows away from the crop tile. */
    public boolean protectsFromCrows(int row, int col, int cropRow, int cropCol) {
        return false;
    }

    public abstract boolean blocksWalking();

    /** Called after the object was put on the farm. */
    protected void onPlaced(GameWorld world) {
    }

    @Override
    public ActionResult useOn(GameWorld world, int row, int col) {
        Tile tile = world.getMap().getTile(row, col);
        if (!tile.isFreeForPlacing()) {
            return ActionResult.failure("Choose an empty grass or soil tile.");
        }
        tile.setPlacedObject(this);
        world.getFarmer().getInventory().remove(getId(), 1);
        onPlaced(world);
        return ActionResult.success(getName() + " placed. Press E to pick it up.");
    }
}
