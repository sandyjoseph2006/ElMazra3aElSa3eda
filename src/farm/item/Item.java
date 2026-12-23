package farm.item;

import farm.system.Stat;
import farm.world.GameWorld;

/** Anything that can sit in an inventory slot. */
public abstract class Item {
    private final String id;
    private final String name;
    private final int sellPrice;

    protected Item(String id, String name, int sellPrice) {
        this.id = id;
        this.name = name;
        this.sellPrice = sellPrice;
    }

    public abstract String getDescription();

    /** Uses this item on a tile. Each kind of item overrides this with its own behaviour. */
    public ActionResult useOn(GameWorld world, int row, int col) {
        return ActionResult.failure(getName() + " can't be used on the ground.");
    }

    /** The progress counter that goes up when this item is shipped, or null if there is none. */
    public Stat getShippingStat() {
        return null;
    }

    public boolean isStackable() {
        return true;
    }

    public boolean isSellable() {
        return sellPrice > 0;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getSellPrice() {
        return sellPrice;
    }
}
