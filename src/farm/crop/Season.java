package farm.crop;

/** The four seasons, in calendar order. */
public enum Season {
    SPRING("Spring", 20), SUMMER("Summer", 5), AUTUMN("Autumn", 25), WINTER("Winter", 35);

    private final String displayName;
    private final int rainChancePercent;

    Season(String displayName, int rainChancePercent) {
        this.displayName = displayName;
        this.rainChancePercent = rainChancePercent;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getRainChancePercent() {
        return rainChancePercent;
    }

    public Season next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
