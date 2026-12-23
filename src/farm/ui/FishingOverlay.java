package farm.ui;

import farm.item.Item;
import farm.item.ItemCatalog;
import farm.system.FishingGame;
import farm.world.GameWorld;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

/** Shows the fishing minigame. Hold SPACE or the mouse to lift the green bar. */
public class FishingOverlay extends Overlay {
    private static final Rectangle WATER = new Rectangle(PANEL.x + 210, PANEL.y + 90, 60, 350);
    private static final Rectangle METER = new Rectangle(PANEL.x + 290, PANEL.y + 90, 22, 350);

    private final FishingGame game;
    private final Item fish;
    private boolean holding;
    private boolean started;

    public FishingOverlay(FarmScreen farm) {
        super(farm);
        GameWorld world = farm.getWorld();
        game = new FishingGame(world.getRandom());
        fish = ItemCatalog.get(world.getRandom().nextInt(100) < 70 ? ItemCatalog.TILAPIA : ItemCatalog.CATFISH);
    }

    @Override
    protected String getTitle() {
        return "Fishing";
    }

    @Override
    public void update(double seconds) {
        if (!started) {
            return;
        }
        game.update(seconds, holding);
        if (game.isFinished()) {
            if (!game.isCaught()) {
                farm.getWorld().notifyPlayer("The fish got away.");
            } else if (farm.getWorld().getFarmer().getInventory().add(fish, 1)) {
                farm.getWorld().notifyPlayer("You caught a " + fish.getName() + "!");
            } else {
                farm.getWorld().notifyPlayer("Your backpack is full, so you let the fish go.");
            }
            close();
        }
    }

    @Override
    protected void drawContent(Graphics2D g) {
        g.setFont(UiStyle.NORMAL);
        g.setColor(UiStyle.INK_SOFT);
        g.drawString(started ? "Keep the fish inside the green bar until the meter is full."
                : "Hold SPACE or the mouse to start.", PANEL.x + 28, PANEL.y + 72);
        g.setColor(new Color(54, 128, 190));
        g.fillRoundRect(WATER.x, WATER.y, WATER.width, WATER.height, 12, 12);
        int barHeight = (int) (WATER.height * FishingGame.BAR_SIZE);
        int barY = WATER.y + WATER.height - barHeight - (int) (WATER.height * game.getBarPosition());
        g.setColor(game.isFishInBar() ? new Color(120, 220, 90) : new Color(120, 180, 90, 170));
        g.fillRoundRect(WATER.x + 4, barY, WATER.width - 8, barHeight, 10, 10);
        int fishY = WATER.y + WATER.height - (int) (WATER.height * game.getFishPosition());
        ItemPainter.draw(g, fish, WATER.x + 12, fishY - 18, 36);
        g.setColor(UiStyle.WOOD_DARK);
        g.fillRoundRect(METER.x, METER.y, METER.width, METER.height, 8, 8);
        int filled = (int) ((METER.height - 6) * game.getCatchProgress());
        g.setColor(UiStyle.GOLD);
        g.fillRoundRect(METER.x + 3, METER.y + METER.height - 3 - filled, METER.width - 6, filled, 6, 6);
    }

    private void setHolding(boolean holding) {
        this.holding = holding;
        started |= holding;
    }

    @Override
    protected void click(Point point) {
        setHolding(true);
    }

    @Override
    public void mouseReleased(Point point) {
        setHolding(false);
    }

    @Override
    public void keyPressed(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_SPACE) {
            setHolding(true);
        } else if (event.getKeyCode() == KeyEvent.VK_ESCAPE) {
            close();
        }
    }

    @Override
    public void keyReleased(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_SPACE) {
            setHolding(false);
        }
    }

    @Override
    public void releaseAllKeys() {
        setHolding(false);
    }
}
