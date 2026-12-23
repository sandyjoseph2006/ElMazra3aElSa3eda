package farm.item;

import farm.crop.CropType;
import farm.world.GameWorld;
import farm.world.SoilState;
import farm.world.Tile;

/** A seed packet that plants one crop on tilled soil. */
public class Seed extends Item {
    private final CropType cropType;

    public Seed(CropType cropType) {
        super(cropType.getSeedId(), cropType.getDisplayName() + " Seeds", 0);
        this.cropType = cropType;
    }

    @Override
    public ActionResult useOn(GameWorld world, int row, int col) {
        Tile tile = world.getMap().getTile(row, col);
        if (tile.getSoil() == SoilState.UNTILLED) {
            return ActionResult.failure("Till the soil with the hoe first.");
        }
        if (tile.getCrop() != null || tile.getPlacedObject() != null) {
            return ActionResult.failure("Something is already here.");
        }
        if (cropType.getSeason() != world.getCalendar().getSeason()) {
            return ActionResult.failure(cropType.getDisplayName() + " only grows in "
                    + cropType.getSeason().getDisplayName() + ".");
        }
        tile.plant(cropType.createCrop());
        world.getFarmer().getInventory().remove(getId(), 1);
        return ActionResult.success("");
    }

    @Override
    public String getDescription() {
        String text = cropType.getSeason().getDisplayName() + ". " + cropType.getGrowthDays() + " days";
        if (cropType.getRegrowDays() > 0) {
            text += ", then every " + cropType.getRegrowDays();
        }
        return text + ". Sells for " + cropType.getSellPrice() + "g";
    }

    public CropType getCropType() {
        return cropType;
    }
}
