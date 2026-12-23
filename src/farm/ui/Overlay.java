package farm.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;

/** A window on top of the farm, such as a shop. Time stops while one is open. */
public abstract class Overlay extends Screen {
    protected static final Rectangle PANEL = new Rectangle(170, 78, 620, 500);
    private static final Rectangle CLOSE = new Rectangle(PANEL.x + PANEL.width - 52, PANEL.y + 20, 32, 32);

    protected final FarmScreen farm;
    protected Point mouse = new Point();

    protected Overlay(FarmScreen farm) {
        this.farm = farm;
    }

    protected abstract String getTitle();

    protected abstract void drawContent(Graphics2D g);

    /** Called for clicks that are not on the close button. */
    protected void click(Point point) {
    }

    @Override
    public final void draw(Graphics2D g) {
        g.setColor(new Color(20, 12, 6, 130));
        g.fillRect(0, 0, UiStyle.WIDTH, UiStyle.HEIGHT);
        UiStyle.drawPanel(g, PANEL);
        g.setFont(UiStyle.TITLE);
        g.setColor(UiStyle.INK);
        g.drawString(getTitle(), PANEL.x + 28, PANEL.y + 45);
        g.setColor(CLOSE.contains(mouse) ? UiStyle.RED.brighter() : UiStyle.RED);
        g.fillRoundRect(CLOSE.x, CLOSE.y, CLOSE.width, CLOSE.height, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(UiStyle.BOLD);
        UiStyle.drawCentered(g, "X", CLOSE.x + 16, CLOSE.y + 22);
        drawContent(g);
    }

    @Override
    public void mousePressed(Point point) {
        if (CLOSE.contains(point)) {
            close();
        } else {
            click(point);
        }
    }

    @Override
    public void mouseMoved(Point point) {
        mouse = point;
    }

    @Override
    public void keyPressed(KeyEvent event) {
        if (event.getKeyCode() == KeyEvent.VK_ESCAPE || event.getKeyCode() == KeyEvent.VK_E) {
            close();
        }
    }

    protected void close() {
        farm.closeOverlay();
    }
}
