package farm.item;

import farm.crop.CropType;
import farm.system.Stat;

/** A harvested crop. */
public class Produce extends Food {

    public Produce(CropType type) {
        super(type.getProduceId(), type.getDisplayName(), type.getSellPrice(), type.getEnergy());
    }

    @Override
    public Stat getShippingStat() {
        return Stat.CROPS_SHIPPED;
    }
}
