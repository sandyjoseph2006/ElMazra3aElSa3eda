package farm.system;

/** The four levels. Each one brings a better home and a faster vehicle. */
public enum FarmLevel {
    HUT("Hut", "Handcart", 1.2, 0),
    COTTAGE("Cottage", "Bicycle", 1.5, 600),
    HOUSE("House", "Tractor", 1.8, 2500),
    VILLA("Villa", "Truck", 2.2, 6000);

    private final String homeName;
    private final String vehicleName;
    private final double vehicleSpeed;
    private final int upgradeCost;

    FarmLevel(String homeName, String vehicleName, double vehicleSpeed, int upgradeCost) {
        this.homeName = homeName;
        this.vehicleName = vehicleName;
        this.vehicleSpeed = vehicleSpeed;
        this.upgradeCost = upgradeCost;
    }

    public int getNumber() {
        return ordinal() + 1;
    }

    public boolean isLast() {
        return this == VILLA;
    }

    public FarmLevel next() {
        return isLast() ? this : values()[ordinal() + 1];
    }

    public String getHomeName() {
        return homeName;
    }

    public String getVehicleName() {
        return vehicleName;
    }

    public double getVehicleSpeed() {
        return vehicleSpeed;
    }

    /** Gold needed to move into this home. */
    public int getUpgradeCost() {
        return upgradeCost;
    }
}
