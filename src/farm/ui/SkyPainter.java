package farm.ui;

import farm.world.Farmer;
import farm.world.GameWorld;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Point2D;

/** Draws daylight, night lights and rain over the map. */
public final class SkyPainter {
    /** Each row is: minute of the day, red, green, blue, alpha. Colours between rows are blended. */
    private static final double[][] DAYLIGHT = {
            {6 * 60, 255, 176, 70, 62},
            {8.5 * 60, 255, 214, 130, 25},
            {10 * 60, 255, 255, 255, 0},
            {16 * 60, 255, 220, 140, 0},
            {18.5 * 60, 255, 120, 50, 85},
            {20 * 60, 70, 40, 110, 120},
            {22 * 60, 18, 22, 76, 155},
            {26 * 60, 6, 8, 40, 190},
    };
    private static final double LIGHTS_ON = 18.5 * 60;

    private SkyPainter() {
    }

    public static void draw(Graphics2D g, GameWorld world, double time) {
        int height = UiStyle.MAP_BOTTOM - UiStyle.MAP_TOP;
        if (world.getCalendar().isRaining()) {
            g.setColor(new Color(60, 80, 120, 60));
            g.fillRect(0, UiStyle.MAP_TOP, UiStyle.WIDTH, height);
            drawRain(g, time);
        }
        double minutes = world.getClock().getMinutes();
        g.setColor(getDaylight(minutes));
        g.fillRect(0, UiStyle.MAP_TOP, UiStyle.WIDTH, height);
        if (minutes > LIGHTS_ON) {
            float strength = (float) Math.min(1, (minutes - LIGHTS_ON) / 90);
            Farmer farmer = world.getFarmer();
            drawLight(g, farmer.getX() * UiStyle.TILE,
                    UiStyle.MAP_TOP + farmer.getY() * UiStyle.TILE - 10, 95, strength);
            drawLight(g, 16 * UiStyle.TILE, UiStyle.MAP_TOP + 100, 110, strength);
            drawLight(g, 9.8 * UiStyle.TILE, UiStyle.MAP_TOP + 66, 70, strength);
        }
    }

    static Color getDaylight(double minutes) {
        for (int i = 1; i < DAYLIGHT.length; i++) {
            double[] from = DAYLIGHT[i - 1];
            double[] to = DAYLIGHT[i];
            if (minutes <= to[0]) {
                double part = Math.max(0, (minutes - from[0]) / (to[0] - from[0]));
                return new Color(blend(from[1], to[1], part), blend(from[2], to[2], part),
                        blend(from[3], to[3], part), blend(from[4], to[4], part));
            }
        }
        double[] last = DAYLIGHT[DAYLIGHT.length - 1];
        return new Color((int) last[1], (int) last[2], (int) last[3], (int) last[4]);
    }

    private static int blend(double from, double to, double part) {
        return (int) Math.round(from + (to - from) * part);
    }

    private static void drawLight(Graphics2D g, double x, double y, float radius, float strength) {
        Color[] colors = {new Color(1f, 0.85f, 0.5f, 0.38f * strength), new Color(1f, 0.8f, 0.4f, 0f)};
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), radius, new float[]{0f, 1f}, colors));
        g.fillOval((int) (x - radius), (int) (y - radius), (int) (radius * 2), (int) (radius * 2));
    }

    private static void drawRain(Graphics2D g, double time) {
        g.setColor(new Color(196, 220, 250, 170));
        g.setStroke(new BasicStroke(1.5f));
        int height = UiStyle.MAP_BOTTOM - UiStyle.MAP_TOP;
        for (int i = 0; i < 160; i++) {
            int speed = 620 + i % 7 * 40;
            int y = UiStyle.MAP_TOP + (int) ((i * 97 + time * speed) % height);
            int x = (i * 151 + 4000 - y / 4) % UiStyle.WIDTH;
            g.drawLine(x, y, x - 3, y + 12);
        }
    }
}
