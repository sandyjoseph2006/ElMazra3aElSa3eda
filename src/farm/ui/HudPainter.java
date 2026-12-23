package farm.ui;

import farm.item.Inventory;
import farm.item.ItemStack;
import farm.system.Calendar;
import farm.system.Objective;
import farm.system.Progress;
import farm.world.Farmer;
import farm.world.GameWorld;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

/** Draws the top bar and the hotbar. */
public final class HudPainter {
    private static final int SLOT_SIZE = 52;
    private static final int SLOT_GAP = 6;
    private static final int HOTBAR_LEFT = 193;

    private HudPainter() {
    }

    public static Rectangle getSlotArea(int slot) {
        return new Rectangle(HOTBAR_LEFT + slot * (SLOT_SIZE + SLOT_GAP), UiStyle.MAP_BOTTOM + 12,
                SLOT_SIZE, SLOT_SIZE);
    }

    /** Returns the hotbar slot under the point, or -1. */
    public static int findSlot(Point point) {
        for (int slot = 0; slot < Inventory.HOTBAR_SIZE; slot++) {
            if (getSlotArea(slot).contains(point)) {
                return slot;
            }
        }
        return -1;
    }

    public static void drawTopBar(Graphics2D g, GameWorld world) {
        g.setColor(UiStyle.WOOD_DARK);
        g.fillRect(0, 0, UiStyle.WIDTH, UiStyle.MAP_TOP);
        g.setColor(UiStyle.WOOD);
        g.fillRect(0, 0, UiStyle.WIDTH, UiStyle.MAP_TOP - 4);
        Calendar calendar = world.getCalendar();
        Farmer farmer = world.getFarmer();
        g.setFont(UiStyle.BOLD);
        g.setColor(UiStyle.PAPER);
        g.drawString(calendar.getSeason().getDisplayName() + ", Day " + calendar.getDay()
                + (calendar.isRaining() ? "  Rain" : "  Sunny"), 16, 19);
        g.setFont(UiStyle.NORMAL);
        g.drawString("Year " + calendar.getYear() + "   Level " + world.getLevel().getNumber()
                + ": " + world.getLevel().getHomeName(), 16, 37);
        g.setFont(UiStyle.TITLE);
        g.setColor(UiStyle.GOLD);
        g.drawString(world.getClock().getDisplayTime(), 212, 31);
        drawGoal(g, world.getProgress(), world);
        g.setFont(UiStyle.BOLD);
        g.setColor(UiStyle.GOLD);
        UiStyle.drawRight(g, farmer.getGold() + "g", 716, 28);
        drawEnergy(g, farmer);
    }

    private static void drawGoal(Graphics2D g, Progress progress, GameWorld world) {
        String text = world.getLevel().isLast() ? "All goals done!" : "Goals done! Upgrade at home";
        for (Objective objective : progress.getObjectives(world.getLevel())) {
            if (!progress.isComplete(objective)) {
                text = objective.getDescription() + "  " + progress.getCount(objective.getStat())
                        + "/" + objective.getTarget();
                break;
            }
        }
        g.setFont(UiStyle.NORMAL);
        g.setColor(UiStyle.PAPER_DARK);
        g.drawString("Goal (G)", 370, 19);
        g.setFont(UiStyle.BOLD);
        g.setColor(Color.WHITE);
        g.drawString(text, 370, 37);
    }

    private static void drawEnergy(Graphics2D g, Farmer farmer) {
        double fraction = (double) farmer.getEnergy() / Farmer.MAX_ENERGY;
        Color color = fraction > 0.5 ? new Color(110, 196, 78)
                : fraction > 0.2 ? new Color(238, 178, 52) : new Color(214, 70, 52);
        g.setFont(UiStyle.NORMAL);
        g.setColor(UiStyle.PAPER);
        g.drawString(farmer.isExhausted() ? "Exhausted!" : "Energy", 736, 17);
        UiStyle.drawRight(g, farmer.getEnergy() + "/" + Farmer.MAX_ENERGY, 944, 17);
        UiStyle.drawBar(g, new Rectangle(736, 23, 208, 14), fraction, color);
    }

    public static void drawHotbar(Graphics2D g, GameWorld world, SlotDragger dragger) {
        Inventory inventory = world.getFarmer().getInventory();
        g.setColor(UiStyle.WOOD_DARK);
        g.fillRect(0, UiStyle.MAP_BOTTOM, UiStyle.WIDTH, UiStyle.HEIGHT - UiStyle.MAP_BOTTOM);
        g.setColor(UiStyle.WOOD);
        g.fillRect(0, UiStyle.MAP_BOTTOM + 4, UiStyle.WIDTH, UiStyle.HEIGHT - UiStyle.MAP_BOTTOM - 4);
        for (int slot = 0; slot < Inventory.HOTBAR_SIZE; slot++) {
            Rectangle area = getSlotArea(slot);
            UiStyle.drawSlot(g, area, slot == inventory.getSelectedSlot());
            g.setFont(UiStyle.SMALL);
            g.setColor(UiStyle.INK_SOFT);
            g.drawString(String.valueOf((slot + 1) % 10), area.x + 4, area.y + 12);
            if (inventory.getStack(slot) != null && !dragger.isDragging(slot)) {
                ItemPainter.drawStack(g, inventory.getStack(slot), area);
            }
        }
        ItemStack selected = inventory.getSelectedStack();
        g.setFont(UiStyle.BOLD);
        g.setColor(UiStyle.PAPER);
        g.drawString(world.getFarmer().getName(), 16, UiStyle.MAP_BOTTOM + 34);
        g.setFont(UiStyle.NORMAL);
        g.drawString("Farming skill " + world.getFarmer().getFarmingLevel(), 16, UiStyle.MAP_BOTTOM + 53);
        g.drawString(selected == null ? "Empty hand" : selected.getItem().getName(), 786, UiStyle.MAP_BOTTOM + 34);
        g.drawString("H: help   I: backpack", 786, UiStyle.MAP_BOTTOM + 53);
    }
}
