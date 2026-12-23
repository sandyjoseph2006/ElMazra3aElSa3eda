package farm.system;

import farm.crop.Crop;
import farm.crop.CropType;
import farm.crop.Season;
import farm.item.Inventory;
import farm.item.Item;
import farm.item.ItemCatalog;
import farm.item.ItemStack;
import farm.item.Placeable;
import farm.tool.Axe;
import farm.tool.Hoe;
import farm.tool.Pickaxe;
import farm.tool.Tool;
import farm.tool.ToolTier;
import farm.tool.WateringCan;
import farm.world.FarmMap;
import farm.world.Farmer;
import farm.world.GameWorld;
import farm.world.Obstacle;
import farm.world.ObstacleType;
import farm.world.SoilState;
import farm.world.Tile;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Properties;
import java.util.Random;

/** Writes the whole farm to a text file and reads it back. */
public class SaveManager {
    private static final String NONE = "-";

    private final Path file;

    public SaveManager(Path file) {
        this.file = file;
    }

    public boolean exists() {
        return Files.exists(file);
    }

    /** Saves to a temporary file first, so a crash can't destroy the old save. */
    public void save(GameWorld world) throws IOException {
        Properties data = new Properties();
        writeFarmer(world, data);
        writeTime(world, data);
        writeProgress(world, data);
        writeInventory(world.getFarmer().getInventory(), data);
        writeShippingBin(world.getShippingBin(), data);
        writeTiles(world.getMap(), data);
        Path folder = file.toAbsolutePath().getParent();
        Files.createDirectories(folder);
        Path temporary = folder.resolve(file.getFileName() + ".tmp");
        try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
            data.store(writer, "El Mazra3a El Sa3eda save file");
        }
        Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
    }

    public GameWorld load() throws IOException {
        Properties data = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            data.load(reader);
        }
        try {
            GameWorld world = new GameWorld(read(data, "farmer.name"), readInt(data, "farmer.gold"), new Random());
            readFarmer(world.getFarmer(), data);
            readTime(world, data);
            readProgress(world, data);
            readInventory(world.getFarmer().getInventory(), data);
            readShippingBin(world.getShippingBin(), data);
            readTiles(world.getMap(), data);
            return world;
        } catch (IllegalArgumentException | IndexOutOfBoundsException | ClassCastException e) {
            throw new IOException("The save file is damaged.", e);
        }
    }

    private void writeFarmer(GameWorld world, Properties data) {
        Farmer farmer = world.getFarmer();
        data.setProperty("farmer.name", farmer.getName());
        data.setProperty("farmer.gold", String.valueOf(farmer.getGold()));
        data.setProperty("farmer.x", String.valueOf(farmer.getX()));
        data.setProperty("farmer.y", String.valueOf(farmer.getY()));
        data.setProperty("farmer.energy", String.valueOf(farmer.getEnergy()));
        data.setProperty("farmer.exhausted", String.valueOf(farmer.isExhausted()));
        data.setProperty("farmer.xp", String.valueOf(farmer.getFarmingXp()));
    }

    private void readFarmer(Farmer farmer, Properties data) {
        farmer.restore(Double.parseDouble(read(data, "farmer.x")), Double.parseDouble(read(data, "farmer.y")),
                readInt(data, "farmer.energy"), Boolean.parseBoolean(read(data, "farmer.exhausted")),
                readInt(data, "farmer.xp"));
    }

    private void writeTime(GameWorld world, Properties data) {
        Calendar calendar = world.getCalendar();
        data.setProperty("time.minutes", String.valueOf(world.getClock().getMinutes()));
        data.setProperty("time.day", String.valueOf(calendar.getDay()));
        data.setProperty("time.year", String.valueOf(calendar.getYear()));
        data.setProperty("time.season", calendar.getSeason().name());
        data.setProperty("time.raining", String.valueOf(calendar.isRaining()));
    }

    private void readTime(GameWorld world, Properties data) {
        world.getClock().setMinutes(Double.parseDouble(read(data, "time.minutes")));
        world.getCalendar().restore(readInt(data, "time.day"), readInt(data, "time.year"),
                Season.valueOf(read(data, "time.season")), Boolean.parseBoolean(read(data, "time.raining")));
    }

    private void writeProgress(GameWorld world, Properties data) {
        data.setProperty("level", world.getLevel().name());
        for (Stat stat : Stat.values()) {
            data.setProperty("stat." + stat.name(), String.valueOf(world.getProgress().getCount(stat)));
        }
        for (Objective objective : Objective.values()) {
            data.setProperty("goal." + objective.name(), String.valueOf(world.getProgress().isClaimed(objective)));
        }
    }

    private void readProgress(GameWorld world, Properties data) {
        world.setLevel(FarmLevel.valueOf(read(data, "level")));
        for (Stat stat : Stat.values()) {
            world.getProgress().add(stat, readInt(data, "stat." + stat.name()));
        }
        for (Objective objective : Objective.values()) {
            if (Boolean.parseBoolean(read(data, "goal." + objective.name()))) {
                world.getProgress().markClaimed(objective);
            }
        }
    }

    private void writeInventory(Inventory inventory, Properties data) {
        data.setProperty("inventory.selected", String.valueOf(inventory.getSelectedSlot()));
        for (int slot = 0; slot < Inventory.SIZE; slot++) {
            ItemStack stack = inventory.getStack(slot);
            if (stack != null) {
                data.setProperty("inventory." + slot, encodeStack(stack));
            }
        }
    }

    /** Tools are saved as id,tier,water and everything else as id,quantity. */
    private String encodeStack(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof Tool) {
            int water = item instanceof WateringCan ? ((WateringCan) item).getWater() : 0;
            return item.getId() + "," + ((Tool) item).getTier().name() + "," + water;
        }
        return item.getId() + "," + stack.getQuantity();
    }

    private void readInventory(Inventory inventory, Properties data) {
        inventory.select(readInt(data, "inventory.selected"));
        for (int slot = 0; slot < Inventory.SIZE; slot++) {
            String text = data.getProperty("inventory." + slot);
            if (text != null) {
                inventory.setStack(slot, decodeStack(text));
            }
        }
    }

    private ItemStack decodeStack(String text) {
        String[] parts = text.split(",");
        Tool tool = createTool(parts[0]);
        if (tool == null) {
            return new ItemStack(ItemCatalog.get(parts[0]), Integer.parseInt(parts[1]));
        }
        tool.setTier(ToolTier.valueOf(parts[1]));
        if (tool instanceof WateringCan) {
            ((WateringCan) tool).setWater(Integer.parseInt(parts[2]));
        }
        return new ItemStack(tool, 1);
    }

    private Tool createTool(String id) {
        switch (id) {
            case Hoe.ID:
                return new Hoe();
            case WateringCan.ID:
                return new WateringCan();
            case Axe.ID:
                return new Axe();
            case Pickaxe.ID:
                return new Pickaxe();
            default:
                return null;
        }
    }

    private void writeShippingBin(ShippingBin bin, Properties data) {
        List<ItemStack> contents = bin.getContents();
        data.setProperty("bin.size", String.valueOf(contents.size()));
        for (int i = 0; i < contents.size(); i++) {
            data.setProperty("bin." + i, encodeStack(contents.get(i)));
        }
    }

    private void readShippingBin(ShippingBin bin, Properties data) {
        for (int i = 0; i < readInt(data, "bin.size"); i++) {
            ItemStack stack = decodeStack(read(data, "bin." + i));
            bin.put(stack.getItem(), stack.getQuantity());
        }
    }

    /** Each tile is one line: soil;obstacle,health;crop,growth,dry,withered;object */
    private void writeTiles(FarmMap map, Properties data) {
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                data.setProperty("tile." + row + "." + col, encodeTile(map.getTile(row, col)));
            }
        }
    }

    private String encodeTile(Tile tile) {
        Obstacle obstacle = tile.getObstacle();
        Crop crop = tile.getCrop();
        Placeable object = tile.getPlacedObject();
        String obstacleText = obstacle == null ? NONE : obstacle.getType().name() + "," + obstacle.getHealth();
        String cropText = crop == null ? NONE : crop.getType().name() + "," + crop.getGrowthDays() + ","
                + crop.getDryDays() + "," + crop.isWithered();
        String objectText = object == null ? NONE : object.getId();
        return String.join(";", tile.getSoil().name(), obstacleText, cropText, objectText);
    }

    private void readTiles(FarmMap map, Properties data) {
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                decodeTile(map.getTile(row, col), read(data, "tile." + row + "." + col).split(";"));
            }
        }
    }

    private void decodeTile(Tile tile, String[] parts) {
        tile.setSoil(SoilState.valueOf(parts[0]));
        tile.setObstacle(null);
        if (!parts[1].equals(NONE)) {
            String[] obstacle = parts[1].split(",");
            tile.setObstacle(new Obstacle(ObstacleType.valueOf(obstacle[0]), Integer.parseInt(obstacle[1])));
        }
        if (!parts[2].equals(NONE)) {
            String[] saved = parts[2].split(",");
            Crop crop = CropType.valueOf(saved[0]).createCrop();
            crop.restore(Integer.parseInt(saved[1]), Integer.parseInt(saved[2]), Boolean.parseBoolean(saved[3]));
            tile.plant(crop);
        }
        if (!parts[3].equals(NONE)) {
            tile.setPlacedObject((Placeable) ItemCatalog.get(parts[3]));
        }
    }

    private String read(Properties data, String key) {
        String value = data.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing value: " + key);
        }
        return value;
    }

    private int readInt(Properties data, String key) {
        return Integer.parseInt(read(data, key));
    }
}
