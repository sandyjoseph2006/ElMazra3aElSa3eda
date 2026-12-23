package farm.ui;

import farm.crop.Season;
import farm.system.FarmLevel;
import farm.world.Building;
import farm.world.FarmMap;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** Keeps a picture of the ground and buildings, so they are not drawn again 60 times a second. */
public class GroundCache {
    private static final int MAP_HEIGHT = UiStyle.MAP_BOTTOM - UiStyle.MAP_TOP;

    private BufferedImage image;
    private Season season;
    private FarmLevel level;
    private double scale;

    /** Draws the ground. The level chooses the home, and null means no buildings. */
    public void draw(Graphics2D g, FarmMap map, Season newSeason, FarmLevel newLevel) {
        double newScale = Math.max(0.1, g.getTransform().getScaleX());
        if (image == null || newSeason != season || newLevel != level || newScale != scale) {
            season = newSeason;
            level = newLevel;
            scale = newScale;
            image = createImage(map);
        }
        g.drawImage(image, 0, UiStyle.MAP_TOP, UiStyle.WIDTH, MAP_HEIGHT, null);
    }

    private BufferedImage createImage(FarmMap map) {
        BufferedImage picture = new BufferedImage((int) Math.ceil(UiStyle.WIDTH * scale),
                (int) Math.ceil(MAP_HEIGHT * scale), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = picture.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.scale(scale, scale);
        g.translate(0, -UiStyle.MAP_TOP);
        for (int row = 0; row < FarmMap.ROWS; row++) {
            for (int col = 0; col < FarmMap.COLS; col++) {
                TilePainter.drawTerrain(g, map, row, col, season);
            }
        }
        if (level != null) {
            for (Building building : map.getBuildings()) {
                BuildingPainter.draw(g, building, level);
            }
        }
        g.dispose();
        return picture;
    }
}
