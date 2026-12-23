package farm.item;

import farm.crop.CropType;

import java.util.LinkedHashMap;
import java.util.Map;

/** One shared copy of every item that never changes. Tools are not here because they can be upgraded. */
public final class ItemCatalog {
    public static final String WOOD = "wood";
    public static final String STONE = "stone";
    public static final String COAL = "coal";
    public static final String COPPER_ORE = "copper_ore";
    public static final String IRON_ORE = "iron_ore";
    public static final String COPPER_BAR = "copper_bar";
    public static final String STEEL_BAR = "steel_bar";
    public static final String SCARECROW = "scarecrow";
    public static final String SPRINKLER = "sprinkler";
    public static final String QUALITY_SPRINKLER = "quality_sprinkler";
    public static final String TILAPIA = "tilapia";
    public static final String CATFISH = "catfish";

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    static {
        register(new Material(WOOD, "Wood", 2, "From logs and stumps"));
        register(new Material(STONE, "Stone", 2, "From rocks"));
        register(new Material(COAL, "Coal", 15, "Sometimes found in rocks"));
        register(new Material(COPPER_ORE, "Copper Ore", 10, "Sometimes found in rocks"));
        register(new Material(IRON_ORE, "Iron Ore", 20, "Found in rocks from level 2"));
        register(new Material(COPPER_BAR, "Copper Bar", 40, "For copper tools"));
        register(new Material(STEEL_BAR, "Steel Bar", 90, "For steel tools"));
        for (CropType type : CropType.values()) {
            register(new Seed(type));
            register(new Produce(type));
        }
        register(new Fish(TILAPIA, "Tilapia", 45, 15));
        register(new Fish(CATFISH, "Catfish", 95, 25));
        register(new Juice("juice_strawberry", "Strawberry Juice", 340, 50));
        register(new Juice("juice_tomato", "Tomato Juice", 180, 40));
        register(new Juice("juice_watermelon", "Watermelon Juice", 620, 60));
        register(new Juice("juice_grape", "Grape Juice", 230, 45));
        register(new Juice("juice_carrot", "Carrot Juice", 150, 40));
        register(new Scarecrow());
        register(new Sprinkler(SPRINKLER, "Sprinkler", false));
        register(new Sprinkler(QUALITY_SPRINKLER, "Quality Sprinkler", true));
    }

    private ItemCatalog() {
    }

    private static void register(Item item) {
        ITEMS.put(item.getId(), item);
    }

    public static Item get(String id) {
        Item item = ITEMS.get(id);
        if (item == null) {
            throw new IllegalArgumentException("Unknown item: " + id);
        }
        return item;
    }

    public static Item seedOf(CropType type) {
        return get(type.getSeedId());
    }

    public static Item produceOf(CropType type) {
        return get(type.getProduceId());
    }
}
