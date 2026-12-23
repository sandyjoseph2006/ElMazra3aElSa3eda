package farm.ui;

import farm.crop.CropType;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/** Draws the vegetable or fruit of each crop, centred on (0, 0) and about 24 units wide. */
public final class ProducePainter {
    private static final Color LEAF = new Color(84, 158, 62);
    private static final Color LEAF_DARK = new Color(52, 112, 46);

    private ProducePainter() {
    }

    public static void draw(Graphics2D g, CropType type) {
        switch (type) {
            case PARSNIP:
                drawRoot(g, new Color(244, 226, 170), new Color(196, 166, 104));
                break;
            case CARROT:
                drawRoot(g, new Color(245, 138, 40), new Color(196, 92, 24));
                break;
            case CAULIFLOWER:
                drawCauliflower(g);
                break;
            case STRAWBERRY:
                drawStrawberry(g);
                break;
            case TOMATO:
                drawTomato(g);
                break;
            case WATERMELON:
                drawWatermelon(g);
                break;
            case EGGPLANT:
                drawEggplant(g);
                break;
            case PUMPKIN:
                drawPumpkin(g);
                break;
            case GRAPE:
                drawGrapes(g);
                break;
            case CABBAGE:
                drawCabbage(g);
                break;
            case PEAS:
                drawPeas(g);
                break;
        }
    }

    private static void circle(Graphics2D g, Color color, double x, double y, double radius) {
        g.setColor(color);
        g.fill(new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2));
    }

    private static void drawTopLeaves(Graphics2D g, double y) {
        for (int i = -1; i <= 1; i++) {
            Graphics2D leaf = (Graphics2D) g.create();
            leaf.translate(0, y);
            leaf.rotate(i * 0.6);
            leaf.setColor(i == 0 ? LEAF : LEAF_DARK);
            leaf.fill(new Ellipse2D.Double(-2.2, -9, 4.4, 10));
            leaf.dispose();
        }
    }

    private static void drawRoot(Graphics2D g, Color color, Color dark) {
        drawTopLeaves(g, -4);
        Path2D root = new Path2D.Double();
        root.moveTo(-6, -4);
        root.quadTo(0, -8, 6, -4);
        root.quadTo(5, 6, 0, 12);
        root.quadTo(-5, 6, -6, -4);
        g.setColor(color);
        g.fill(root);
        g.setColor(dark);
        g.setStroke(new BasicStroke(1.2f));
        g.draw(root);
        g.drawLine(-4, 0, -1, 0);
        g.drawLine(1, 4, 3, 4);
    }

    private static void drawCauliflower(Graphics2D g) {
        circle(g, LEAF_DARK, -6, 3, 7);
        circle(g, LEAF_DARK, 6, 3, 7);
        circle(g, LEAF, 0, 6, 7);
        circle(g, new Color(222, 216, 190), 0, 0, 8.5);
        Color white = new Color(255, 252, 236);
        circle(g, white, -4, -2, 4);
        circle(g, white, 4, -2, 4);
        circle(g, white, 0, -5, 4);
        circle(g, white, 0, 1, 4.2);
    }

    private static void drawStrawberry(Graphics2D g) {
        Path2D berry = new Path2D.Double();
        berry.moveTo(0, 11);
        berry.curveTo(-13, 3, -10, -8, 0, -5);
        berry.curveTo(10, -8, 13, 3, 0, 11);
        g.setColor(new Color(222, 44, 58));
        g.fill(berry);
        g.setColor(new Color(255, 222, 130));
        for (int[] seed : new int[][]{{-5, -1}, {0, -1}, {5, -1}, {-3, 3}, {3, 3}, {0, 7}}) {
            g.fill(new Ellipse2D.Double(seed[0] - 0.8, seed[1] - 0.8, 1.6, 2.2));
        }
        for (int i = -2; i <= 2; i++) {
            Graphics2D leaf = (Graphics2D) g.create();
            leaf.translate(0, -7);
            leaf.rotate(i * 0.75);
            leaf.setColor(LEAF);
            leaf.fill(new Ellipse2D.Double(-1.6, -1, 3.2, 7));
            leaf.dispose();
        }
    }

    private static void drawTomato(Graphics2D g) {
        circle(g, new Color(170, 34, 28), 0, 2, 9.5);
        circle(g, new Color(228, 60, 44), -0.6, 1.4, 8.6);
        circle(g, new Color(255, 150, 130), -3.5, -1.5, 2);
        drawTopLeaves(g, -4);
    }

    private static void drawWatermelon(Graphics2D g) {
        g.setColor(new Color(40, 104, 50));
        g.fill(new Ellipse2D.Double(-12, -8, 24, 18));
        g.setColor(new Color(120, 186, 84));
        g.setStroke(new BasicStroke(2f));
        g.draw(new Arc2D.Double(-6, -8, 12, 18, 90, 180, Arc2D.OPEN));
        g.draw(new Arc2D.Double(-6, -8, 12, 18, 270, 180, Arc2D.OPEN));
        g.drawLine(0, -7, 0, 9);
        g.setColor(LEAF_DARK);
        g.drawLine(0, -8, 3, -12);
    }

    private static void drawEggplant(Graphics2D g) {
        Graphics2D rotated = (Graphics2D) g.create();
        rotated.rotate(0.5);
        rotated.setColor(new Color(88, 40, 120));
        rotated.fill(new Ellipse2D.Double(-6.5, -5, 13, 17));
        rotated.setColor(new Color(150, 96, 184));
        rotated.fill(new Ellipse2D.Double(-4, 0, 2.6, 7));
        rotated.setColor(LEAF);
        rotated.fill(new Ellipse2D.Double(-5, -7, 10, 5));
        rotated.fillRect(-1, -11, 2, 5);
        rotated.dispose();
    }

    private static void drawPumpkin(Graphics2D g) {
        Color dark = new Color(206, 98, 22);
        Color light = new Color(244, 142, 40);
        g.setColor(dark);
        g.fill(new Ellipse2D.Double(-12, -6, 12, 17));
        g.fill(new Ellipse2D.Double(0, -6, 12, 17));
        g.setColor(light);
        g.fill(new Ellipse2D.Double(-8.5, -6.5, 9, 18));
        g.fill(new Ellipse2D.Double(-0.5, -6.5, 9, 18));
        g.setColor(new Color(255, 172, 74));
        g.fill(new Ellipse2D.Double(-3.5, -6.5, 7, 18));
        g.setColor(LEAF_DARK);
        g.fillRoundRect(-2, -12, 4, 7, 2, 2);
    }

    private static void drawGrapes(Graphics2D g) {
        g.setColor(LEAF);
        g.fill(new Ellipse2D.Double(-7, -12, 13, 7));
        double[][] grapes = {{-6, -3}, {0, -3}, {6, -3}, {-3, 2}, {3, 2}, {0, 7}};
        for (double[] grape : grapes) {
            circle(g, new Color(92, 40, 122), grape[0], grape[1], 4);
            circle(g, new Color(148, 84, 180), grape[0] - 0.6, grape[1] - 0.6, 2.8);
        }
    }

    private static void drawCabbage(Graphics2D g) {
        circle(g, LEAF_DARK, 0, 1, 11);
        circle(g, new Color(122, 188, 92), -2.5, 2, 8.5);
        circle(g, new Color(160, 212, 122), 2.5, 1, 7.5);
        g.setColor(new Color(216, 240, 184));
        g.setStroke(new BasicStroke(1.4f));
        g.draw(new Arc2D.Double(-3, -5, 10, 12, 60, 190, Arc2D.OPEN));
        g.draw(new Arc2D.Double(-8, -4, 9, 12, 120, 130, Arc2D.OPEN));
    }

    private static void drawPeas(Graphics2D g) {
        Graphics2D rotated = (Graphics2D) g.create();
        rotated.rotate(-0.6);
        rotated.setColor(LEAF_DARK);
        rotated.fill(new Ellipse2D.Double(-13, -5, 26, 10));
        for (int i = -1; i <= 1; i++) {
            circle(rotated, new Color(158, 220, 96), i * 6.2, 0, 3.4);
        }
        rotated.dispose();
    }
}
