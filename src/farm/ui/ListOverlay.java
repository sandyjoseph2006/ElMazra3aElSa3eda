package farm.ui;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;

/** Base for every window that is a list of rows with buttons. Subclasses only supply the rows. */
public abstract class ListOverlay extends Overlay {
    private static final int VISIBLE_ROWS = 6;
    private static final int ROW_HEIGHT = 62;
    private static final int FIRST_ROW_Y = PANEL.y + 88;
    private static final int BUTTON_WIDTH = 92;

    private int firstVisible;

    protected ListOverlay(FarmScreen farm) {
        super(farm);
    }

    protected abstract List<ListRow> createRows();

    protected String getEmptyText() {
        return "Nothing here yet.";
    }

    protected String getSubtitle() {
        return "You have " + farm.getWorld().getFarmer().getGold() + "g";
    }

    @Override
    protected void drawContent(Graphics2D g) {
        List<ListRow> rows = createRows();
        limitScroll(rows.size());
        g.setFont(UiStyle.NORMAL);
        g.setColor(UiStyle.INK_SOFT);
        g.drawString(getSubtitle(), PANEL.x + 28, PANEL.y + 70);
        if (rows.isEmpty()) {
            g.setFont(UiStyle.BOLD);
            UiStyle.drawCentered(g, getEmptyText(), PANEL.x + PANEL.width / 2, PANEL.y + 250);
        }
        int last = Math.min(rows.size(), firstVisible + VISIBLE_ROWS);
        for (int i = firstVisible; i < last; i++) {
            drawRow(g, rows.get(i), FIRST_ROW_Y + (i - firstVisible) * ROW_HEIGHT);
        }
        if (rows.size() > VISIBLE_ROWS) {
            g.setFont(UiStyle.NORMAL);
            g.setColor(UiStyle.INK_SOFT);
            UiStyle.drawCentered(g, "Scroll to see more (" + (firstVisible + 1) + "-" + last + " of "
                    + rows.size() + ")", PANEL.x + PANEL.width / 2, PANEL.y + PANEL.height - 20);
        }
    }

    private void drawRow(Graphics2D g, ListRow row, int y) {
        g.setColor(UiStyle.PAPER_DARK);
        g.fillRoundRect(PANEL.x + 22, y, PANEL.width - 44, ROW_HEIGHT - 6, 10, 10);
        int textX = PANEL.x + 36;
        if (row.getIcon() != null) {
            ItemPainter.draw(g, row.getIcon(), PANEL.x + 32, y + 8, 40);
            textX = PANEL.x + 84;
        }
        g.setFont(UiStyle.BOLD);
        g.setColor(UiStyle.INK);
        g.drawString(row.getTitle(), textX, y + 24);
        g.setFont(UiStyle.NORMAL);
        g.setColor(UiStyle.INK_SOFT);
        g.drawString(row.getDetail(), textX, y + 43);
        for (int i = 0; i < row.getButtons().size(); i++) {
            Rectangle area = getButtonArea(row, i, y);
            ListRow.RowButton button = row.getButtons().get(i);
            UiStyle.drawButton(g, area, button.getLabel(), button.isEnabled(), area.contains(mouse));
        }
    }

    private Rectangle getButtonArea(ListRow row, int index, int y) {
        int fromRight = row.getButtons().size() - index;
        return new Rectangle(PANEL.x + PANEL.width - 28 - fromRight * (BUTTON_WIDTH + 6), y + 11, BUTTON_WIDTH, 34);
    }

    @Override
    protected void click(Point point) {
        List<ListRow> rows = createRows();
        limitScroll(rows.size());
        int last = Math.min(rows.size(), firstVisible + VISIBLE_ROWS);
        for (int i = firstVisible; i < last; i++) {
            int y = FIRST_ROW_Y + (i - firstVisible) * ROW_HEIGHT;
            for (int b = 0; b < rows.get(i).getButtons().size(); b++) {
                ListRow.RowButton button = rows.get(i).getButtons().get(b);
                if (button.isEnabled() && getButtonArea(rows.get(i), b, y).contains(point)) {
                    button.press();
                    return;
                }
            }
        }
    }

    @Override
    public void mouseWheel(int steps) {
        firstVisible += steps;
    }

    private void limitScroll(int rowCount) {
        firstVisible = Math.max(0, Math.min(firstVisible, rowCount - VISIBLE_ROWS));
    }
}
