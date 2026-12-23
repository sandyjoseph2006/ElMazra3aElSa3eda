package farm.world;

import farm.crop.Crop;
import farm.crop.CropType;
import farm.item.Inventory;
import farm.item.ItemCatalog;
import farm.system.FarmLevel;
import farm.system.Stat;
import farm.tool.Axe;
import farm.tool.Hoe;
import farm.tool.Pickaxe;
import farm.tool.WateringCan;

import java.util.Random;

/** Creates new farms: a normal one, and a rich one for showing every feature quickly. */
public final class WorldFactory {
    private static final int STARTING_GOLD = 500;
    private static final int DEMO_GOLD = 30000;

    private WorldFactory() {
    }

    public static GameWorld createNewFarm(String farmerName, Random random) {
        GameWorld world = new GameWorld(farmerName, STARTING_GOLD, random);
        addStartingItems(world);
        world.getMap().scatterStartingDebris(random);
        return world;
    }

    public static GameWorld createDemoFarm(Random random) {
        GameWorld world = new GameWorld("Demo", DEMO_GOLD, random);
        addStartingItems(world);
        world.getMap().scatterStartingDebris(random);
        world.setLevel(FarmLevel.HOUSE);
        Inventory inventory = world.getFarmer().getInventory();
        for (String id : new String[]{ItemCatalog.COPPER_BAR, ItemCatalog.STEEL_BAR}) {
            inventory.add(ItemCatalog.get(id), 20);
        }
        inventory.add(ItemCatalog.get(ItemCatalog.WOOD), 200);
        inventory.add(ItemCatalog.get(ItemCatalog.STONE), 100);
        inventory.add(ItemCatalog.get(ItemCatalog.COAL), 20);
        inventory.add(ItemCatalog.produceOf(CropType.STRAWBERRY), 20);
        world.getProgress().add(Stat.DEBRIS_CLEARED, 15);
        world.getProgress().add(Stat.CROPS_SHIPPED, 40);
        world.getProgress().add(Stat.TOOLS_UPGRADED, 1);
        plantDemoCrops(world);
        return world;
    }

    private static void addStartingItems(GameWorld world) {
        Inventory inventory = world.getFarmer().getInventory();
        inventory.add(new Hoe(), 1);
        inventory.add(new WateringCan(), 1);
        inventory.add(new Axe(), 1);
        inventory.add(new Pickaxe(), 1);
        inventory.add(ItemCatalog.seedOf(CropType.PARSNIP), 10);
    }

    /** One row per spring crop, showing every growth stage from 0 to 4. */
    private static void plantDemoCrops(GameWorld world) {
        CropType[] types = {CropType.PARSNIP, CropType.CAULIFLOWER, CropType.STRAWBERRY};
        for (int i = 0; i < types.length; i++) {
            for (int stage = 0; stage <= Crop.FINAL_STAGE; stage++) {
                Tile tile = world.getMap().getTile(4 + i, 12 + stage);
                tile.till();
                Crop crop = types[i].createCrop();
                crop.restore(types[i].getGrowthDays() * stage / Crop.FINAL_STAGE, 0, false);
                tile.plant(crop);
            }
        }
    }
}
