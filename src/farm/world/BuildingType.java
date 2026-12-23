package farm.world;

/** The buildings the farmer can enter with E. */
public enum BuildingType {
    MARKET("Market"), BLACKSMITH("Blacksmith"), HOME("Home"), SHIPPING_BIN("Shipping Bin");

    private final String displayName;

    BuildingType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
