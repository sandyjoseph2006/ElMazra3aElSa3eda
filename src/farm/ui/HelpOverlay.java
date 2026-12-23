package farm.ui;

import java.awt.Graphics2D;

/** How to play. */
public class HelpOverlay extends Overlay {
    private static final String[][] CONTROLS = {
            {"WASD or arrows", "Walk"},
            {"1 to 0, or click", "Choose a hotbar item (drag to move it)"},
            {"Space or left click", "Use the item in your hand"},
            {"E", "Harvest, enter buildings, open the bin, fish at the river"},
            {"Q", "Eat the selected food"},
            {"V", "Ride your vehicle"},
            {"I / C / G", "Backpack / Workbench / Goals"},
            {"Hold F", "Fast-forward time"},
            {"H", "This help"},
    };

    public HelpOverlay(FarmScreen farm) {
        super(farm);
    }

    @Override
    protected String getTitle() {
        return "How to Play";
    }

    @Override
    protected void drawContent(Graphics2D g) {
        int y = PANEL.y + 88;
        for (String[] control : CONTROLS) {
            g.setFont(UiStyle.BOLD);
            g.setColor(UiStyle.GREEN);
            g.drawString(control[0], PANEL.x + 36, y);
            g.setFont(UiStyle.NORMAL);
            g.setColor(UiStyle.INK);
            g.drawString(control[1], PANEL.x + 220, y);
            y += 28;
        }
        y += 14;
        g.setFont(UiStyle.BOLD);
        g.setColor(UiStyle.INK);
        g.drawString("Your first day", PANEL.x + 36, y);
        g.setFont(UiStyle.NORMAL);
        String[] steps = {"1. Till grass with the hoe, plant parsnip seeds, then water them.",
                "2. Clear weeds, logs and rocks for wood, stone and ore.",
                "3. Sleep at home before 2:00 AM. Water your crops every day.",
                "4. Harvest, put crops in the shipping bin and sleep to get paid."};
        for (String step : steps) {
            y += 23;
            g.drawString(step, PANEL.x + 36, y);
        }
    }
}
