package farm.ui;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;

/** One full view of the game. The panel sends all input to the current screen. */
public abstract class Screen {

    public abstract void draw(Graphics2D g);

    public void update(double seconds) {
    }

    public void keyPressed(KeyEvent event) {
    }

    public void keyReleased(KeyEvent event) {
    }

    public void mousePressed(Point point) {
    }

    public void mouseReleased(Point point) {
    }

    public void mouseMoved(Point point) {
    }

    public void mouseWheel(int steps) {
    }

    /** Called when the window loses focus, so no key stays stuck down. */
    public void releaseAllKeys() {
    }

    /** Called just before the window closes. */
    public void onClose() {
    }
}
