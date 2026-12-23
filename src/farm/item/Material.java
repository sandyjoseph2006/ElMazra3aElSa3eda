package farm.item;

/** A crafting resource such as wood, stone or a copper bar. */
public class Material extends Item {
    private final String description;

    public Material(String id, String name, int sellPrice, String description) {
        super(id, name, sellPrice);
        this.description = description;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
