package farm.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/** Shared sizes, colours, fonts and small drawing helpers for every screen. */
public final class UiStyle {
    public static final int TILE = 40;
    public static final int WIDTH = 960;
    public static final int HEIGHT = 680;
    public static final int MAP_TOP = 48;
    public static final int MAP_BOTTOM = 608;

    public static final Color PAPER = new Color(250, 238, 211);
    public static final Color PAPER_DARK = new Color(236, 216, 176);
    public static final Color WOOD = new Color(122, 76, 44);
    public static final Color WOOD_DARK = new Color(74, 44, 26);
    public static final Color INK = new Color(62, 38, 24);
    public static final Color INK_SOFT = new Color(112, 82, 58);
    public static final Color GREEN = new Color(72, 128, 58);
    public static final Color RED = new Color(178, 58, 44);
    public static final Color GOLD = new Color(255, 212, 92);

    public static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 24);
    public static final Font BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    public static final Font NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font SMALL = new Font(Font.SANS_SERIF, Font.BOLD, 11);

    private UiStyle() {
    }

    public static void drawPanel(Graphics2D g, Rectangle area) {
        g.setColor(new Color(0, 0, 0, 70));
        g.fillRoundRect(area.x + 4, area.y + 6, area.width, area.height, 18, 18);
        g.setColor(WOOD_DARK);
        g.fillRoundRect(area.x, area.y, area.width, area.height, 18, 18);
        g.setColor(WOOD);
        g.fillRoundRect(area.x + 3, area.y + 3, area.width - 6, area.height - 6, 14, 14);
        g.setColor(PAPER);
        g.fillRoundRect(area.x + 9, area.y + 9, area.width - 18, area.height - 18, 10, 10);
    }

    public static void drawButton(Graphics2D g, Rectangle area, String label, boolean enabled, boolean hovered) {
        Color base = hovered ? GREEN.brighter() : GREEN;
        g.setColor(enabled ? GREEN.darker() : new Color(168, 152, 124));
        g.fillRoundRect(area.x, area.y, area.width, area.height, 10, 10);
        g.setColor(enabled ? base : new Color(196, 180, 150));
        g.fillRoundRect(area.x, area.y, area.width, area.height - 3, 10, 10);
        g.setColor(enabled ? Color.WHITE : new Color(112, 96, 74));
        g.setFont(BOLD);
        drawCentered(g, label, area.x + area.width / 2, area.y + area.height / 2 + 4);
    }

    public static void drawCentered(Graphics2D g, String text, int centreX, int baseline) {
        g.drawString(text, centreX - g.getFontMetrics().stringWidth(text) / 2, baseline);
    }

    public static void drawRight(Graphics2D g, String text, int right, int baseline) {
        g.drawString(text, right - g.getFontMetrics().stringWidth(text), baseline);
    }

    /** Draws an inventory slot background. */
    public static void drawSlot(Graphics2D g, Rectangle area, boolean selected) {
        g.setColor(PAPER_DARK);
        g.fillRoundRect(area.x, area.y, area.width, area.height, 8, 8);
        g.setStroke(new BasicStroke(selected ? 3f : 1.5f));
        g.setColor(selected ? RED : WOOD);
        g.drawRoundRect(area.x, area.y, area.width, area.height, 8, 8);
        g.setStroke(new BasicStroke(1f));
    }

    /** Draws a filled bar, for example for energy. Fraction goes from 0 to 1. */
    public static void drawBar(Graphics2D g, Rectangle area, double fraction, Color color) {
        g.setColor(WOOD_DARK);
        g.fillRoundRect(area.x, area.y, area.width, area.height, 8, 8);
        g.setColor(color);
        int filled = (int) Math.round((area.width - 4) * Math.max(0, Math.min(1, fraction)));
        g.fillRoundRect(area.x + 2, area.y + 2, filled, area.height - 4, 6, 6);
    }
}
