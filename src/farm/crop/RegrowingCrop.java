package farm.crop;

/** A crop that keeps giving produce after the first harvest, like a strawberry. */
public class RegrowingCrop extends Crop {

    public RegrowingCrop(CropType type) {
        super(type);
    }

    @Override
    public boolean harvest() {
        setDaysUntilMature(getType().getRegrowDays());
        return true;
    }

    @Override
    public boolean canRegrow() {
        return true;
    }
}
