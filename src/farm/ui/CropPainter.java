package farm.ui;

import farm.crop.Crop;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/** Draws a planted crop in each of its growth stages. */
public final class CropPainter {
    private static final Color STEM = new Color(66, 128, 50);
    private static final Color LEAF = new Color(96, 172, 66);
    private static final Color DEAD = new Color(206, 180, 122);

    private CropPainter() {
    }

    public static void draw(Graphics2D original, Crop crop, int x, int y) {
        Graphics2D g = (Graphics2D) original.create();
        g.translate(x + UiStyle.TILE / 2, y + UiStyle.TILE - 8);
        if (crop.isWithered()) {
            drawPlant(g, 2, DEAD.darker(), DEAD);
        } else if (crop.getStage() == 0) {
            drawSeeds(g);
        } else {
            drawPlant(g, crop.getStage(), STEM, LEAF);
            if (crop.isMature()) {
                g.translate(0, -11);
                g.scale(1.05, 1.05);
                ProducePainter.draw(g, crop.getType());
            }
        }
        g.dispose();
    }

    private static void drawSeeds(Graphics2D g) {
        g.setColor(new Color(240, 218, 160));
        for (int[] seed : new int[][]{{-8, -6}, {0, -10}, {7, -5}, {-2, -2}}) {
            g.fill(new Ellipse2D.Double(seed[0] - 2, seed[1] - 1.5, 4, 3));
        }
    }

    /** More stages mean a taller stem and more pairs of leaves. */
    private static void drawPlant(Graphics2D g, int stage, Color stem, Color leaf) {
        int height = 5 + stage * 5;
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(stem);
        g.drawLine(0, 0, 0, -height);
        for (int pair = 0; pair < stage; pair++) {
            double leafY = -3 - pair * 5.5;
            double length = 6 + stage * 1.6 - pair;
            drawLeaf(g, leafY, length, -0.5, leaf);
            drawLeaf(g, leafY, length, Math.PI + 0.5, leaf.darker());
        }
        g.setColor(leaf);
        g.fill(new Ellipse2D.Double(-3, -height - 4, 6, 7));
    }

    private static void drawLeaf(Graphics2D g, double y, double length, double angle, Color color) {
        Graphics2D rotated = (Graphics2D) g.create();
        rotated.translate(0, y);
        rotated.rotate(angle);
        rotated.setColor(color);
        rotated.fill(new Ellipse2D.Double(0, -2.6, length, 5.2));
        rotated.dispose();
    }
}
