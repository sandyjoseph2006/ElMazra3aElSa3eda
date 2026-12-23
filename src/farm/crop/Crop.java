package farm.crop;

/**
 * A plant growing on one tile. Subclasses decide what happens after a harvest.
 */
public abstract class Crop {
    public static final int FINAL_STAGE = 4;
    /** A growing plant dies after this many dry days in a row. */
    public static final int DRY_DAYS_TO_WITHER = 3;

    private final CropType type;
    private int growthDays;
    private int dryDays;
    private boolean withered;

    protected Crop(CropType type) {
        this.type = type;
    }

    /**
     * Applies the effect of harvesting.
     *
     * @return true if the plant stays in the ground, false if it is removed
     */
    public abstract boolean harvest();

    public abstract boolean canRegrow();

    /** Called once every sunrise with the soil state of the day that just ended. */
    public void onSunrise(boolean wasWatered) {
        if (withered || isMature()) {
            return;
        }
        if (wasWatered) {
            growthDays++;
            dryDays = 0;
        } else {
            dryDays++;
            if (dryDays >= DRY_DAYS_TO_WITHER) {
                wither();
            }
        }
    }

    /** Growth stage from 0 (just planted) to 4 (ready to harvest). */
    public int getStage() {
        return Math.min(FINAL_STAGE, growthDays * FINAL_STAGE / type.getGrowthDays());
    }

    public boolean isMature() {
        return !withered && getStage() == FINAL_STAGE;
    }

    public void wither() {
        withered = true;
    }

    /** Moves the plant back so it needs the given number of watered days again. */
    protected void setDaysUntilMature(int days) {
        growthDays = type.getGrowthDays() - days;
        dryDays = 0;
    }

    /** Puts back values read from a save file. */
    public void restore(int savedGrowthDays, int savedDryDays, boolean savedWithered) {
        growthDays = savedGrowthDays;
        dryDays = savedDryDays;
        withered = savedWithered;
    }

    public CropType getType() {
        return type;
    }

    public int getGrowthDays() {
        return growthDays;
    }

    public int getDryDays() {
        return dryDays;
    }

    public boolean isWithered() {
        return withered;
    }
}
