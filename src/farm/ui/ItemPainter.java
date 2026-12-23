package farm.ui;

import farm.item.Item;
import farm.item.ItemCatalog;
import farm.item.ItemStack;
import farm.item.Produce;
import farm.item.Seed;
import farm.tool.Axe;
import farm.tool.Hoe;
import farm.tool.Pickaxe;
import farm.tool.Tool;
import farm.tool.ToolTier;
import farm.tool.WateringCan;
import farm.crop.CropType;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/** Draws item icons. Every icon is designed in a 32x32 box and scaled to fit. */
public final class ItemPainter {
    private static final Color HANDLE = new Color(150, 98, 54);

    private ItemPainter() {
    }

    /** Draws an item with its quantity inside a slot. */
    public static void drawStack(Graphics2D g, ItemStack stack, Rectangle slot) {
        draw(g, stack.getItem(), slot.x + 6, slot.y + 5, slot.width - 12);
        if (stack.getQuantity() > 1) {
            g.setFont(UiStyle.SMALL);
            String text = String.valueOf(stack.getQuantity());
            g.setColor(UiStyle.PAPER);
            UiStyle.drawRight(g, text, slot.x + slot.width - 3, slot.y + slot.height - 3);
            g.setColor(UiStyle.INK);
            UiStyle.drawRight(g, text, slot.x + slot.width - 4, slot.y + slot.height - 4);
        }
        if (stack.getItem() instanceof WateringCan) {
            WateringCan can = (WateringCan) stack.getItem();
            Rectangle bar = new Rectangle(slot.x + 5, slot.y + slot.height - 9, slot.width - 10, 6);
            UiStyle.drawBar(g, bar, (double) can.getWater() / can.getCapacity(), new Color(84, 170, 235));
        }
    }

    public static void draw(Graphics2D original, Item item, int x, int y, int size) {
        Graphics2D g = (Graphics2D) original.create();
        g.translate(x, y);
        g.scale(size / 32.0, size / 32.0);
        if (item instanceof Tool) {
            drawTool(g, (Tool) item);
        } else if (item instanceof Seed) {
            drawSeedPacket(g, ((Seed) item).getCropType());
        } else if (item instanceof Produce) {
            g.translate(16, 16);
            g.scale(1.15, 1.15);
            ProducePainter.draw(g, CropType.valueOf(item.getId().toUpperCase()));
        } else {
            drawOther(g, item.getId());
        }
        g.dispose();
    }

    private static Color getMetal(ToolTier tier) {
        switch (tier) {
            case COPPER:
                return new Color(214, 124, 62);
            case STEEL:
                return new Color(196, 214, 232);
            default:
                return new Color(132, 132, 138);
        }
    }

    private static void drawTool(Graphics2D g, Tool tool) {
        Color metal = getMetal(tool.getTier());
        if (tool instanceof WateringCan) {
            drawWateringCan(g, metal);
            return;
        }
        g.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(HANDLE);
        g.drawLine(7, 27, 21, 9);
        g.setColor(metal);
        Path2D head = new Path2D.Double();
        if (tool instanceof Hoe) {
            head.moveTo(17, 5);
            head.lineTo(28, 5);
            head.lineTo(31, 19);
            head.lineTo(24, 19);
            head.lineTo(24, 10);
            head.lineTo(17, 10);
        } else if (tool instanceof Axe) {
            head.moveTo(15, 7);
            head.quadTo(21, 6, 23, 2);
            head.quadTo(31, 9, 29, 19);
            head.quadTo(25, 14, 20, 14);
        } else if (tool instanceof Pickaxe) {
            head.moveTo(7, 7);
            head.quadTo(18, 1, 25, 8);
            head.quadTo(30, 16, 26, 25);
            head.quadTo(25, 15, 20, 12);
            head.quadTo(15, 7, 7, 7);
        }
        head.closePath();
        g.fill(head);
        g.setColor(metal.darker());
        g.setStroke(new BasicStroke(1.2f));
        g.draw(head);
    }

    private static void drawWateringCan(Graphics2D g, Color metal) {
        g.setColor(metal.darker());
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc(3, 8, 12, 14, 80, 200);
        g.drawLine(21, 18, 28, 9);
        g.setColor(metal);
        g.fillRoundRect(8, 11, 15, 15, 5, 5);
        g.fillOval(25, 5, 6, 7);
        g.setColor(metal.brighter());
        g.fillRoundRect(10, 13, 3, 10, 2, 2);
    }

    private static void drawSeedPacket(Graphics2D g, CropType type) {
        g.setColor(new Color(214, 188, 132));
        g.fillRoundRect(5, 3, 22, 27, 4, 4);
        g.setColor(new Color(255, 248, 224));
        g.fillRect(7, 9, 18, 18);
        g.setColor(new Color(108, 160, 74));
        g.fillRect(5, 5, 22, 4);
        Graphics2D picture = (Graphics2D) g.create();
        picture.translate(16, 18);
        picture.scale(0.62, 0.62);
        ProducePainter.draw(picture, type);
        picture.dispose();
    }

    private static void drawOther(Graphics2D g, String id) {
        switch (id) {
            case ItemCatalog.WOOD:
                drawWood(g);
                break;
            case ItemCatalog.STONE:
                drawRock(g, new Color(158, 158, 164), null);
                break;
            case ItemCatalog.COAL:
                drawRock(g, new Color(58, 56, 64), null);
                break;
            case ItemCatalog.COPPER_ORE:
                drawRock(g, new Color(142, 134, 132), new Color(226, 132, 66));
                break;
            case ItemCatalog.IRON_ORE:
                drawRock(g, new Color(124, 126, 136), new Color(218, 232, 244));
                break;
            case ItemCatalog.COPPER_BAR:
                drawMetalBar(g, new Color(222, 130, 66));
                break;
            case ItemCatalog.STEEL_BAR:
                drawMetalBar(g, new Color(178, 196, 214));
                break;
            case ItemCatalog.TILAPIA:
                drawFish(g, new Color(130, 166, 178));
                break;
            case ItemCatalog.CATFISH:
                drawFish(g, new Color(116, 98, 78));
                break;
            case ItemCatalog.SCARECROW:
                drawScarecrow(g);
                break;
            case ItemCatalog.SPRINKLER:
                drawSprinkler(g, new Color(214, 124, 62));
                break;
            case ItemCatalog.QUALITY_SPRINKLER:
                drawSprinkler(g, new Color(160, 184, 208));
                break;
            default:
                drawJuice(g, getJuiceColor(id));
                break;
        }
    }

    private static void drawWood(Graphics2D g) {
        for (int i = 0; i < 2; i++) {
            int y = 7 + i * 10;
            g.setColor(new Color(140, 88, 46));
            g.fillRoundRect(3, y, 26, 9, 8, 8);
            g.setColor(new Color(224, 180, 118));
            g.fillOval(21, y, 9, 9);
            g.setColor(new Color(166, 116, 64));
            g.drawOval(23, y + 2, 5, 5);
        }
    }

    private static void drawRock(Graphics2D g, Color color, Color specks) {
        Path2D rock = new Path2D.Double();
        rock.moveTo(4, 24);
        rock.lineTo(6, 13);
        rock.lineTo(14, 6);
        rock.lineTo(24, 9);
        rock.lineTo(29, 19);
        rock.lineTo(26, 26);
        rock.closePath();
        g.setColor(color);
        g.fill(rock);
        g.setColor(color.brighter());
        Path2D shine = new Path2D.Double();
        shine.moveTo(8, 14);
        shine.lineTo(14, 8);
        shine.lineTo(21, 10);
        shine.lineTo(14, 15);
        shine.closePath();
        g.fill(shine);
        g.setColor(color.darker());
        g.setStroke(new BasicStroke(1.3f));
        g.draw(rock);
        if (specks != null) {
            g.setColor(specks);
            g.fillOval(10, 17, 6, 5);
            g.fillOval(19, 13, 5, 5);
            g.fillOval(19, 20, 4, 4);
        }
    }

    private static void drawMetalBar(Graphics2D g, Color color) {
        Path2D top = new Path2D.Double();
        top.moveTo(8, 11);
        top.lineTo(25, 11);
        top.lineTo(29, 18);
        top.lineTo(4, 18);
        top.closePath();
        g.setColor(color.brighter());
        g.fill(top);
        g.setColor(color);
        g.fillRect(4, 18, 25, 8);
        g.setColor(color.darker());
        g.drawRect(4, 18, 25, 8);
        g.draw(top);
    }

    private static void drawFish(Graphics2D g, Color color) {
        g.setColor(color.darker());
        Path2D tail = new Path2D.Double();
        tail.moveTo(9, 16);
        tail.lineTo(2, 8);
        tail.lineTo(2, 24);
        tail.closePath();
        g.fill(tail);
        g.setColor(color);
        g.fill(new Ellipse2D.Double(6, 8, 24, 16));
        g.setColor(new Color(240, 240, 226));
        g.fill(new Ellipse2D.Double(11, 16, 16, 7));
        g.setColor(Color.BLACK);
        g.fillOval(23, 12, 3, 3);
        g.setColor(color.darker());
        g.drawArc(12, 11, 6, 9, 270, 180);
    }

    private static void drawScarecrow(Graphics2D g) {
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(HANDLE);
        g.drawLine(16, 12, 16, 31);
        g.setColor(new Color(192, 66, 52));
        g.fillRoundRect(3, 14, 26, 5, 4, 4);
        g.fillRoundRect(10, 14, 12, 11, 3, 3);
        g.setColor(new Color(240, 212, 146));
        g.fillOval(10, 3, 12, 12);
        g.setColor(new Color(214, 164, 62));
        g.fillOval(6, 3, 20, 5);
        g.fillRoundRect(11, 0, 10, 6, 4, 4);
        g.setColor(Color.BLACK);
        g.fillOval(13, 8, 2, 2);
        g.fillOval(18, 8, 2, 2);
    }

    private static void drawSprinkler(Graphics2D g, Color color) {
        g.setColor(color.darker());
        g.fillRoundRect(9, 22, 14, 6, 4, 4);
        g.fillRect(14, 12, 4, 12);
        g.setColor(color);
        g.fillRoundRect(6, 10, 20, 5, 4, 4);
        g.fillOval(12, 7, 8, 8);
        g.setColor(new Color(110, 190, 245));
        for (int[] drop : new int[][]{{2, 4}, {8, 1}, {21, 1}, {27, 4}}) {
            g.fillOval(drop[0], drop[1], 3, 4);
        }
    }

    private static Color getJuiceColor(String id) {
        switch (id) {
            case "juice_strawberry":
                return new Color(236, 74, 92);
            case "juice_tomato":
                return new Color(218, 62, 38);
            case "juice_watermelon":
                return new Color(248, 104, 104);
            case "juice_grape":
                return new Color(126, 62, 160);
            default:
                return new Color(246, 146, 42);
        }
    }

    private static void drawJuice(Graphics2D g, Color color) {
        g.setColor(new Color(236, 246, 250));
        g.fillRoundRect(8, 6, 16, 24, 5, 5);
        g.setColor(color);
        g.fillRoundRect(10, 11, 12, 17, 4, 4);
        g.setColor(new Color(255, 255, 255, 120));
        g.fillRect(12, 13, 2, 12);
        g.setColor(UiStyle.RED);
        g.setStroke(new BasicStroke(2f));
        g.drawLine(17, 12, 21, 1);
    }
}
