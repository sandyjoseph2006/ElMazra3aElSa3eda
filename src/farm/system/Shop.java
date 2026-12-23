package farm.system;

import farm.item.Inventory;
import farm.item.Item;
import farm.world.Farmer;

/** Shared buying rule for the market and the blacksmith. */
public class Shop {

    public boolean canBuy(Farmer farmer, Item item, int price, int quantity) {
        return farmer.getGold() >= price * quantity && farmer.getInventory().hasRoomFor(item);
    }

    public boolean buy(Farmer farmer, Item item, int price, int quantity) {
        Inventory inventory = farmer.getInventory();
        if (!canBuy(farmer, item, price, quantity)) {
            return false;
        }
        farmer.spendGold(price * quantity);
        return inventory.add(item, quantity);
    }
}
