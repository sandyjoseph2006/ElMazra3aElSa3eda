package farm.ui;

import farm.item.Inventory;
import farm.item.ItemStack;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;

/** Drag-and-drop between inventory slots, shared by the hotbar and the backpack window. */
public class SlotDragger {
    private static final int NOTHING = -1;

    private final Inventory inventory;
    private int draggedSlot = NOTHING;

    public SlotDragger(Inventory inventory) {
        this.inventory = inventory;
    }

    public void start(int slot) {
        draggedSlot = slot >= 0 && inventory.getStack(slot) != null ? slot : NOTHING;
    }

    /** Drops on a slot, or cancels the drag if the slot is -1. */
    public void drop(int slot) {
        if (draggedSlot != NOTHING && slot >= 0 && slot != draggedSlot) {
            inventory.swap(draggedSlot, slot);
        }
        draggedSlot = NOTHING;
    }

    public boolean isDragging(int slot) {
        return draggedSlot == slot;
    }

    public void draw(Graphics2D g, Point mouse) {
        if (draggedSlot != NOTHING) {
            ItemStack stack = inventory.getStack(draggedSlot);
            if (stack != null) {
                ItemPainter.drawStack(g, stack, new Rectangle(mouse.x - 24, mouse.y - 24, 48, 48));
            }
        }
    }
}
