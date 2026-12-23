package farm.ui;

import farm.item.ItemStack;
import farm.system.FarmLevel;
import farm.tool.Tool;
import farm.world.Direction;
import farm.world.Farmer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/** Draws the farmer, the tool swing and the vehicles. */
public final class FarmerPainter {
    private static final Color SKIN = new Color(222, 166, 118);
    private static final Color HAIR = new Color(82, 48, 28);
    private static final Color SHIRT = new Color(204, 66, 56);
    private static final Color OVERALLS = new Color(58, 98, 170);
    private static final Color HAT = new Color(240, 200, 92);

    private FarmerPainter() {
    }

    /** Swing goes from 1 (tool just used) down to 0 (standing still). */
    public static void draw(Graphics2D original, Farmer farmer, FarmLevel level, double swing) {
        Graphics2D g = (Graphics2D) original.create();
        g.translate(farmer.getX() * UiStyle.TILE, UiStyle.MAP_TOP + farmer.getY() * UiStyle.TILE + 8);
        g.setColor(new Color(0, 0, 0, 60));
        g.fill(new Ellipse2D.Double(-13, -5, 26, 9));
        boolean faceLeft = farmer.getDirection() == Direction.LEFT;
        if (farmer.isRiding()) {
            Graphics2D vehicle = (Graphics2D) g.create();
            if (faceLeft) {
                vehicle.scale(-1, 1);
            }
            drawBody(vehicle, farmer, 13);
            drawVehicle(vehicle, level);
            vehicle.dispose();
        } else {
            if (faceLeft) {
                g.scale(-1, 1);
            }
            drawBody(g, farmer, 0);
            drawHeldTool(g, farmer, swing);
        }
        g.dispose();
    }

    private static void drawBody(Graphics2D g, Farmer farmer, int lift) {
        double step = farmer.isWalking() && !farmer.isRiding() ? Math.sin(farmer.getWalkTime() * 14) : 0;
        int bob = (int) Math.round(Math.abs(step) * 2);
        g.translate(0, -lift);
        g.setColor(OVERALLS.darker());
        g.fillRoundRect(-7, -12 + (int) (step * 3), 6, 13 - (int) (step * 3), 3, 3);
        g.fillRoundRect(1, -12 - (int) (step * 3), 6, 13 + (int) (step * 3), 3, 3);
        g.translate(0, -bob);
        g.setColor(SHIRT);
        g.fillRoundRect(-11, -25, 22, 10, 7, 7);
        g.setColor(SKIN);
        g.fillOval(-13, -19 + (int) (step * 2), 6, 6);
        g.fillOval(7, -19 - (int) (step * 2), 6, 6);
        g.setColor(OVERALLS);
        g.fillRoundRect(-8, -23, 16, 14, 5, 5);
        drawHead(g, farmer.getDirection());
        g.translate(0, bob + lift);
    }

    private static void drawHead(Graphics2D g, Direction direction) {
        g.setColor(HAIR);
        g.fillOval(-10, -42, 20, 20);
        if (direction != Direction.UP) {
            g.setColor(SKIN);
            int faceX = direction == Direction.DOWN ? -8 : -5;
            g.fillOval(faceX, -39, 16, 16);
            g.setColor(UiStyle.INK);
            if (direction == Direction.DOWN) {
                g.fillOval(-4, -32, 2, 4);
                g.fillOval(3, -32, 2, 4);
                g.setStroke(new BasicStroke(1f));
                g.drawArc(-3, -30, 6, 4, 200, 140);
            } else {
                g.fillOval(5, -32, 2, 4);
            }
        }
        g.setColor(HAT.darker());
        g.fillOval(-15, -40, 30, 9);
        g.setColor(HAT);
        g.fillOval(-15, -41, 30, 8);
        g.fillRoundRect(-8, -48, 16, 11, 8, 8);
        g.setColor(SHIRT);
        g.fillRect(-8, -40, 16, 2);
    }

    private static void drawHeldTool(Graphics2D g, Farmer farmer, double swing) {
        ItemStack selected = farmer.getInventory().getSelectedStack();
        if (selected == null || farmer.getDirection() == Direction.UP && swing <= 0) {
            return;
        }
        Graphics2D hand = (Graphics2D) g.create();
        hand.translate(10, -16);
        if (selected.getItem() instanceof Tool) {
            hand.rotate(-0.9 + (1 - swing) * swing * 6);
            ItemPainter.draw(hand, selected.getItem(), -4, -20, 24);
        } else {
            ItemPainter.draw(hand, selected.getItem(), -6, -8, 16);
        }
        hand.dispose();
    }

    /** Draws a vehicle facing right, on top of the farmer's legs. */
    public static void drawVehicle(Graphics2D g, FarmLevel level) {
        switch (level) {
            case HUT:
                g.setColor(new Color(164, 106, 58));
                g.fillRoundRect(-19, -16, 38, 11, 4, 4);
                g.setColor(new Color(110, 68, 36));
                g.drawRoundRect(-19, -16, 38, 11, 4, 4);
                drawWheel(g, -9, -3, 6);
                drawWheel(g, 10, -3, 6);
                break;
            case COTTAGE:
                g.setColor(new Color(40, 140, 130));
                g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawPolyline(new int[]{-14, -4, 10, -2, -14}, new int[]{-5, -15, -15, -4, -5}, 5);
                g.drawLine(10, -15, 14, -5);
                g.drawLine(10, -15, 9, -22);
                drawWheel(g, -14, -5, 7);
                drawWheel(g, 14, -5, 7);
                break;
            case HOUSE:
                g.setColor(new Color(202, 58, 42));
                g.fillRoundRect(-6, -21, 28, 14, 5, 5);
                g.fillRoundRect(-20, -17, 18, 10, 5, 5);
                g.setColor(new Color(60, 56, 60));
                g.fillRect(14, -30, 3, 10);
                drawWheel(g, -11, -7, 10);
                drawWheel(g, 15, -4, 7);
                break;
            case VILLA:
                g.setColor(new Color(44, 104, 172));
                g.fillRoundRect(-27, -19, 54, 14, 6, 6);
                g.setColor(new Color(30, 76, 132));
                g.fillRect(-27, -24, 20, 6);
                g.setColor(UiStyle.GOLD);
                g.fillOval(23, -16, 5, 5);
                drawWheel(g, -16, -4, 7);
                drawWheel(g, 16, -4, 7);
                break;
        }
    }

    private static void drawWheel(Graphics2D g, int x, int y, int radius) {
        g.setColor(new Color(48, 42, 44));
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        g.setColor(new Color(204, 196, 184));
        g.fillOval(x - radius / 2, y - radius / 2, radius, radius);
    }
}
