package farm.ui;

import farm.crop.Season;
import farm.system.SaveManager;
import farm.world.FarmMap;
import farm.world.GameWorld;
import farm.world.WorldFactory;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;

/** The first screen: type a name, then start, continue or open the demo farm. */
public class TitleScreen extends Screen {
    /** Stretches the map picture to cover the whole window. */
    private static final double STRETCH = 680 / 560.0;
    private static final int MAX_NAME_LENGTH = 14;
    private static final Rectangle PANEL = new Rectangle(300, 214, 360, 372);
    private static final Rectangle NAME_BOX = new Rectangle(330, 266, 300, 38);
    private static final Rectangle CONTINUE = new Rectangle(330, 322, 300, 42);
    private static final Rectangle NEW_FARM = new Rectangle(330, 374, 300, 42);
    private static final Rectangle DEMO = new Rectangle(330, 426, 300, 42);
    private static final Font LOGO = new Font(Font.SANS_SERIF, Font.BOLD, 52);

    private final GamePanel panel;
    private final SaveManager mainSave = new SaveManager(Path.of("saves", "farm.txt"));
    private final SaveManager demoSave = new SaveManager(Path.of("saves", "demo.txt"));
    private final FarmMap background = new FarmMap();
    private final GroundCache ground = new GroundCache();
    private String name = "";
    private String message = "";
    private boolean confirmingNewFarm;
    private Point mouse = new Point();
    private double time;

    public TitleScreen(GamePanel panel) {
        this.panel = panel;
        background.scatterStartingDebris(new Random(4));
    }

    @Override
    public void update(double seconds) {
        time += seconds;
    }

    @Override
    public void draw(Graphics2D g) {
        drawBackground(g);
        drawLogo(g);
        UiStyle.drawPanel(g, PANEL);
        g.setFont(UiStyle.BOLD);
        g.setColor(UiStyle.INK);
        g.drawString("Farmer name", NAME_BOX.x, NAME_BOX.y - 10);
        UiStyle.drawSlot(g, NAME_BOX, false);
        g.setColor(name.isEmpty() ? UiStyle.INK_SOFT : UiStyle.INK);
        boolean showCursor = time % 1 < 0.5;
        g.drawString(name.isEmpty() ? "Type your name" : name + (showCursor ? "|" : ""),
                NAME_BOX.x + 12, NAME_BOX.y + 25);
        UiStyle.drawButton(g, CONTINUE, "Continue", mainSave.exists(), CONTINUE.contains(mouse));
        UiStyle.drawButton(g, NEW_FARM, confirmingNewFarm ? "Replace the old farm?" : "New Farm", true,
                NEW_FARM.contains(mouse));
        UiStyle.drawButton(g, DEMO, "Demo Farm", true, DEMO.contains(mouse));
        g.setFont(UiStyle.NORMAL);
        g.setColor(UiStyle.INK_SOFT);
        UiStyle.drawCentered(g, "Demo: rich, level 3, shows every feature", 480, 490);
        g.setColor(UiStyle.RED);
        UiStyle.drawCentered(g, message, 480, 540);
    }

    private void drawBackground(Graphics2D g) {
        g.scale(1, STRETCH);
        g.translate(0, -UiStyle.MAP_TOP);
        ground.draw(g, background, Season.SPRING, null);
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                TilePainter.drawSurface(g, background, row, col, time);
                if (background.getTile(row, col).getObstacle() != null) {
                    TilePainter.drawObstacle(g, background.getTile(row, col).getObstacle(),
                            col * UiStyle.TILE, UiStyle.MAP_TOP + row * UiStyle.TILE);
                }
            }
        }
        g.translate(0, UiStyle.MAP_TOP);
        g.scale(1, 1 / STRETCH);
        g.setColor(new Color(40, 24, 12, 90));
        g.fillRect(0, 0, UiStyle.WIDTH, UiStyle.HEIGHT);
    }

    private void drawLogo(Graphics2D g) {
        g.setFont(LOGO);
        g.setColor(UiStyle.WOOD_DARK);
        UiStyle.drawCentered(g, "El Mazra3a El Sa3eda", 483, 143);
        g.setColor(UiStyle.GOLD);
        UiStyle.drawCentered(g, "El Mazra3a El Sa3eda", 480, 139);
        g.setFont(UiStyle.TITLE);
        g.setColor(Color.WHITE);
        UiStyle.drawCentered(g, "The Happy Farm", 480, 178);
    }

    @Override
    public void keyPressed(KeyEvent event) {
        char typed = event.getKeyChar();
        if (event.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
            name = name.isEmpty() ? "" : name.substring(0, name.length() - 1);
        } else if (event.getKeyCode() == KeyEvent.VK_ENTER) {
            clickNewFarm();
        } else if (typed != KeyEvent.CHAR_UNDEFINED && (Character.isLetterOrDigit(typed) || typed == ' ')
                && name.length() < MAX_NAME_LENGTH) {
            name += typed;
        }
    }

    @Override
    public void mouseMoved(Point point) {
        mouse = point;
    }

    @Override
    public void mousePressed(Point point) {
        if (CONTINUE.contains(point) && mainSave.exists()) {
            continueFarm();
        } else if (NEW_FARM.contains(point)) {
            clickNewFarm();
        } else if (DEMO.contains(point)) {
            openFarm(WorldFactory.createDemoFarm(new Random()), demoSave, true);
        } else {
            confirmingNewFarm = false;
        }
    }

    private void continueFarm() {
        try {
            openFarm(mainSave.load(), mainSave, false);
        } catch (IOException e) {
            message = "Could not open the saved farm.";
        }
    }

    /** Asks once more before an existing farm would be replaced. */
    private void clickNewFarm() {
        if (name.trim().isEmpty()) {
            message = "Type your farmer's name first.";
        } else if (mainSave.exists() && !confirmingNewFarm) {
            confirmingNewFarm = true;
            message = "Your saved farm will be lost. Click again to confirm.";
        } else {
            openFarm(WorldFactory.createNewFarm(name.trim(), new Random()), mainSave, true);
        }
    }

    private void openFarm(GameWorld world, SaveManager saveManager, boolean showHelp) {
        FarmScreen farm = new FarmScreen(world, saveManager);
        if (showHelp) {
            farm.openOverlay(new HelpOverlay(farm));
        }
        panel.showScreen(farm);
    }
}
