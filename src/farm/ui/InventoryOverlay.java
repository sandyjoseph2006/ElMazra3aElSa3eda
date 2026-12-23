package farm.ui;

import farm.item.Inventory;
import farm.item.ItemStack;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

/** The backpack: all 30 slots with drag-and-drop. */
public class InventoryOverlay extends Overlay {
    private static final int SLOT_SIZE = 50;
    private static final int GAP = 6;

    private final Inventory inventory;
    private final SlotDragger dragger;

    public InventoryOverlay(FarmScreen farm) {
        super(farm);
        inventory = farm.getWorld().getFarmer().getInventory();
        dragger = new SlotDragger(inventory);
    }

    @Override
    protected String getTitle() {
        return "Backpack";
    }

    private static Rectangle getSlotArea(int slot) {
        int row = slot / Inventory.HOTBAR_SIZE;
        int extraGap = row > 0 ? 26 : 0;
        return new Rectangle(PANEL.x + 33 + slot % Inventory.HOTBAR_SIZE * (SLOT_SIZE + GAP),
                PANEL.y + 106 + row * (SLOT_SIZE + GAP) + extraGap, SLOT_SIZE, SLOT_SIZE);
    }

    private static int findSlot(Point point) {
        for (int slot = 0; slot < Inventory.SIZE; slot++) {
            if (getSlotArea(slot).contains(point)) {
                return slot;
            }
        }
        return -1;
    }

    @Override
    protected void drawContent(Graphics2D g) {
        g.setFont(UiStyle.NORMAL);
        g.setColor(UiStyle.INK_SOFT);
        g.drawString("Drag items to move them. The top row is your hotbar.", PANEL.x + 28, PANEL.y + 74);
        for (int slot = 0; slot < Inventory.SIZE; slot++) {
            Rectangle area = getSlotArea(slot);
            UiStyle.drawSlot(g, area, slot == inventory.getSelectedSlot());
            if (inventory.getStack(slot) != null && !dragger.isDragging(slot)) {
                ItemPainter.drawStack(g, inventory.getStack(slot), area);
            }
        }
        drawDescription(g);
        dragger.draw(g, mouse);
    }

    private void drawDescription(Graphics2D g) {
        int slot = findSlot(mouse);
        ItemStack stack = slot < 0 ? null : inventory.getStack(slot);
        g.setColor(UiStyle.PAPER_DARK);
        g.fillRoundRect(PANEL.x + 30, PANEL.y + 340, PANEL.width - 60, 80, 10, 10);
        g.setColor(UiStyle.INK);
        g.setFont(UiStyle.BOLD);
        g.drawString(stack == null ? "Point at an item to read about it" : stack.getItem().getName(),
                PANEL.x + 48, PANEL.y + 372);
        if (stack != null) {
            g.setFont(UiStyle.NORMAL);
            g.setColor(UiStyle.INK_SOFT);
            g.drawString(stack.getItem().getDescription(), PANEL.x + 48, PANEL.y + 398);
        }
    }

    @Override
    protected void click(Point point) {
        dragger.start(findSlot(point));
    }

    @Override
    public void mouseReleased(Point point) {
        dragger.drop(findSlot(point));
    }

    @Override
    public void keyPressed(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_I) {
            close();
        } else {
            super.keyPressed(event);
        }
    }
}
