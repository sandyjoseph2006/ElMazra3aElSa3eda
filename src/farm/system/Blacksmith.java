package farm.system;

import farm.item.Inventory;
import farm.item.ItemCatalog;
import farm.tool.Tool;
import farm.tool.ToolTier;
import farm.world.Farmer;
import farm.world.GameWorld;

/** Sells metal and upgrades tools for gold and bars. */
public class Blacksmith extends Shop {
    public static final int COAL_PRICE = 50;
    public static final int COPPER_BAR_PRICE = 120;
    public static final int STEEL_BAR_PRICE = 300;
    public static final int BARS_NEEDED = 5;
    private static final int COPPER_UPGRADE_PRICE = 2000;
    private static final int STEEL_UPGRADE_PRICE = 5000;

    public int getUpgradePrice(ToolTier target) {
        return target == ToolTier.COPPER ? COPPER_UPGRADE_PRICE : STEEL_UPGRADE_PRICE;
    }

    public String getBarId(ToolTier target) {
        return target == ToolTier.COPPER ? ItemCatalog.COPPER_BAR : ItemCatalog.STEEL_BAR;
    }

    /** Copper work starts at level 2 and steel work at level 3. */
    public FarmLevel getRequiredLevel(ToolTier target) {
        return target == ToolTier.COPPER ? FarmLevel.COTTAGE : FarmLevel.HOUSE;
    }

    public boolean canUpgrade(GameWorld world, Tool tool) {
        if (tool.getTier().isHighest()) {
            return false;
        }
        ToolTier target = tool.getTier().next();
        Farmer farmer = world.getFarmer();
        return world.getLevel().compareTo(getRequiredLevel(target)) >= 0
                && farmer.getGold() >= getUpgradePrice(target)
                && farmer.getInventory().count(getBarId(target)) >= BARS_NEEDED;
    }

    public boolean upgrade(GameWorld world, Tool tool) {
        if (!canUpgrade(world, tool)) {
            return false;
        }
        ToolTier target = tool.getTier().next();
        Inventory inventory = world.getFarmer().getInventory();
        world.getFarmer().spendGold(getUpgradePrice(target));
        inventory.remove(getBarId(target), BARS_NEEDED);
        tool.upgrade();
        world.getProgress().add(Stat.TOOLS_UPGRADED, 1);
        world.notifyPlayer("You now have a " + tool.getName() + "!");
        world.checkObjectives();
        return true;
    }
}
