package farm.ui;

import farm.item.Item;

import java.util.ArrayList;
import java.util.List;

/** One line of a list window: an icon, two texts and up to two buttons. */
public class ListRow {
    private final Item icon;
    private final String title;
    private final String detail;
    private final List<RowButton> buttons = new ArrayList<>();

    public ListRow(Item icon, String title, String detail) {
        this.icon = icon;
        this.title = title;
        this.detail = detail;
    }

    public ListRow withButton(String label, boolean enabled, Runnable action) {
        buttons.add(new RowButton(label, enabled, action));
        return this;
    }

    public Item getIcon() {
        return icon;
    }

    public String getTitle() {
        return title;
    }

    public String getDetail() {
        return detail;
    }

    public List<RowButton> getButtons() {
        return buttons;
    }

    /** A button and what it does. */
    public static class RowButton {
        private final String label;
        private final boolean enabled;
        private final Runnable action;

        RowButton(String label, boolean enabled, Runnable action) {
            this.label = label;
            this.enabled = enabled;
            this.action = action;
        }

        public String getLabel() {
            return label;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void press() {
            action.run();
        }
    }
}
