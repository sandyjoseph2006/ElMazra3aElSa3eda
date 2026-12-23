package farm.ui;

import farm.crop.Crop;
import farm.system.DayReport;
import farm.system.RecipeBook;
import farm.system.SaveManager;
import farm.tool.Tool;
import farm.world.Building;
import farm.world.Direction;
import farm.world.FarmMap;
import farm.world.Farmer;
import farm.world.GameWorld;
import farm.world.Terrain;
import farm.world.Tile;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Shape;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/** The main screen: turns input into actions on the world and draws the farm. */
public class FarmScreen extends Screen {
    private static final double FAST_FORWARD = 30;
    private static final double MESSAGE_SECONDS = 2.6;
    private static final double SHORT_MESSAGE_SECONDS = 1.3;
    private static final double SWING_SECONDS = 0.25;

    private final GameWorld world;
    private final SaveManager saveManager;
    private final SlotDragger dragger;
    private final Set<Integer> heldKeys = new HashSet<>();
    private final GroundCache ground = new GroundCache();
    private Overlay overlay;
    private Point mouse = new Point();
    private String message = "";
    private double messageTimeLeft;
    private double swingTimeLeft;
    private double time;
    private boolean winShown;

    public FarmScreen(GameWorld world, SaveManager saveManager) {
        this.world = world;
        this.saveManager = saveManager;
        this.dragger = new SlotDragger(world.getFarmer().getInventory());
        this.winShown = world.isGameWon();
    }

    // ---------------------------------------------------------------- updating

    @Override
    public void update(double seconds) {
        time += seconds;
        updateMessage(seconds);
        swingTimeLeft = Math.max(0, swingTimeLeft - seconds);
        if (overlay != null) {
            overlay.update(seconds);
            return;
        }
        if (world.isGameWon() && !winShown) {
            winShown = true;
            openOverlay(new WinOverlay(this));
            return;
        }
        moveFarmer(seconds);
        world.getClock().update(seconds, heldKeys.contains(KeyEvent.VK_F) ? FAST_FORWARD : 1);
        if (world.getClock().isPastBedtime()) {
            endDay(true);
        }
    }

    private void updateMessage(double seconds) {
        messageTimeLeft -= seconds;
        boolean isNextWaiting = world.hasMessages() && messageTimeLeft < MESSAGE_SECONDS - SHORT_MESSAGE_SECONDS;
        if (messageTimeLeft <= 0 || isNextWaiting) {
            message = world.pollMessage();
            messageTimeLeft = message == null ? 0 : MESSAGE_SECONDS;
        }
    }

    private void moveFarmer(double seconds) {
        int xStep = getStep(KeyEvent.VK_D, KeyEvent.VK_RIGHT) - getStep(KeyEvent.VK_A, KeyEvent.VK_LEFT);
        int yStep = getStep(KeyEvent.VK_S, KeyEvent.VK_DOWN) - getStep(KeyEvent.VK_W, KeyEvent.VK_UP);
        world.getFarmer().move(world.getMap(), xStep, yStep, seconds, world.getLevel().getVehicleSpeed());
    }

    private int getStep(int key, int otherKey) {
        return heldKeys.contains(key) || heldKeys.contains(otherKey) ? 1 : 0;
    }

    public void endDay(boolean fainted) {
        DayReport report = world.endDay(fainted);
        save(false);
        openOverlay(new DayReportOverlay(this, report));
    }

    public void save(boolean showMessage) {
        try {
            saveManager.save(world);
            if (showMessage) {
                world.notifyPlayer("Farm saved.");
            }
        } catch (IOException e) {
            world.notifyPlayer("Could not save the farm: " + e.getMessage());
        }
    }

    @Override
    public void onClose() {
        save(false);
    }

    public void openOverlay(Overlay newOverlay) {
        overlay = newOverlay;
    }

    public void closeOverlay() {
        overlay = null;
    }

    public void openWorkbench() {
        openOverlay(new RecipeOverlay(this, "Workbench", RecipeBook.getWorkbenchRecipes()));
    }

    public GameWorld getWorld() {
        return world;
    }

    // ---------------------------------------------------------------- input

    @Override
    public void keyPressed(KeyEvent event) {
        int key = event.getKeyCode();
        boolean isRepeat = !heldKeys.add(key);
        if (isRepeat) {
            return;
        }
        if (overlay != null) {
            overlay.keyPressed(event);
            return;
        }
        if (key >= KeyEvent.VK_0 && key <= KeyEvent.VK_9) {
            world.getFarmer().getInventory().select((key - KeyEvent.VK_0 + 9) % 10);
            return;
        }
        Farmer farmer = world.getFarmer();
        switch (key) {
            case KeyEvent.VK_SPACE:
                useItem(farmer.getFacingRow(), farmer.getFacingCol());
                break;
            case KeyEvent.VK_E:
                interact();
                break;
            case KeyEvent.VK_Q:
                world.eatSelectedFood();
                break;
            case KeyEvent.VK_V:
                farmer.setRiding(!farmer.isRiding());
                break;
            case KeyEvent.VK_I:
                openOverlay(new InventoryOverlay(this));
                break;
            case KeyEvent.VK_C:
                openWorkbench();
                break;
            case KeyEvent.VK_G:
                openOverlay(new GoalsOverlay(this));
                break;
            case KeyEvent.VK_H:
                openOverlay(new HelpOverlay(this));
                break;
            default:
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent event) {
        heldKeys.remove(event.getKeyCode());
        if (overlay != null) {
            overlay.keyReleased(event);
        }
    }

    @Override
    public void releaseAllKeys() {
        heldKeys.clear();
        if (overlay != null) {
            overlay.releaseAllKeys();
        }
    }

    @Override
    public void mousePressed(Point point) {
        if (overlay != null) {
            overlay.mousePressed(point);
            return;
        }
        int slot = HudPainter.findSlot(point);
        if (slot >= 0) {
            world.getFarmer().getInventory().select(slot);
            dragger.start(slot);
        } else if (point.y >= UiStyle.MAP_TOP && point.y < UiStyle.MAP_BOTTOM) {
            clickTile((point.y - UiStyle.MAP_TOP) / UiStyle.TILE, point.x / UiStyle.TILE);
        }
    }

    /** Clicking a tile next to the farmer targets it. A tile further away only turns the farmer. */
    private void clickTile(int row, int col) {
        Farmer farmer = world.getFarmer();
        int rowDistance = row - farmer.getRow();
        int colDistance = col - farmer.getCol();
        if (Math.abs(colDistance) > Math.abs(rowDistance)) {
            farmer.setDirection(colDistance < 0 ? Direction.LEFT : Direction.RIGHT);
        } else if (rowDistance != 0) {
            farmer.setDirection(rowDistance < 0 ? Direction.UP : Direction.DOWN);
        }
        boolean isNear = Math.abs(rowDistance) <= 1 && Math.abs(colDistance) <= 1;
        int targetRow = isNear ? row : farmer.getFacingRow();
        int targetCol = isNear ? col : farmer.getFacingCol();
        if (!world.getMap().isInside(targetRow, targetCol)) {
            return;
        }
        Building building = world.getMap().getBuildingAt(targetRow, targetCol);
        if (building != null) {
            enter(building);
        } else if (!world.harvest(targetRow, targetCol)) {
            useItem(targetRow, targetCol);
        }
    }

    @Override
    public void mouseReleased(Point point) {
        if (overlay != null) {
            overlay.mouseReleased(point);
        } else {
            dragger.drop(HudPainter.findSlot(point));
        }
    }

    @Override
    public void mouseMoved(Point point) {
        mouse = point;
        if (overlay != null) {
            overlay.mouseMoved(point);
        }
    }

    @Override
    public void mouseWheel(int steps) {
        if (overlay != null) {
            overlay.mouseWheel(steps);
        } else {
            int slot = world.getFarmer().getInventory().getSelectedSlot();
            world.getFarmer().getInventory().select(Math.floorMod(slot + steps, 10));
        }
    }

    private void useItem(int row, int col) {
        if (world.getFarmer().getInventory().getSelectedStack() != null) {
            swingTimeLeft = SWING_SECONDS;
            world.useSelectedItem(row, col);
        }
    }

    /** Uses the thing in front of the farmer, or the crop under the farmer's feet. */
    private void interact() {
        Farmer farmer = world.getFarmer();
        int row = farmer.getFacingRow();
        int col = farmer.getFacingCol();
        if (world.getMap().isInside(row, col)) {
            Building building = world.getMap().getBuildingAt(row, col);
            if (building != null) {
                enter(building);
                return;
            }
            if (world.harvest(row, col) || world.pickUpObject(row, col)) {
                return;
            }
            if (world.getMap().getTile(row, col).getTerrain() == Terrain.WATER) {
                startFishing();
                return;
            }
        }
        if (!world.harvest(farmer.getRow(), farmer.getCol())) {
            world.pickUpObject(farmer.getRow(), farmer.getCol());
        }
    }

    private void startFishing() {
        world.getFarmer().setRiding(false);
        world.getFarmer().spendEnergy(Tool.ENERGY_COST);
        openOverlay(new FishingOverlay(this));
    }

    private void enter(Building building) {
        switch (building.getType()) {
            case MARKET:
                openOverlay(new MarketOverlay(this));
                break;
            case BLACKSMITH:
                openOverlay(new BlacksmithOverlay(this));
                break;
            case SHIPPING_BIN:
                openOverlay(new ShippingOverlay(this));
                break;
            case HOME:
                openOverlay(new HomeOverlay(this));
                break;
        }
    }

    // ---------------------------------------------------------------- drawing

    @Override
    public void draw(Graphics2D g) {
        Shape fullArea = g.getClip();
        g.clipRect(0, UiStyle.MAP_TOP, UiStyle.WIDTH, UiStyle.MAP_BOTTOM - UiStyle.MAP_TOP);
        drawGround(g);
        drawTarget(g);
        drawObjects(g);
        SkyPainter.draw(g, world, time);
        g.setClip(fullArea);
        HudPainter.drawTopBar(g, world);
        HudPainter.drawHotbar(g, world, dragger);
        drawHint(g);
        dragger.draw(g, mouse);
        if (overlay != null) {
            overlay.draw(g);
        }
        drawMessage(g);
    }

    private void drawGround(Graphics2D g) {
        ground.draw(g, world.getMap(), world.getCalendar().getSeason(), world.getLevel());
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                TilePainter.drawSurface(g, world.getMap(), row, col, time);
            }
        }
    }

    private void drawTarget(Graphics2D g) {
        Farmer farmer = world.getFarmer();
        if (!farmer.isRiding() && world.getMap().isInside(farmer.getFacingRow(), farmer.getFacingCol())) {
            g.setColor(new Color(255, 255, 255, 170));
            g.setStroke(new BasicStroke(2f));
            g.drawRoundRect(farmer.getFacingCol() * UiStyle.TILE + 2,
                    UiStyle.MAP_TOP + farmer.getFacingRow() * UiStyle.TILE + 2, UiStyle.TILE - 4, UiStyle.TILE - 4, 8, 8);
        }
    }

    /** Draws row by row, so things lower on the screen appear in front. */
    private void drawObjects(Graphics2D g) {
        if (!world.getFarmer().isRiding()) {
            drawParkedVehicle(g);
        }
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                drawTileContents(g, row, col);
            }
            if (world.getFarmer().getRow() == row) {
                FarmerPainter.draw(g, world.getFarmer(), world.getLevel(), swingTimeLeft / SWING_SECONDS);
            }
        }
    }

    private void drawParkedVehicle(Graphics2D g) {
        Graphics2D vehicle = (Graphics2D) g.create();
        vehicle.translate(19 * UiStyle.TILE, UiStyle.MAP_TOP + 2 * UiStyle.TILE + 26);
        FarmerPainter.drawVehicle(vehicle, world.getLevel());
        vehicle.dispose();
    }

    private void drawTileContents(Graphics2D g, int row, int col) {
        Tile tile = world.getMap().getTile(row, col);
        int x = col * UiStyle.TILE;
        int y = UiStyle.MAP_TOP + row * UiStyle.TILE;
        if (tile.getObstacle() != null) {
            TilePainter.drawObstacle(g, tile.getObstacle(), x, y);
        }
        if (tile.getCrop() != null) {
            CropPainter.draw(g, tile.getCrop(), x, y);
        }
        if (tile.getPlacedObject() != null) {
            ItemPainter.draw(g, tile.getPlacedObject(), x, y - 2, UiStyle.TILE);
        }
    }

    private void drawHint(Graphics2D g) {
        String hint = overlay == null ? getHint() : "";
        if (!hint.isEmpty()) {
            drawBubble(g, hint, UiStyle.MAP_BOTTOM - 40, UiStyle.PAPER, UiStyle.INK);
        }
    }

    private String getHint() {
        Farmer farmer = world.getFarmer();
        int row = farmer.getFacingRow();
        int col = farmer.getFacingCol();
        if (!world.getMap().isInside(row, col)) {
            return "";
        }
        Building building = world.getMap().getBuildingAt(row, col);
        if (building != null) {
            return "E: " + building.getType().getDisplayName();
        }
        Tile tile = world.getMap().getTile(row, col);
        Crop crop = tile.getCrop();
        if (crop != null && crop.isMature()) {
            return "E: Harvest " + crop.getType().getDisplayName();
        }
        if (crop != null && crop.isWithered()) {
            return "E: Clear withered plant";
        }
        if (tile.getPlacedObject() != null) {
            return "E: Pick up " + tile.getPlacedObject().getName();
        }
        return tile.getTerrain() == Terrain.WATER ? "E: Fish    Space: Refill watering can" : "";
    }

    private void drawMessage(Graphics2D g) {
        if (message != null && !message.isEmpty()) {
            drawBubble(g, message, UiStyle.MAP_TOP + 12, UiStyle.WOOD_DARK, UiStyle.PAPER);
        }
    }

    private void drawBubble(Graphics2D g, String text, int y, Color background, Color textColor) {
        g.setFont(UiStyle.BOLD);
        int width = g.getFontMetrics().stringWidth(text) + 32;
        int x = (UiStyle.WIDTH - width) / 2;
        g.setColor(UiStyle.WOOD);
        g.fillRoundRect(x - 2, y - 2, width + 4, 34, 16, 16);
        g.setColor(background);
        g.fillRoundRect(x, y, width, 30, 14, 14);
        g.setColor(textColor);
        UiStyle.drawCentered(g, text, UiStyle.WIDTH / 2, y + 20);
    }
}
