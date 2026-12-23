package farm.system;

import farm.item.Inventory;
import farm.item.Item;
import farm.item.ItemCatalog;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ingredients that can be turned into one new item. */
public class Recipe {
    private final Item result;
    private final FarmLevel requiredLevel;
    private final Map<String, Integer> ingredients = new LinkedHashMap<>();

    public Recipe(String resultId, FarmLevel requiredLevel) {
        this.result = ItemCatalog.get(resultId);
        this.requiredLevel = requiredLevel;
    }

    /** Adds an ingredient. Returns this recipe so calls can be chained. */
    public Recipe with(String itemId, int quantity) {
        ingredients.put(itemId, quantity);
        return this;
    }

    public boolean canMake(Inventory inventory) {
        for (Map.Entry<String, Integer> entry : ingredients.entrySet()) {
            if (inventory.count(entry.getKey()) < entry.getValue()) {
                return false;
            }
        }
        return inventory.hasRoomFor(result);
    }

    public boolean make(Inventory inventory) {
        if (!canMake(inventory)) {
            return false;
        }
        for (Map.Entry<String, Integer> entry : ingredients.entrySet()) {
            inventory.remove(entry.getKey(), entry.getValue());
        }
        return inventory.add(result, 1);
    }

    /** For example "50/50 Wood, 0/1 Coal", showing owned and needed amounts. */
    public String describeIngredients(Inventory inventory) {
        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : ingredients.entrySet()) {
            parts.add(inventory.count(entry.getKey()) + "/" + entry.getValue() + " "
                    + ItemCatalog.get(entry.getKey()).getName());
        }
        return String.join(", ", parts);
    }

    public Item getResult() {
        return result;
    }

    public FarmLevel getRequiredLevel() {
        return requiredLevel;
    }
}
