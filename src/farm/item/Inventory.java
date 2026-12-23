package farm.item;

/** The farmer's slots. The first 10 are the hotbar and the rest are the backpack. */
public class Inventory {
    public static final int HOTBAR_SIZE = 10;
    public static final int SIZE = 30;

    private final ItemStack[] slots = new ItemStack[SIZE];
    private int selectedSlot;

    /**
     * Adds items to an existing stack or to the first empty slot.
     *
     * @return false if there is no room, in which case nothing changes
     */
    public boolean add(Item item, int quantity) {
        if (item.isStackable()) {
            int existing = findSlot(item.getId());
            if (existing >= 0) {
                slots[existing].add(quantity);
                return true;
            }
        }
        for (int i = 0; i < SIZE; i++) {
            if (slots[i] == null) {
                slots[i] = new ItemStack(item, quantity);
                return true;
            }
        }
        return false;
    }

    /** Removes items, or returns false and changes nothing if there are not enough. */
    public boolean remove(String itemId, int quantity) {
        int slot = findSlot(itemId);
        if (slot < 0 || slots[slot].getQuantity() < quantity) {
            return false;
        }
        slots[slot].add(-quantity);
        if (slots[slot].getQuantity() == 0) {
            slots[slot] = null;
        }
        return true;
    }

    public int count(String itemId) {
        int slot = findSlot(itemId);
        return slot < 0 ? 0 : slots[slot].getQuantity();
    }

    public boolean hasRoomFor(Item item) {
        if (item.isStackable() && findSlot(item.getId()) >= 0) {
            return true;
        }
        for (ItemStack stack : slots) {
            if (stack == null) {
                return true;
            }
        }
        return false;
    }

    /** Swaps two slots. This is what drag-and-drop does. */
    public void swap(int first, int second) {
        ItemStack held = slots[first];
        slots[first] = slots[second];
        slots[second] = held;
    }

    private int findSlot(String itemId) {
        for (int i = 0; i < SIZE; i++) {
            if (slots[i] != null && slots[i].getItem().getId().equals(itemId)) {
                return i;
            }
        }
        return -1;
    }

    public ItemStack getStack(int slot) {
        return slots[slot];
    }

    public void setStack(int slot, ItemStack stack) {
        slots[slot] = stack;
    }

    public ItemStack getSelectedStack() {
        return slots[selectedSlot];
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    public void select(int slot) {
        if (slot >= 0 && slot < HOTBAR_SIZE) {
            selectedSlot = slot;
        }
    }
}
