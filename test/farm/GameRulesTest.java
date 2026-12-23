package farm;

import farm.crop.Crop;
import farm.crop.CropType;
import farm.crop.Season;
import farm.item.Inventory;
import farm.item.ItemCatalog;
import farm.item.ItemStack;
import farm.item.Scarecrow;
import farm.system.Blacksmith;
import farm.system.DayReport;
import farm.system.FarmLevel;
import farm.system.FishingGame;
import farm.system.GameClock;
import farm.system.RecipeBook;
import farm.system.SaveManager;
import farm.system.Stat;
import farm.tool.Axe;
import farm.tool.Hoe;
import farm.tool.Pickaxe;
import farm.tool.ToolTier;
import farm.tool.WateringCan;
import farm.world.Direction;
import farm.world.FarmMap;
import farm.world.GameWorld;
import farm.world.Obstacle;
import farm.world.ObstacleType;
import farm.world.SoilState;
import farm.world.Tile;
import farm.world.WorldFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/** Checks the rules of the project brief without opening the game. Run main() to see the results. */
public class GameRulesTest {
    private static int passed;
    private static int failed;

    public static void main(String[] args) throws IOException {
        testClock();
        testSoilAndEnergy();
        testExhaustionAndFainting();
        testCropGrowth();
        testRegrowingCrop();
        testDroughtAndSeasons();
        testToolAreas();
        testHardwoodNeedsSteelAxe();
        testWateringCanIsFinite();
        testShippingLedger();
        testBlacksmith();
        testScarecrow();
        testSprinklersAndRain();
        testInventory();
        testLevelsAndJuice();
        testFishing();
        testWalking();
        testSaveAndLoad();
        System.out.println(passed + " checks passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, Object expected, Object actual) {
        if (expected.equals(actual)) {
            passed++;
        } else {
            failed++;
            System.out.println("FAILED: " + name + " - expected " + expected + " but was " + actual);
        }
    }

    /** A farm with no debris, so each test controls everything. */
    private static GameWorld createEmptyFarm() {
        GameWorld world = WorldFactory.createNewFarm("Test", new Random(1));
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                world.getMap().getTile(row, col).setObstacle(null);
            }
        }
        return world;
    }

    private static Crop plant(GameWorld world, CropType type, int row, int col) {
        Tile tile = world.getMap().getTile(row, col);
        tile.setObstacle(null);
        tile.till();
        Crop crop = type.createCrop();
        tile.plant(crop);
        return crop;
    }

    private static void use(GameWorld world, String itemId, int row, int col) {
        Inventory inventory = world.getFarmer().getInventory();
        for (int slot = 0; slot < Inventory.HOTBAR_SIZE; slot++) {
            if (inventory.getStack(slot) != null && inventory.getStack(slot).getItem().getId().equals(itemId)) {
                inventory.select(slot);
            }
        }
        world.useSelectedItem(row, col);
    }

    private static void testClock() {
        GameClock clock = new GameClock();
        check("day starts at 6", "6:00 AM", clock.getDisplayTime());
        clock.update(60, 1);
        check("60 real seconds is one hour", "7:00 AM", clock.getDisplayTime());
        clock.update(18 * 60, 1);
        check("1 AM", "1:00 AM", clock.getDisplayTime());
        check("not bedtime yet", false, clock.isPastBedtime());
        clock.update(60, 1);
        check("bedtime at 2 AM", true, clock.isPastBedtime());
    }

    private static void testSoilAndEnergy() {
        GameWorld world = createEmptyFarm();
        Tile tile = world.getMap().getTile(5, 5);
        use(world, CropType.PARSNIP.getSeedId(), 5, 5);
        check("can't plant on grass", true, tile.getCrop() == null);
        use(world, Hoe.ID, 5, 5);
        check("hoe tills", SoilState.TILLED, tile.getSoil());
        check("tool costs 2 energy", 98, world.getFarmer().getEnergy());
        use(world, CropType.PARSNIP.getSeedId(), 5, 5);
        check("seed is planted", CropType.PARSNIP, tile.getCrop().getType());
        check("seed is used up", 9, world.getFarmer().getInventory().count(CropType.PARSNIP.getSeedId()));
        use(world, WateringCan.ID, 5, 5);
        check("can waters", SoilState.WATERED, tile.getSoil());
        use(world, WateringCan.ID, 5, 5);
        check("a failed action is free", 96, world.getFarmer().getEnergy());
    }

    private static void testExhaustionAndFainting() {
        GameWorld world = createEmptyFarm();
        world.getFarmer().spendEnergy(100);
        check("no penalty at exactly zero", false, world.getFarmer().isExhausted());
        world.getFarmer().spendEnergy(2);
        check("working at zero exhausts", true, world.getFarmer().isExhausted());
        world.endDay(false);
        check("tired the next morning", 50, world.getFarmer().getEnergy());
        world.endDay(false);
        check("sleep restores energy", 100, world.getFarmer().getEnergy());
        int gold = world.getFarmer().getGold();
        world.endDay(true);
        check("fainting costs a tenth of the gold", gold - gold / 10, world.getFarmer().getGold());
        check("fainting means half energy", 50, world.getFarmer().getEnergy());
    }

    private static void testCropGrowth() {
        for (CropType type : CropType.values()) {
            Crop crop = type.createCrop();
            check(type + " starts at stage 0", 0, crop.getStage());
            for (int day = 1; day <= type.getGrowthDays(); day++) {
                check(type + " not ripe early", false, crop.isMature());
                crop.onSunrise(true);
            }
            check(type + " ripe on time", true, crop.isMature());
        }
        Crop dry = CropType.PARSNIP.createCrop();
        dry.onSunrise(false);
        check("dry crops don't grow", 0, dry.getGrowthDays());
    }

    private static void testRegrowingCrop() {
        GameWorld world = createEmptyFarm();
        Crop berry = plant(world, CropType.STRAWBERRY, 5, 5);
        berry.restore(8, 0, false);
        check("strawberry harvested", true, world.harvest(5, 5));
        check("plant stays", true, world.getMap().getTile(5, 5).getCrop() == berry);
        for (int day = 0; day < 4; day++) {
            check("not ripe yet", false, berry.isMature());
            berry.onSunrise(true);
        }
        check("ripe again after 4 days", true, berry.isMature());
        plant(world, CropType.PARSNIP, 5, 6).restore(4, 0, false);
        world.harvest(5, 6);
        check("parsnip is removed", true, world.getMap().getTile(5, 6).getCrop() == null);
    }

    private static void testDroughtAndSeasons() {
        Crop crop = CropType.PARSNIP.createCrop();
        crop.onSunrise(false);
        crop.onSunrise(false);
        check("two dry days are survivable", false, crop.isWithered());
        crop.onSunrise(false);
        check("three dry days wither", true, crop.isWithered());
        GameWorld world = createEmptyFarm();
        Crop spring = plant(world, CropType.CAULIFLOWER, 5, 5);
        spring.restore(12, 0, false);
        for (int day = 0; day < 14; day++) {
            world.endDay(false);
        }
        check("season changes after 14 days", Season.SUMMER, world.getCalendar().getSeason());
        check("day restarts", 1, world.getCalendar().getDay());
        check("spring crop withers in summer", true, spring.isWithered());
    }

    private static int countTilled(GameWorld world) {
        int count = 0;
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                if (world.getMap().getTile(row, col).getSoil() != SoilState.UNTILLED) {
                    count++;
                }
            }
        }
        return count;
    }

    private static void testToolAreas() {
        for (Direction direction : Direction.values()) {
            int expected = 1;
            for (ToolTier tier : ToolTier.values()) {
                GameWorld world = createEmptyFarm();
                world.getFarmer().setDirection(direction);
                world.findTool(Hoe.ID).setTier(tier);
                use(world, Hoe.ID, 6, 8);
                check(tier + " hoe area facing " + direction, expected, countTilled(world));
                expected *= 3;
            }
        }
    }

    private static void testHardwoodNeedsSteelAxe() {
        GameWorld world = createEmptyFarm();
        Tile tile = world.getMap().getTile(10, 5);
        tile.setObstacle(new Obstacle(ObstacleType.HARDWOOD_STUMP));
        world.findTool(Axe.ID).setTier(ToolTier.COPPER);
        use(world, Axe.ID, 10, 5);
        check("copper axe can't break hardwood", 3, tile.getObstacle().getHealth());
        world.findTool(Axe.ID).setTier(ToolTier.STEEL);
        use(world, Axe.ID, 10, 5);
        check("steel axe breaks hardwood", true, tile.getObstacle() == null);
        check("gate is open", true, world.getMap().isWalkable(10, 5));
        world.getMap().getTile(5, 5).setObstacle(new Obstacle(ObstacleType.STONE));
        use(world, Axe.ID, 5, 5);
        check("axe can't break stone", true, world.getMap().getTile(5, 5).getObstacle() != null);
        use(world, Pickaxe.ID, 5, 5);
        use(world, Pickaxe.ID, 5, 5);
        check("pickaxe breaks stone in 2 hits", true, world.getMap().getTile(5, 5).getObstacle() == null);
        check("stone gives stone", 3, world.getFarmer().getInventory().count(ItemCatalog.STONE));
    }

    private static void testWateringCanIsFinite() {
        GameWorld world = createEmptyFarm();
        WateringCan can = (WateringCan) world.findTool(WateringCan.ID);
        for (int col = 0; col < 18; col++) {
            world.getMap().getTile(5, col).till();
            world.getMap().getTile(6, col).till();
        }
        for (int i = 0; i < 25; i++) {
            use(world, WateringCan.ID, 5 + i / 18, i % 18);
        }
        check("can is empty after 20 tiles", 0, can.getWater());
        check("tile 21 stays dry", SoilState.TILLED, world.getMap().getTile(6, 2).getSoil());
        use(world, WateringCan.ID, 5, 22);
        check("river refills the can", 20, can.getWater());
    }

    private static void testShippingLedger() {
        GameWorld world = createEmptyFarm();
        Inventory inventory = world.getFarmer().getInventory();
        inventory.add(ItemCatalog.produceOf(CropType.PARSNIP), 3);
        inventory.add(ItemCatalog.produceOf(CropType.CAULIFLOWER), 2);
        world.getShippingBin().deposit(inventory, ItemCatalog.produceOf(CropType.PARSNIP), 3);
        world.getShippingBin().deposit(inventory, ItemCatalog.produceOf(CropType.CAULIFLOWER), 2);
        check("no gold before sleeping", 500, world.getFarmer().getGold());
        DayReport report = world.endDay(false);
        check("ledger total", 3 * 35 + 2 * 175, report.getTotalEarnings());
        check("ledger has two lines", 2, report.getSoldItems().size());
        check("gold is paid", 500 + 455, world.getFarmer().getGold());
        check("bin is empty", 0, world.getShippingBin().getContents().size());
        check("crops counted for goals", 5, world.getProgress().getCount(Stat.CROPS_SHIPPED));
    }

    private static void testBlacksmith() {
        GameWorld world = createEmptyFarm();
        Blacksmith blacksmith = new Blacksmith();
        Inventory inventory = world.getFarmer().getInventory();
        world.getFarmer().earnGold(9500);
        inventory.add(ItemCatalog.get(ItemCatalog.COPPER_BAR), 5);
        inventory.add(ItemCatalog.get(ItemCatalog.STEEL_BAR), 5);
        check("copper is locked at level 1", false, blacksmith.upgrade(world, world.findTool(Axe.ID)));
        world.setLevel(FarmLevel.HOUSE);
        check("copper upgrade works", true, blacksmith.upgrade(world, world.findTool(Axe.ID)));
        check("copper bars are used", 0, inventory.count(ItemCatalog.COPPER_BAR));
        check("steel upgrade works", true, blacksmith.upgrade(world, world.findTool(Axe.ID)));
        check("2000g and 5000g were paid", 3000, world.getFarmer().getGold());
        check("name shows the tier", "Steel Axe", world.findTool(Axe.ID).getName());
    }

    private static void testScarecrow() {
        Scarecrow scarecrow = new Scarecrow();
        int protectedTiles = 0;
        for (int row = 0; row < 30; row++) {
            for (int col = 0; col < 30; col++) {
                protectedTiles += scarecrow.protectsFromCrows(15, 15, row, col) ? 1 : 0;
            }
        }
        check("scarecrow covers 8x8", 64, protectedTiles);
        check("crows eat unprotected crops", true, countCropsAfterNights(false) < 9);
        check("protected crops are safe", 9, countCropsAfterNights(true));
    }

    private static int countCropsAfterNights(boolean withScarecrow) {
        GameWorld world = createEmptyFarm();
        for (int i = 0; i < 9; i++) {
            plant(world, CropType.CAULIFLOWER, 5 + i / 3, 5 + i % 3).restore(12, 0, false);
        }
        if (withScarecrow) {
            world.getMap().getTile(8, 6).setObstacle(null);
            world.getMap().getTile(8, 6).setPlacedObject(new Scarecrow());
        }
        for (int night = 0; night < 10; night++) {
            world.endDay(false);
        }
        int count = 0;
        for (int i = 0; i < 9; i++) {
            count += world.getMap().getTile(5 + i / 3, 5 + i % 3).getCrop() != null ? 1 : 0;
        }
        return count;
    }

    private static void testSprinklersAndRain() {
        check("sprinkler waters 4", 4, countWateredBy(ItemCatalog.SPRINKLER));
        check("quality sprinkler waters 8", 8, countWateredBy(ItemCatalog.QUALITY_SPRINKLER));
        GameWorld world = createEmptyFarm();
        world.getMap().getTile(5, 5).till();
        for (int day = 0; day < 40; day++) {
            world.endDay(false);
            SoilState expected = world.getCalendar().isRaining() ? SoilState.WATERED : SoilState.TILLED;
            check("rain waters the soil", expected, world.getMap().getTile(5, 5).getSoil());
        }
    }

    private static int countWateredBy(String sprinklerId) {
        GameWorld world = createEmptyFarm();
        for (int row = 5; row <= 7; row++) {
            for (int col = 5; col <= 7; col++) {
                world.getMap().getTile(row, col).till();
            }
        }
        ((farm.item.Placeable) ItemCatalog.get(sprinklerId)).onMorning(world, 6, 6);
        int watered = 0;
        for (int row = 5; row <= 7; row++) {
            for (int col = 5; col <= 7; col++) {
                boolean isCentre = row == 6 && col == 6;
                watered += !isCentre && world.getMap().getTile(row, col).getSoil() == SoilState.WATERED ? 1 : 0;
            }
        }
        return watered;
    }

    private static void testInventory() {
        Inventory inventory = new Inventory();
        inventory.add(ItemCatalog.get(ItemCatalog.WOOD), 5);
        inventory.add(ItemCatalog.get(ItemCatalog.WOOD), 5);
        check("same items stack", 10, inventory.getStack(0).getQuantity());
        check("can't remove too many", false, inventory.remove(ItemCatalog.WOOD, 11));
        inventory.swap(0, 7);
        check("swap moves the stack", 10, inventory.getStack(7).getQuantity());
        for (int slot = 0; slot < Inventory.SIZE; slot++) {
            inventory.setStack(slot, new ItemStack(new Hoe(), 1));
        }
        check("full inventory refuses items", false, inventory.add(ItemCatalog.get(ItemCatalog.WOOD), 1));
    }

    private static void testLevelsAndJuice() {
        GameWorld world = createEmptyFarm();
        world.getFarmer().earnGold(20000);
        check("goals come before the upgrade", false, world.upgradeHome());
        for (Stat stat : Stat.values()) {
            if (stat != Stat.JUICES_SHIPPED) {
                world.getProgress().add(stat, 50);
            }
        }
        check("cottage", true, world.upgradeHome());
        check("house", true, world.upgradeHome());
        check("villa", true, world.upgradeHome());
        check("no level 5", false, world.upgradeHome());
        check("not won yet", false, world.isGameWon());
        Inventory inventory = world.getFarmer().getInventory();
        inventory.add(ItemCatalog.produceOf(CropType.STRAWBERRY), 16);
        for (int i = 0; i < 8; i++) {
            RecipeBook.getKitchenRecipes().get(0).make(inventory);
        }
        check("8 juices made", 8, inventory.count("juice_strawberry"));
        world.getShippingBin().deposit(inventory, ItemCatalog.get("juice_strawberry"), 8);
        world.endDay(false);
        check("game is won", true, world.isGameWon());
    }

    /** A simple player that lifts the bar whenever the fish is above it should usually win. */
    private static void testFishing() {
        int caught = 0;
        int caughtWithoutPlaying = 0;
        for (int seed = 0; seed < 100; seed++) {
            FishingGame played = new FishingGame(new Random(seed));
            FishingGame ignored = new FishingGame(new Random(seed));
            for (int frame = 0; frame < 6000; frame++) {
                played.update(0.016, played.getFishPosition() > played.getBarPosition() + FishingGame.BAR_SIZE / 2);
                ignored.update(0.016, false);
            }
            check("fishing ends", true, played.isFinished());
            caught += played.isCaught() ? 1 : 0;
            caughtWithoutPlaying += ignored.isCaught() ? 1 : 0;
        }
        System.out.println("Fishing: simple player catches " + caught + "%, doing nothing catches "
                + caughtWithoutPlaying + "%");
        check("fishing is winnable", true, caught >= 50);
        check("fishing needs playing", true, caughtWithoutPlaying <= 20);
    }

    /** Walks randomly for a long time and checks the farmer never enters a blocked tile. */
    private static void testWalking() {
        GameWorld world = WorldFactory.createNewFarm("Test", new Random(3));
        Random random = new Random(5);
        boolean stayedOnGround = true;
        for (int i = 0; i < 5000; i++) {
            int xStep = random.nextInt(3) - 1;
            int yStep = random.nextInt(3) - 1;
            for (int frame = 0; frame < 20; frame++) {
                world.getFarmer().move(world.getMap(), xStep, yStep, 0.016, 1);
            }
            stayedOnGround &= world.getMap().isWalkable(world.getFarmer().getRow(), world.getFarmer().getCol());
        }
        check("farmer never walks through things", true, stayedOnGround);
    }

    private static void testSaveAndLoad() throws IOException {
        Path folder = Files.createTempDirectory("farm-test");
        SaveManager saveManager = new SaveManager(folder.resolve("a.txt"));
        SaveManager secondSave = new SaveManager(folder.resolve("b.txt"));
        GameWorld world = WorldFactory.createDemoFarm(new Random(2));
        world.getMap().getTile(8, 16).setObstacle(null);
        world.getMap().getTile(8, 16).setPlacedObject(new Scarecrow());
        world.findTool(WateringCan.ID).upgrade();
        ((WateringCan) world.findTool(WateringCan.ID)).setWater(7);
        world.getShippingBin().put(ItemCatalog.get(ItemCatalog.TILAPIA), 3);
        world.getFarmer().spendEnergy(31);
        world.getClock().update(333, 1);
        saveManager.save(world);
        GameWorld loaded = saveManager.load();
        secondSave.save(loaded);
        check("saving a loaded farm gives the same file", readWithoutDate(folder.resolve("a.txt")),
                readWithoutDate(folder.resolve("b.txt")));
        check("water is saved", 7, ((WateringCan) loaded.findTool(WateringCan.ID)).getWater());
        check("energy is saved", 69, loaded.getFarmer().getEnergy());
        Files.writeString(folder.resolve("a.txt"), "farmer.name=Broken");
        boolean refused = false;
        try {
            saveManager.load();
        } catch (IOException e) {
            refused = true;
        }
        check("a damaged file is refused politely", true, refused);
    }

    private static String readWithoutDate(Path file) throws IOException {
        return Files.readString(file).lines().filter(line -> !line.startsWith("#")).sorted()
                .reduce("", (all, line) -> all + line + "\n");
    }
}
