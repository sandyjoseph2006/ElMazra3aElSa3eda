package farm.world;

import farm.crop.Crop;
import farm.crop.CropType;
import farm.item.ActionResult;
import farm.item.Food;
import farm.item.Inventory;
import farm.item.Item;
import farm.item.ItemCatalog;
import farm.item.ItemStack;
import farm.item.Placeable;
import farm.system.Calendar;
import farm.system.DayReport;
import farm.system.FarmLevel;
import farm.system.GameClock;
import farm.system.NewDayRoutine;
import farm.system.Progress;
import farm.system.ShippingBin;
import farm.system.Stat;
import farm.tool.Tool;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Random;

/** The whole state of one farm. The screens call this class and never change tiles themselves. */
public class GameWorld {
    private static final int HARVEST_XP = 8;
    private static final int BONUS_CROP_PERCENT_PER_LEVEL = 3;

    private final FarmMap map = new FarmMap();
    private final Farmer farmer;
    private final GameClock clock = new GameClock();
    private final Calendar calendar = new Calendar();
    private final ShippingBin shippingBin = new ShippingBin();
    private final Progress progress = new Progress();
    private final Random random;
    private final Queue<String> messages = new ArrayDeque<>();
    private FarmLevel level = FarmLevel.HUT;

    public GameWorld(String farmerName, int gold, Random random) {
        this.farmer = new Farmer(farmerName, gold);
        this.random = random;
    }

    /** Uses the item in the active slot. Every item type reacts in its own way (polymorphism). */
    public ActionResult useSelectedItem(int row, int col) {
        ItemStack selected = farmer.getInventory().getSelectedStack();
        if (selected == null || !map.isInside(row, col)) {
            return ActionResult.failure("");
        }
        farmer.setRiding(false);
        ActionResult result = selected.getItem().useOn(this, row, col);
        notifyPlayer(result.getMessage());
        checkObjectives();
        return result;
    }

    /** Harvests a ripe crop or clears a withered one. */
    public boolean harvest(int row, int col) {
        Tile tile = map.getTile(row, col);
        Crop crop = tile.getCrop();
        if (crop == null) {
            return false;
        }
        if (crop.isWithered()) {
            tile.removeCrop();
            notifyPlayer("Cleared a withered plant.");
            return true;
        }
        if (!crop.isMature()) {
            return false;
        }
        CropType type = crop.getType();
        int amount = random.nextInt(100) < farmer.getFarmingLevel() * BONUS_CROP_PERCENT_PER_LEVEL ? 2 : 1;
        if (!farmer.getInventory().add(ItemCatalog.produceOf(type), amount)) {
            notifyPlayer("Your backpack is full.");
            return false;
        }
        if (!crop.harvest()) {
            tile.removeCrop();
        }
        gainHarvestXp();
        notifyPlayer("+" + amount + " " + type.getDisplayName());
        return true;
    }

    private void gainHarvestXp() {
        int before = farmer.getFarmingLevel();
        farmer.gainFarmingXp(HARVEST_XP);
        if (farmer.getFarmingLevel() > before) {
            notifyPlayer("Farming skill is now level " + farmer.getFarmingLevel() + "!");
        }
    }

    public boolean pickUpObject(int row, int col) {
        Tile tile = map.getTile(row, col);
        Placeable object = tile.getPlacedObject();
        if (object == null) {
            return false;
        }
        if (!farmer.getInventory().add(object, 1)) {
            notifyPlayer("Your backpack is full.");
            return false;
        }
        tile.setPlacedObject(null);
        return true;
    }

    /** Gives the resources of a broken obstacle and returns a message about them. */
    public String collectObstacle(ObstacleType type) {
        progress.add(Stat.DEBRIS_CLEARED, 1);
        StringBuilder text = new StringBuilder();
        switch (type) {
            case WEED:
                if (random.nextInt(100) < 15) {
                    give(ItemCatalog.seedOf(calendar.getRandomCrop(random)), 1, text);
                }
                break;
            case LOG:
                give(ItemCatalog.get(ItemCatalog.WOOD), 5, text);
                break;
            case HARDWOOD_STUMP:
                progress.add(Stat.HARDWOOD_CLEARED, 1);
                give(ItemCatalog.get(ItemCatalog.WOOD), 20, text);
                break;
            case STONE:
                give(ItemCatalog.get(ItemCatalog.STONE), 3, text);
                giveSometimes(ItemCatalog.COAL, 30, text);
                giveSometimes(ItemCatalog.COPPER_ORE, 45, text);
                if (level != FarmLevel.HUT) {
                    giveSometimes(ItemCatalog.IRON_ORE, 35, text);
                }
                break;
        }
        return text.toString();
    }

    private void giveSometimes(String itemId, int percent, StringBuilder text) {
        if (random.nextInt(100) < percent) {
            give(ItemCatalog.get(itemId), 1, text);
        }
    }

    private void give(Item item, int quantity, StringBuilder text) {
        if (farmer.getInventory().add(item, quantity)) {
            text.append(text.length() > 0 ? ", " : "").append("+").append(quantity).append(" ").append(item.getName());
        } else {
            text.append(" (no room for ").append(item.getName()).append(")");
        }
    }

    public void eatSelectedFood() {
        ItemStack selected = farmer.getInventory().getSelectedStack();
        if (selected == null || !(selected.getItem() instanceof Food)) {
            notifyPlayer("Select some food first.");
            return;
        }
        if (farmer.getEnergy() == Farmer.MAX_ENERGY) {
            notifyPlayer("Your energy is already full.");
            return;
        }
        Food food = (Food) selected.getItem();
        food.eat(farmer);
        notifyPlayer("Ate " + food.getName() + ": +" + food.getEnergy() + " energy");
    }

    /** Ends the day by sleeping in bed or by fainting at 2:00 AM. */
    public DayReport endDay(boolean fainted) {
        DayReport report = new NewDayRoutine(this).run(fainted);
        checkObjectives();
        return report;
    }

    /** Pays the reward of every goal that was just completed. */
    public void checkObjectives() {
        for (String message : progress.claimRewards(level, farmer)) {
            notifyPlayer(message);
        }
    }

    /** True if every goal is done and there is enough gold for the next home. */
    public boolean canUpgradeHome() {
        return !level.isLast() && progress.isLevelComplete(level) && farmer.getGold() >= level.next().getUpgradeCost();
    }

    public boolean upgradeHome() {
        if (!canUpgradeHome()) {
            return false;
        }
        level = level.next();
        farmer.spendGold(level.getUpgradeCost());
        notifyPlayer("Welcome to your " + level.getHomeName() + "! New vehicle: " + level.getVehicleName() + " (V)");
        checkObjectives();
        return true;
    }

    /** True once the goals of the last level are done. */
    public boolean isGameWon() {
        return level.isLast() && progress.isLevelComplete(level);
    }

    public Tool findTool(String toolId) {
        for (int slot = 0; slot < Inventory.SIZE; slot++) {
            ItemStack stack = farmer.getInventory().getStack(slot);
            if (stack != null && stack.getItem().getId().equals(toolId)) {
                return (Tool) stack.getItem();
            }
        }
        throw new IllegalStateException("Missing tool: " + toolId);
    }

    public void notifyPlayer(String message) {
        if (message != null && !message.isEmpty()) {
            messages.add(message);
        }
    }

    public boolean hasMessages() {
        return !messages.isEmpty();
    }

    /** Returns the next message for the screen, or null. */
    public String pollMessage() {
        return messages.poll();
    }

    public FarmMap getMap() {
        return map;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public GameClock getClock() {
        return clock;
    }

    public Calendar getCalendar() {
        return calendar;
    }

    public ShippingBin getShippingBin() {
        return shippingBin;
    }

    public Progress getProgress() {
        return progress;
    }

    public Random getRandom() {
        return random;
    }

    public FarmLevel getLevel() {
        return level;
    }

    public void setLevel(FarmLevel level) {
        this.level = level;
    }
}
