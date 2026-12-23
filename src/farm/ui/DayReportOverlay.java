package farm.ui;

import farm.item.ItemStack;
import farm.system.DayReport;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

/** The itemized earnings of the day that just ended. */
public class DayReportOverlay extends Overlay {
    private static final Rectangle START = new Rectangle(PANEL.x + 190, PANEL.y + 440, 240, 38);
    private static final int MAX_LINES = 8;

    private final DayReport report;

    public DayReportOverlay(FarmScreen farm, DayReport report) {
        super(farm);
        this.report = report;
    }

    @Override
    protected String getTitle() {
        return "Day Summary";
    }

    @Override
    protected void drawContent(Graphics2D g) {
        int left = PANEL.x + 40;
        int right = PANEL.x + PANEL.width - 40;
        int y = PANEL.y + 84;
        g.setFont(UiStyle.BOLD);
        g.setColor(UiStyle.INK);
        if (report.getSoldItems().isEmpty()) {
            g.drawString("Nothing was shipped today.", left, y);
            y += 26;
        }
        int shown = 0;
        int hiddenTotal = 0;
        for (ItemStack stack : report.getSoldItems()) {
            int value = stack.getItem().getSellPrice() * stack.getQuantity();
            if (shown++ >= MAX_LINES) {
                hiddenTotal += value;
                continue;
            }
            ItemPainter.draw(g, stack.getItem(), left, y - 18, 24);
            g.drawString(stack.getItem().getName() + "  " + stack.getQuantity() + " x "
                    + stack.getItem().getSellPrice() + "g", left + 34, y);
            UiStyle.drawRight(g, value + "g", right, y);
            y += 27;
        }
        if (hiddenTotal > 0) {
            g.drawString("Other items", left + 34, y);
            UiStyle.drawRight(g, hiddenTotal + "g", right, y);
            y += 27;
        }
        g.setColor(UiStyle.WOOD);
        g.drawLine(left, y - 14, right, y - 14);
        g.setFont(UiStyle.TITLE);
        g.setColor(UiStyle.GREEN);
        g.drawString("Total", left, y + 14);
        UiStyle.drawRight(g, report.getTotalEarnings() + "g", right, y + 14);
        y += 42;
        g.setFont(UiStyle.NORMAL);
        g.setColor(UiStyle.INK_SOFT);
        for (String line : report.getNews()) {
            g.drawString(line, left, y);
            y += 19;
        }
        UiStyle.drawButton(g, START, "Start the new day", true, START.contains(mouse));
    }

    @Override
    protected void click(Point point) {
        if (START.contains(point)) {
            close();
        }
    }

    @Override
    public void keyPressed(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_ENTER) {
            close();
        } else {
            super.keyPressed(event);
        }
    }
}
