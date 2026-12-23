package farm.system;

import farm.crop.Crop;
import farm.item.ItemStack;
import farm.world.FarmMap;
import farm.world.Farmer;
import farm.world.GameWorld;
import farm.world.SoilState;
import farm.world.Tile;

import java.util.ArrayList;
import java.util.List;

/** Everything that happens between going to sleep and waking up, in order. */
public class NewDayRoutine {
    private static final int MAX_FAINT_COST = 1000;
    private static final int CROPS_THAT_ATTRACT_CROWS = 6;
    private static final int CROW_CHANCE_PERCENT = 50;
    private static final int NEW_DEBRIS_TRIES = 4;

    private final GameWorld world;
    private final FarmMap map;

    public NewDayRoutine(GameWorld world) {
        this.world = world;
        this.map = world.getMap();
    }

    public DayReport run(boolean fainted) {
        DayReport report = sellShippedItems();
        if (fainted) {
            payForFainting(report);
        }
        growCrops(report);
        sendCrow(report);
        if (world.getCalendar().nextDay()) {
            startSeason(report);
        }
        waterFarmForMorning(report);
        for (int i = 0; i < NEW_DEBRIS_TRIES; i++) {
            map.growDebris(world.getRandom(), FarmMap.START_ROW, FarmMap.START_COL);
        }
        if (world.getFarmer().isExhausted()) {
            report.addNews("You worked too hard yesterday and wake up tired.");
        }
        world.getFarmer().wakeUp(fainted);
        world.getClock().startNewDay();
        return report;
    }

    private DayReport sellShippedItems() {
        int total = world.getShippingBin().getTotalValue();
        List<ItemStack> sold = world.getShippingBin().empty();
        for (ItemStack stack : sold) {
            Stat stat = stack.getItem().getShippingStat();
            if (stat != null) {
                world.getProgress().add(stat, stack.getQuantity());
            }
        }
        world.getFarmer().earnGold(total);
        return new DayReport(sold, total);
    }

    private void payForFainting(DayReport report) {
        Farmer farmer = world.getFarmer();
        int cost = Math.min(MAX_FAINT_COST, farmer.getGold() / 10);
        farmer.spendGold(cost);
        report.addNews("You fainted at 2:00 AM. Being carried home cost " + cost + "g.");
    }

    private void growCrops(DayReport report) {
        int withered = 0;
        for (Tile tile : findCropTiles()) {
            Crop crop = tile.getCrop();
            boolean wasWithered = crop.isWithered();
            crop.onSunrise(tile.getSoil() == SoilState.WATERED);
            if (crop.isWithered() && !wasWithered) {
                withered++;
            }
        }
        if (withered > 0) {
            report.addNews(withered + " plant(s) withered from drought.");
        }
    }

    /** A crow may eat one crop that no scarecrow protects. */
    private void sendCrow(DayReport report) {
        List<Tile> unprotected = new ArrayList<>();
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                Crop crop = map.getTile(row, col).getCrop();
                if (crop != null && !crop.isWithered() && !isProtected(row, col)) {
                    unprotected.add(map.getTile(row, col));
                }
            }
        }
        if (unprotected.size() >= CROPS_THAT_ATTRACT_CROWS
                && world.getRandom().nextInt(100) < CROW_CHANCE_PERCENT) {
            Tile target = unprotected.get(world.getRandom().nextInt(unprotected.size()));
            report.addNews("A crow ate one " + target.getCrop().getType().getDisplayName()
                    + ". A scarecrow would stop it.");
            target.removeCrop();
        }
    }

    public boolean isProtected(int cropRow, int cropCol) {
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                Tile tile = map.getTile(row, col);
                if (tile.getPlacedObject() != null
                        && tile.getPlacedObject().protectsFromCrows(row, col, cropRow, cropCol)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void startSeason(DayReport report) {
        report.addNews(world.getCalendar().getSeason().getDisplayName() + " has started!");
        int withered = 0;
        for (Tile tile : findCropTiles()) {
            Crop crop = tile.getCrop();
            if (crop.getType().getSeason() != world.getCalendar().getSeason() && !crop.isWithered()) {
                crop.wither();
                withered++;
            }
        }
        if (withered > 0) {
            report.addNews(withered + " out-of-season plant(s) withered.");
        }
    }

    /** Dries yesterday's soil, then lets rain and sprinklers water it again. */
    private void waterFarmForMorning(DayReport report) {
        world.getCalendar().rollWeather(world.getRandom());
        boolean raining = world.getCalendar().isRaining();
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                map.getTile(row, col).dryOut();
                if (raining) {
                    map.getTile(row, col).water();
                }
            }
        }
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                if (map.getTile(row, col).getPlacedObject() != null) {
                    map.getTile(row, col).getPlacedObject().onMorning(world, row, col);
                }
            }
        }
        if (raining) {
            report.addNews("It is raining today, so your crops are already watered.");
        }
    }

    private List<Tile> findCropTiles() {
        List<Tile> found = new ArrayList<>();
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                if (map.getTile(row, col).getCrop() != null) {
                    found.add(map.getTile(row, col));
                }
            }
        }
        return found;
    }
}
