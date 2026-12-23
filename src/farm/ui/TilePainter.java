package farm.ui;

import farm.crop.Season;
import farm.item.ItemCatalog;
import farm.world.FarmMap;
import farm.world.Obstacle;
import farm.world.SoilState;
import farm.world.Terrain;
import farm.world.Tile;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

/** Draws the ground, the soil and the debris. */
public final class TilePainter {
    private static final int SIZE = UiStyle.TILE;
    private static final Color WATER = new Color(70, 150, 212);

    private TilePainter() {
    }

    /** Draws the part of a tile that never moves. */
    public static void drawTerrain(Graphics2D g, FarmMap map, int row, int col, Season season) {
        int x = col * SIZE;
        int y = UiStyle.MAP_TOP + row * SIZE;
        Tile tile = map.getTile(row, col);
        switch (tile.getTerrain()) {
            case GRASS:
                drawGrass(g, x, y, row, col, season);
                break;
            case FENCE:
                drawGrass(g, x, y, row, col, season);
                drawFence(g, x, y);
                break;
            case WATER:
                fillTile(g, x, y, WATER);
                break;
            case DOCK:
                fillTile(g, x, y, WATER);
                drawDock(g, x, y);
                break;
            case SAND:
                drawSpeckled(g, x, y, row, col, new Color(232, 210, 150), new Color(214, 188, 124));
                break;
            default:
                drawSpeckled(g, x, y, row, col, new Color(206, 172, 118), new Color(186, 150, 98));
                break;
        }
    }

    /** Draws the parts that change: moving waves and worked soil. */
    public static void drawSurface(Graphics2D g, FarmMap map, int row, int col, double time) {
        int x = col * SIZE;
        int y = UiStyle.MAP_TOP + row * SIZE;
        Tile tile = map.getTile(row, col);
        if (tile.getTerrain() == Terrain.WATER) {
            drawWaves(g, x, y, row, col, time);
        } else if (tile.getSoil() != SoilState.UNTILLED) {
            drawSoil(g, x, y, tile.getSoil() == SoilState.WATERED);
        }
    }

    /** Fills a whole tile without soft edges, so no lines show between tiles. */
    private static void fillTile(Graphics2D g, int x, int y, Color color) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setColor(color);
        g.fillRect(x, y, SIZE, SIZE);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    /** A number that is always the same for one tile, so details don't flicker. */
    private static int noise(int row, int col, int salt) {
        int value = row * 73856093 ^ col * 19349663 ^ salt * 83492791;
        return (value ^ value >>> 13) & 0x7fffffff;
    }

    private static Color getGrassColor(Season season) {
        switch (season) {
            case SUMMER:
                return new Color(134, 178, 66);
            case AUTUMN:
                return new Color(182, 154, 72);
            case WINTER:
                return new Color(138, 168, 122);
            default:
                return new Color(112, 180, 78);
        }
    }

    private static void drawGrass(Graphics2D g, int x, int y, int row, int col, Season season) {
        Color base = getGrassColor(season);
        fillTile(g, x, y, (row + col) % 2 == 0 ? base : shift(base, -6));
        g.setColor(shift(base, -26));
        g.setStroke(new BasicStroke(1.5f));
        for (int i = 0; i < 2; i++) {
            int tuftX = x + 6 + noise(row, col, i) % 28;
            int tuftY = y + 10 + noise(row, col, i + 5) % 26;
            g.drawLine(tuftX, tuftY, tuftX - 2, tuftY - 5);
            g.drawLine(tuftX, tuftY, tuftX + 2, tuftY - 5);
        }
        if (season == Season.SPRING && noise(row, col, 9) % 9 == 0) {
            int flowerX = x + 8 + noise(row, col, 11) % 22;
            int flowerY = y + 8 + noise(row, col, 12) % 22;
            g.setColor(Color.WHITE);
            g.fillOval(flowerX - 3, flowerY, 4, 4);
            g.fillOval(flowerX + 1, flowerY, 4, 4);
            g.fillOval(flowerX - 1, flowerY - 2, 4, 4);
            g.fillOval(flowerX - 1, flowerY + 2, 4, 4);
            g.setColor(UiStyle.GOLD);
            g.fillOval(flowerX, flowerY + 1, 3, 3);
        }
    }

    private static Color shift(Color color, int amount) {
        return new Color(limit(color.getRed() + amount), limit(color.getGreen() + amount),
                limit(color.getBlue() + amount));
    }

    private static int limit(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static void drawSpeckled(Graphics2D g, int x, int y, int row, int col, Color base, Color speck) {
        fillTile(g, x, y, base);
        g.setColor(speck);
        for (int i = 0; i < 5; i++) {
            g.fillOval(x + noise(row, col, i) % 36, y + noise(row, col, i + 7) % 36, 4, 3);
        }
    }

    private static void drawWaves(Graphics2D g, int x, int y, int row, int col, double time) {
        g.setColor(new Color(150, 208, 244, 170));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int waveX = x + 5 + noise(row, col, 1) % 16 + (int) (4 * Math.sin(time * 1.5 + row + col * 2));
        int waveY = y + 10 + noise(row, col, 2) % 20;
        g.drawArc(waveX, waveY, 9, 5, 0, 180);
        g.drawArc(waveX + 9, waveY, 9, 5, 0, 180);
    }

    private static void drawDock(Graphics2D g, int x, int y) {
        g.setColor(new Color(166, 112, 64));
        g.fillRect(x, y + 4, SIZE, SIZE - 8);
        g.setColor(new Color(124, 78, 42));
        g.setStroke(new BasicStroke(1.5f));
        for (int plank = 0; plank < SIZE; plank += 10) {
            g.drawLine(x + plank, y + 4, x + plank, y + SIZE - 5);
        }
        g.drawRect(x, y + 4, SIZE, SIZE - 8);
    }

    private static void drawFence(Graphics2D g, int x, int y) {
        g.setColor(new Color(126, 80, 44));
        g.fillRect(x, y + 14, SIZE, 5);
        g.fillRect(x, y + 25, SIZE, 5);
        g.setColor(new Color(164, 110, 64));
        g.fillRoundRect(x + 15, y + 6, 10, 30, 4, 4);
    }

    private static void drawSoil(Graphics2D g, int x, int y, boolean watered) {
        Color soil = watered ? new Color(92, 56, 36) : new Color(162, 108, 66);
        g.setColor(soil.darker());
        g.fillRoundRect(x + 1, y + 1, SIZE - 2, SIZE - 2, 8, 8);
        g.setColor(soil);
        g.fillRoundRect(x + 3, y + 3, SIZE - 6, SIZE - 7, 7, 7);
        g.setColor(soil.darker());
        g.setStroke(new BasicStroke(1.5f));
        for (int line = 11; line < SIZE - 6; line += 9) {
            g.drawLine(x + 7, y + line, x + SIZE - 8, y + line);
        }
    }

    public static void drawObstacle(Graphics2D original, Obstacle obstacle, int x, int y) {
        Graphics2D g = (Graphics2D) original.create();
        g.translate(x, y);
        switch (obstacle.getType()) {
            case WEED:
                drawWeed(g);
                break;
            case LOG:
                drawShadow(g);
                ItemPainter.draw(g, ItemCatalog.get(ItemCatalog.WOOD), 2, 2, 36);
                break;
            case STONE:
                drawShadow(g);
                ItemPainter.draw(g, ItemCatalog.get(ItemCatalog.STONE), 2, 1, 36);
                break;
            case HARDWOOD_STUMP:
                drawStump(g);
                break;
        }
        g.dispose();
    }

    private static void drawShadow(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 45));
        g.fillOval(3, 24, 35, 13);
    }

    private static void drawWeed(Graphics2D g) {
        g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = -2; i <= 2; i++) {
            g.setColor(i % 2 == 0 ? new Color(50, 118, 48) : new Color(78, 148, 54));
            Path2D blade = new Path2D.Double();
            blade.moveTo(20 + i * 2, 34);
            blade.quadTo(20 + i * 4, 22, 20 + i * 7, 12 + Math.abs(i) * 4);
            g.draw(blade);
        }
    }

    private static void drawStump(Graphics2D g) {
        drawShadow(g);
        g.setColor(new Color(84, 48, 30));
        g.fillRoundRect(4, 12, 32, 23, 10, 10);
        g.fillOval(1, 26, 12, 9);
        g.fillOval(27, 26, 12, 9);
        g.setColor(new Color(196, 138, 86));
        g.fillOval(4, 4, 32, 18);
        g.setColor(new Color(136, 84, 48));
        g.setStroke(new BasicStroke(1.5f));
        g.drawOval(4, 4, 32, 18);
        g.drawOval(10, 7, 20, 11);
        g.drawOval(16, 10, 8, 5);
    }
}
