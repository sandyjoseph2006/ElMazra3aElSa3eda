package farm.crop;

/** The fixed facts about every crop: season, prices and growing time. */
public enum CropType {
    // name, season, seed price, growth days, regrow days (0 = single harvest), sell price, energy when eaten
    PARSNIP("Parsnip", Season.SPRING, 20, 4, 0, 35, 10),
    CAULIFLOWER("Cauliflower", Season.SPRING, 80, 12, 0, 175, 25),
    STRAWBERRY("Strawberry", Season.SPRING, 100, 8, 4, 120, 20),
    TOMATO("Tomato", Season.SUMMER, 50, 6, 3, 60, 12),
    WATERMELON("Watermelon", Season.SUMMER, 100, 10, 0, 230, 30),
    EGGPLANT("Eggplant", Season.AUTUMN, 30, 5, 0, 60, 12),
    PUMPKIN("Pumpkin", Season.AUTUMN, 100, 11, 0, 250, 30),
    GRAPE("Grape", Season.AUTUMN, 80, 7, 3, 80, 15),
    CARROT("Carrot", Season.WINTER, 30, 4, 0, 50, 12),
    CABBAGE("Cabbage", Season.WINTER, 80, 9, 0, 190, 25),
    PEAS("Peas", Season.WINTER, 70, 6, 3, 55, 10);

    private final String displayName;
    private final Season season;
    private final int seedPrice;
    private final int growthDays;
    private final int regrowDays;
    private final int sellPrice;
    private final int energy;

    CropType(String displayName, Season season, int seedPrice, int growthDays,
             int regrowDays, int sellPrice, int energy) {
        this.displayName = displayName;
        this.season = season;
        this.seedPrice = seedPrice;
        this.growthDays = growthDays;
        this.regrowDays = regrowDays;
        this.sellPrice = sellPrice;
        this.energy = energy;
    }

    /** Creates a new plant of the correct subclass for this crop. */
    public Crop createCrop() {
        return regrowDays > 0 ? new RegrowingCrop(this) : new SingleHarvestCrop(this);
    }

    public String getSeedId() {
        return "seed_" + name().toLowerCase();
    }

    public String getProduceId() {
        return name().toLowerCase();
    }

    public String getDisplayName() {
        return displayName;
    }

    public Season getSeason() {
        return season;
    }

    public int getSeedPrice() {
        return seedPrice;
    }

    public int getGrowthDays() {
        return growthDays;
    }

    public int getRegrowDays() {
        return regrowDays;
    }

    public int getSellPrice() {
        return sellPrice;
    }

    public int getEnergy() {
        return energy;
    }
}
