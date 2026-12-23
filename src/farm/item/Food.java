package farm.item;

import farm.world.Farmer;

/** Something the farmer can eat to get energy back. */
public abstract class Food extends Item {
    private final int energy;

    protected Food(String id, String name, int sellPrice, int energy) {
        super(id, name, sellPrice);
        this.energy = energy;
    }

    /** Eats one of this food from the farmer's inventory. */
    public void eat(Farmer farmer) {
        if (farmer.getInventory().remove(getId(), 1)) {
            farmer.restoreEnergy(energy);
        }
    }

    @Override
    public String getDescription() {
        return "Sells for " + getSellPrice() + "g. Press Q to eat: +" + energy + " energy";
    }

    public int getEnergy() {
        return energy;
    }
}
