package farm.ui;

import farm.item.Inventory;
import farm.item.Item;
import farm.item.ItemStack;
import farm.system.ShippingBin;

import java.util.ArrayList;
import java.util.List;

/** Moves items between the inventory and the shipping bin. */
public class ShippingOverlay extends ListOverlay {

    public ShippingOverlay(FarmScreen farm) {
        super(farm);
    }

    @Override
    protected String getTitle() {
        return "Shipping Bin";
    }

    @Override
    protected String getSubtitle() {
        return "In the bin: " + farm.getWorld().getShippingBin().getTotalValue() + "g. You are paid when you sleep.";
    }

    @Override
    protected String getEmptyText() {
        return "You have nothing to sell yet. Harvest a crop first.";
    }

    @Override
    protected List<ListRow> createRows() {
        ShippingBin bin = farm.getWorld().getShippingBin();
        Inventory inventory = farm.getWorld().getFarmer().getInventory();
        List<ListRow> rows = new ArrayList<>();
        for (ItemStack stack : bin.getContents()) {
            Item item = stack.getItem();
            rows.add(new ListRow(item, "In bin: " + stack.getQuantity() + " " + item.getName(),
                    "Worth " + item.getSellPrice() * stack.getQuantity() + "g")
                    .withButton("Take back", inventory.hasRoomFor(item), () -> bin.takeBack(inventory, item)));
        }
        for (int slot = 0; slot < Inventory.SIZE; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack != null && stack.getItem().isSellable()) {
                Item item = stack.getItem();
                int quantity = stack.getQuantity();
                rows.add(new ListRow(item, quantity + " " + item.getName(), item.getSellPrice() + "g each")
                        .withButton("Ship 1", true, () -> bin.deposit(inventory, item, 1))
                        .withButton("Ship all", true, () -> bin.deposit(inventory, item, quantity)));
            }
        }
        return rows;
    }
}
