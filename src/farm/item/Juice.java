package farm.item;

import farm.system.Stat;

/** A drink made in the kitchen of the final home. */
public class Juice extends Food {

    public Juice(String id, String name, int sellPrice, int energy) {
        super(id, name, sellPrice, energy);
    }

    @Override
    public Stat getShippingStat() {
        return Stat.JUICES_SHIPPED;
    }
}
