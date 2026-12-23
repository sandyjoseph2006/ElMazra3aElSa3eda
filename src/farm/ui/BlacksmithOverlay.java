package farm.ui;

import farm.item.Item;
import farm.item.ItemCatalog;
import farm.system.Blacksmith;
import farm.system.FarmLevel;
import farm.tool.Axe;
import farm.tool.Hoe;
import farm.tool.Pickaxe;
import farm.tool.Tool;
import farm.tool.ToolTier;
import farm.tool.WateringCan;
import farm.world.Farmer;
import farm.world.GameWorld;

import java.util.ArrayList;
import java.util.List;

/** Tool upgrades, and metal for sale. */
public class BlacksmithOverlay extends ListOverlay {
    private final Blacksmith blacksmith = new Blacksmith();

    public BlacksmithOverlay(FarmScreen farm) {
        super(farm);
    }

    @Override
    protected String getTitle() {
        return "Blacksmith";
    }

    @Override
    protected List<ListRow> createRows() {
        List<ListRow> rows = new ArrayList<>();
        for (String id : new String[]{WateringCan.ID, Hoe.ID, Axe.ID, Pickaxe.ID}) {
            rows.add(createUpgradeRow(farm.getWorld().findTool(id)));
        }
        rows.add(createSaleRow(ItemCatalog.COPPER_BAR, Blacksmith.COPPER_BAR_PRICE));
        rows.add(createSaleRow(ItemCatalog.STEEL_BAR, Blacksmith.STEEL_BAR_PRICE));
        rows.add(createSaleRow(ItemCatalog.COAL, Blacksmith.COAL_PRICE));
        return rows;
    }

    private ListRow createUpgradeRow(Tool tool) {
        GameWorld world = farm.getWorld();
        if (tool.getTier().isHighest()) {
            return new ListRow(tool, tool.getName(), "This is the best tier.");
        }
        ToolTier target = tool.getTier().next();
        FarmLevel needed = blacksmith.getRequiredLevel(target);
        if (world.getLevel().compareTo(needed) < 0) {
            return new ListRow(tool, tool.getName(), target.getDisplayName() + " upgrade opens at level "
                    + needed.getNumber() + " (" + needed.getHomeName() + ").");
        }
        Item bar = ItemCatalog.get(blacksmith.getBarId(target));
        String cost = blacksmith.getUpgradePrice(target) + "g + "
                + world.getFarmer().getInventory().count(bar.getId()) + "/" + Blacksmith.BARS_NEEDED
                + " " + bar.getName() + "s";
        return new ListRow(tool, tool.getName() + " > " + target.getDisplayName(), cost)
                .withButton("Upgrade", blacksmith.canUpgrade(world, tool), () -> blacksmith.upgrade(world, tool));
    }

    private ListRow createSaleRow(String itemId, int price) {
        Farmer farmer = farm.getWorld().getFarmer();
        Item item = ItemCatalog.get(itemId);
        return new ListRow(item, item.getName() + " - " + price + "g", "You have "
                + farmer.getInventory().count(itemId))
                .withButton("Buy 1", blacksmith.canBuy(farmer, item, price, 1),
                        () -> blacksmith.buy(farmer, item, price, 1))
                .withButton("Buy 5", blacksmith.canBuy(farmer, item, price, 5),
                        () -> blacksmith.buy(farmer, item, price, 5));
    }
}
