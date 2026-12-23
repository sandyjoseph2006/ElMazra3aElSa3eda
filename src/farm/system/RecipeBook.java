package farm.system;

import farm.item.ItemCatalog;

import java.util.List;

/** All recipes in the game. */
public final class RecipeBook {
    private static final List<Recipe> WORKBENCH = List.of(
            new Recipe(ItemCatalog.SCARECROW, FarmLevel.HUT).with(ItemCatalog.WOOD, 50).with(ItemCatalog.COAL, 1),
            new Recipe(ItemCatalog.COPPER_BAR, FarmLevel.HUT).with(ItemCatalog.COPPER_ORE, 2),
            new Recipe(ItemCatalog.STEEL_BAR, FarmLevel.COTTAGE)
                    .with(ItemCatalog.IRON_ORE, 2).with(ItemCatalog.COAL, 1),
            new Recipe(ItemCatalog.SPRINKLER, FarmLevel.COTTAGE)
                    .with(ItemCatalog.COPPER_BAR, 2).with(ItemCatalog.STONE, 10),
            new Recipe(ItemCatalog.QUALITY_SPRINKLER, FarmLevel.HOUSE)
                    .with(ItemCatalog.STEEL_BAR, 2).with(ItemCatalog.COPPER_BAR, 1));

    private static final List<Recipe> KITCHEN = List.of(
            new Recipe("juice_strawberry", FarmLevel.VILLA).with("strawberry", 2),
            new Recipe("juice_tomato", FarmLevel.VILLA).with("tomato", 2),
            new Recipe("juice_watermelon", FarmLevel.VILLA).with("watermelon", 2),
            new Recipe("juice_grape", FarmLevel.VILLA).with("grape", 2),
            new Recipe("juice_carrot", FarmLevel.VILLA).with("carrot", 2));

    private RecipeBook() {
    }

    public static List<Recipe> getWorkbenchRecipes() {
        return WORKBENCH;
    }

    public static List<Recipe> getKitchenRecipes() {
        return KITCHEN;
    }
}
