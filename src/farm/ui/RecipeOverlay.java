package farm.ui;

import farm.item.Inventory;
import farm.system.Recipe;

import java.util.ArrayList;
import java.util.List;

/** Shows a list of recipes. The workbench and the juice kitchen both use it. */
public class RecipeOverlay extends ListOverlay {
    private final String title;
    private final List<Recipe> recipes;

    public RecipeOverlay(FarmScreen farm, String title, List<Recipe> recipes) {
        super(farm);
        this.title = title;
        this.recipes = recipes;
    }

    @Override
    protected String getTitle() {
        return title;
    }

    @Override
    protected String getSubtitle() {
        return "Numbers show what you have / what you need";
    }

    @Override
    protected List<ListRow> createRows() {
        Inventory inventory = farm.getWorld().getFarmer().getInventory();
        List<ListRow> rows = new ArrayList<>();
        for (Recipe recipe : recipes) {
            String name = recipe.getResult().getName();
            if (farm.getWorld().getLevel().compareTo(recipe.getRequiredLevel()) < 0) {
                rows.add(new ListRow(recipe.getResult(), name,
                        "Opens at level " + recipe.getRequiredLevel().getNumber()));
            } else {
                rows.add(new ListRow(recipe.getResult(), name, recipe.describeIngredients(inventory))
                        .withButton("Make", recipe.canMake(inventory), () -> recipe.make(inventory)));
            }
        }
        return rows;
    }
}
