package farm.ui;

import farm.world.Farmer;

import java.awt.Graphics2D;

/** Shown once, when the goals of the last level are done. */
public class WinOverlay extends Overlay {

    public WinOverlay(FarmScreen farm) {
        super(farm);
    }

    @Override
    protected String getTitle() {
        return "The Happy Farm!";
    }

    @Override
    protected void drawContent(Graphics2D g) {
        Farmer farmer = farm.getWorld().getFarmer();
        int centre = PANEL.x + PANEL.width / 2;
        g.setFont(UiStyle.TITLE);
        g.setColor(UiStyle.GREEN);
        UiStyle.drawCentered(g, "Well done, " + farmer.getName() + "!", centre, PANEL.y + 160);
        g.setFont(UiStyle.BOLD);
        g.setColor(UiStyle.INK);
        UiStyle.drawCentered(g, "You turned an overgrown field into El Mazra3a El Sa3eda.", centre, PANEL.y + 210);
        UiStyle.drawCentered(g, "Gold: " + farmer.getGold() + "g     Farming skill: "
                + farmer.getFarmingLevel(), centre, PANEL.y + 250);
        UiStyle.drawCentered(g, "You can keep farming for as long as you like.", centre, PANEL.y + 300);
    }
}
