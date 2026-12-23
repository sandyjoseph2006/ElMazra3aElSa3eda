package farm.crop;

/** A crop that is pulled out of the ground when harvested, like a parsnip. */
public class SingleHarvestCrop extends Crop {

    public SingleHarvestCrop(CropType type) {
        super(type);
    }

    @Override
    public boolean harvest() {
        return false;
    }

    @Override
    public boolean canRegrow() {
        return false;
    }
}
