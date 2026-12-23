package farm.system;

import farm.item.Inventory;
import farm.item.Item;
import farm.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Holds everything the player wants to sell until the end of the day. */
public class ShippingBin {
    private final Map<String, ItemStack> contents = new LinkedHashMap<>();

    /** Moves items from the inventory into the bin. */
    public boolean deposit(Inventory inventory, Item item, int quantity) {
        if (!item.isSellable() || !inventory.remove(item.getId(), quantity)) {
            return false;
        }
        put(item, quantity);
        return true;
    }

    public void put(Item item, int quantity) {
        ItemStack stack = contents.get(item.getId());
        if (stack == null) {
            contents.put(item.getId(), new ItemStack(item, quantity));
        } else {
            stack.add(quantity);
        }
    }

    /** Lets the player change their mind before the day ends. */
    public boolean takeBack(Inventory inventory, Item item) {
        ItemStack stack = contents.get(item.getId());
        if (stack == null || !inventory.add(item, stack.getQuantity())) {
            return false;
        }
        contents.remove(item.getId());
        return true;
    }

    public List<ItemStack> getContents() {
        return new ArrayList<>(contents.values());
    }

    public int getTotalValue() {
        int total = 0;
        for (ItemStack stack : contents.values()) {
            total += stack.getItem().getSellPrice() * stack.getQuantity();
        }
        return total;
    }

    /** Takes everything out, ready to be paid for. */
    public List<ItemStack> empty() {
        List<ItemStack> sold = getContents();
        contents.clear();
        return sold;
    }
}
