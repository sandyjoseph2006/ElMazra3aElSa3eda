package farm.ui;

import farm.system.FarmLevel;
import farm.world.Building;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/** Draws the market, the blacksmith, the shipping bin and the home of the current level. */
public final class BuildingPainter {
    private static final Color WINDOW = new Color(176, 220, 236);

    private BuildingPainter() {
    }

    public static void draw(Graphics2D original, Building building, FarmLevel level) {
        Graphics2D g = (Graphics2D) original.create();
        g.translate(building.getCol() * UiStyle.TILE, UiStyle.MAP_TOP + building.getRow() * UiStyle.TILE);
        g.setStroke(new BasicStroke(2f));
        switch (building.getType()) {
            case MARKET:
                drawMarket(g);
                break;
            case BLACKSMITH:
                drawBlacksmith(g);
                break;
            case SHIPPING_BIN:
                drawBin(g);
                break;
            case HOME:
                drawHome(g, level);
                break;
        }
        g.dispose();
    }

    private static void drawWall(Graphics2D g, Color color, int x, int y, int width, int height) {
        g.setColor(color);
        g.fillRect(x, y, width, height);
        g.setColor(color.darker());
        g.drawRect(x, y, width, height);
    }

    private static void drawWindow(Graphics2D g, int x, int y) {
        g.setColor(Color.WHITE);
        g.fillRect(x, y, 20, 18);
        g.setColor(WINDOW);
        g.fillRect(x + 2, y + 2, 16, 14);
        g.setColor(Color.WHITE);
        g.drawLine(x + 10, y + 1, x + 10, y + 16);
        g.drawLine(x + 1, y + 9, x + 18, y + 9);
    }

    private static void drawDoor(Graphics2D g, int x, int y, Color color) {
        g.setColor(color.darker());
        g.fillRoundRect(x, y, 24, 38, 8, 8);
        g.setColor(color);
        g.fillRoundRect(x + 3, y + 3, 18, 35, 6, 6);
        g.setColor(UiStyle.GOLD);
        g.fillOval(x + 16, y + 20, 4, 4);
    }

    private static void drawSign(Graphics2D g, String text, int centreX, int y) {
        g.setFont(UiStyle.SMALL);
        int width = g.getFontMetrics().stringWidth(text) + 14;
        g.setColor(UiStyle.WOOD_DARK);
        g.fillRoundRect(centreX - width / 2, y, width, 16, 6, 6);
        g.setColor(UiStyle.PAPER);
        UiStyle.drawCentered(g, text, centreX, y + 12);
    }

    private static void drawMarket(Graphics2D g) {
        drawWall(g, new Color(214, 160, 100), 8, 28, 104, 50);
        g.setColor(new Color(120, 74, 42));
        g.fillRect(4, 58, 112, 20);
        Color[] goods = {new Color(228, 60, 44), new Color(245, 138, 40), new Color(122, 188, 92),
                new Color(148, 84, 180), new Color(250, 214, 90)};
        for (int i = 0; i < goods.length; i++) {
            g.setColor(goods[i]);
            g.fillOval(10 + i * 21, 49, 9, 9);
            g.fillOval(18 + i * 21, 49, 9, 9);
        }
        for (int stripe = 0; stripe < 8; stripe++) {
            g.setColor(stripe % 2 == 0 ? new Color(206, 62, 50) : new Color(252, 244, 226));
            g.fillRect(stripe * 15, 6, 15, 24);
            g.fillArc(stripe * 15, 22, 15, 14, 180, 180);
        }
        drawSign(g, "MARKET", 60, 61);
    }

    private static void drawBlacksmith(Graphics2D g) {
        drawWall(g, new Color(142, 138, 142), 6, 26, 108, 53);
        g.setColor(new Color(118, 114, 120));
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 5; col++) {
                g.drawRect(8 + col * 22 - row % 2 * 8, 28 + row * 12, 20, 10);
            }
        }
        g.setColor(new Color(74, 68, 82));
        g.fillPolygon(new Polygon(new int[]{0, 16, 104, 120}, new int[]{30, 2, 2, 30}, 4));
        g.setColor(new Color(54, 48, 60));
        g.fillRect(88, 0, 14, 16);
        g.setColor(new Color(44, 34, 36));
        g.fillRoundRect(14, 42, 34, 36, 14, 14);
        g.setColor(new Color(240, 110, 30));
        g.fillOval(20, 60, 22, 18);
        g.setColor(UiStyle.GOLD);
        g.fillOval(26, 66, 10, 12);
        drawDoor(g, 76, 41, new Color(116, 72, 44));
        drawSign(g, "BLACKSMITH", 60, 20);
    }

    private static void drawBin(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 50));
        g.fillOval(1, 27, 39, 12);
        drawWall(g, new Color(178, 118, 66), 3, 13, 34, 23);
        g.setColor(new Color(204, 144, 86));
        g.fillRoundRect(1, 7, 38, 9, 5, 5);
        g.setColor(new Color(110, 68, 38));
        g.drawRoundRect(1, 7, 38, 9, 5, 5);
        g.drawLine(14, 16, 14, 35);
        g.drawLine(26, 16, 26, 35);
        g.setFont(UiStyle.BOLD);
        g.setColor(UiStyle.GOLD);
        UiStyle.drawCentered(g, "$", 20, 31);
    }

    private static void drawHome(Graphics2D g, FarmLevel level) {
        switch (level) {
            case HUT:
                drawHut(g);
                break;
            case COTTAGE:
                drawCottage(g, new Color(232, 206, 160), new Color(196, 82, 54));
                break;
            case HOUSE:
                drawCottage(g, new Color(246, 236, 214), new Color(62, 108, 156));
                drawWindow(g, 20, 40);
                drawWindow(g, 120, 40);
                g.setColor(new Color(150, 82, 60));
                g.fillRect(122, 2, 14, 24);
                break;
            case VILLA:
                drawVilla(g);
                break;
        }
    }

    private static void drawHut(Graphics2D g) {
        drawWall(g, new Color(196, 150, 100), 30, 56, 100, 63);
        g.setColor(new Color(218, 178, 92));
        g.fillPolygon(new Polygon(new int[]{16, 80, 144}, new int[]{64, 16, 64}, 3));
        g.setColor(new Color(176, 134, 58));
        for (int x = 26; x < 140; x += 10) {
            g.drawLine(80, 18, x, 63);
        }
        drawDoor(g, 68, 81, new Color(122, 78, 46));
        drawWindow(g, 102, 84);
    }

    private static void drawCottage(Graphics2D g, Color wall, Color roof) {
        drawWall(g, wall, 12, 52, 136, 67);
        g.setColor(roof);
        g.fillPolygon(new Polygon(new int[]{0, 34, 126, 160}, new int[]{60, 14, 14, 60}, 4));
        g.setColor(roof.darker());
        for (int y = 26; y < 60; y += 11) {
            int inset = 34 - (y - 14) * 34 / 46;
            g.drawLine(inset, y, 160 - inset, y);
        }
        g.drawPolygon(new Polygon(new int[]{0, 34, 126, 160}, new int[]{60, 14, 14, 60}, 4));
        drawDoor(g, 68, 81, new Color(140, 84, 48));
        drawWindow(g, 28, 80);
        drawWindow(g, 112, 80);
    }

    private static void drawVilla(Graphics2D g) {
        drawWall(g, new Color(255, 248, 232), 6, 24, 148, 95);
        g.setColor(new Color(178, 76, 58));
        g.fillRect(0, 14, 160, 14);
        g.setColor(new Color(132, 52, 40));
        for (int x = 0; x < 160; x += 12) {
            g.drawArc(x, 14, 12, 26, 0, 180);
        }
        g.setColor(new Color(228, 210, 178));
        g.fillRect(6, 70, 148, 6);
        for (int x : new int[]{18, 50, 90, 122}) {
            drawWindow(g, x, 42);
        }
        for (int x : new int[]{52, 98}) {
            g.setColor(Color.WHITE);
            g.fillRect(x, 74, 9, 45);
            g.setColor(new Color(214, 200, 176));
            g.drawRect(x, 74, 9, 45);
        }
        drawDoor(g, 68, 81, new Color(52, 100, 122));
        drawWindow(g, 20, 86);
        drawWindow(g, 120, 86);
    }
}
