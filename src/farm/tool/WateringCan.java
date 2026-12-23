package farm.tool;

import farm.item.ActionResult;
import farm.world.GameWorld;
import farm.world.Terrain;

/** Waters tilled soil. It holds limited water and is refilled at the river. */
public class WateringCan extends Tool {
    public static final String ID = "watering_can";
    private static final int CAPACITY_PER_POWER = 20;

    private int water;

    public WateringCan() {
        super(ID, "Watering Can");
        water = getCapacity();
    }

    @Override
    protected ActionResult work(GameWorld world, int row, int col) {
        if (world.getMap().getTile(row, col).getTerrain() == Terrain.WATER) {
            if (water == getCapacity()) {
                return ActionResult.failure("The watering can is already full.");
            }
            water = getCapacity();
            return ActionResult.success("Watering can refilled.");
        }
        if (water == 0) {
            return ActionResult.failure("The watering can is empty. Refill it at the river.");
        }
        int watered = 0;
        for (int[] position : getTier().getArea(row, col, world.getFarmer().getDirection())) {
            if (water > 0 && world.getMap().isInside(position[0], position[1])
                    && world.getMap().getTile(position[0], position[1]).water()) {
                water--;
                watered++;
            }
        }
        return watered > 0 ? ActionResult.success("") : ActionResult.failure("Only dry, tilled soil needs water.");
    }

    @Override
    public void upgrade() {
        super.upgrade();
        water = getCapacity();
    }

    public int getCapacity() {
        return CAPACITY_PER_POWER * getTier().getPower();
    }

    public int getWater() {
        return water;
    }

    public void setWater(int water) {
        this.water = Math.max(0, Math.min(getCapacity(), water));
    }

    @Override
    public String getDescription() {
        return "Water: " + water + "/" + getCapacity() + ". Refill at the river";
    }
}
