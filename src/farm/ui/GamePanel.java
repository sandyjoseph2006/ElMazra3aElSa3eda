package farm.ui;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

/** Runs the game loop and passes drawing and input to the current screen. */
public class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int FRAME_MILLIS = 16;
    private static final double LONGEST_FRAME = 0.1;

    private transient Screen screen;
    private long lastFrame = System.nanoTime();

    public GamePanel() {
        setPreferredSize(new Dimension(UiStyle.WIDTH, UiStyle.HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        screen = new TitleScreen(this);
        addInputListeners();
    }

    public void start() {
        requestFocusInWindow();
        new Timer(FRAME_MILLIS, event -> nextFrame()).start();
    }

    private void nextFrame() {
        long now = System.nanoTime();
        double seconds = Math.min(LONGEST_FRAME, (now - lastFrame) / 1e9);
        lastFrame = now;
        screen.update(seconds);
        repaint();
    }

    public void showScreen(Screen newScreen) {
        screen = newScreen;
    }

    public Screen getScreen() {
        return screen;
    }

    /** The game is drawn at one fixed size and scaled to fit the window. */
    private double getScale() {
        return Math.min(getWidth() / (double) UiStyle.WIDTH, getHeight() / (double) UiStyle.HEIGHT);
    }

    private Point toGamePoint(MouseEvent event) {
        double scale = getScale();
        double left = (getWidth() - UiStyle.WIDTH * scale) / 2;
        double top = (getHeight() - UiStyle.HEIGHT * scale) / 2;
        return new Point((int) ((event.getX() - left) / scale), (int) ((event.getY() - top) / scale));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        double scale = getScale();
        g.translate((getWidth() - UiStyle.WIDTH * scale) / 2, (getHeight() - UiStyle.HEIGHT * scale) / 2);
        g.scale(scale, scale);
        g.clipRect(0, 0, UiStyle.WIDTH, UiStyle.HEIGHT);
        screen.draw(g);
        g.dispose();
    }

    private void addInputListeners() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                screen.keyPressed(event);
            }

            @Override
            public void keyReleased(KeyEvent event) {
                screen.keyReleased(event);
            }
        });
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                requestFocusInWindow();
                screen.mousePressed(toGamePoint(event));
            }

            @Override
            public void mouseReleased(MouseEvent event) {
                screen.mouseReleased(toGamePoint(event));
            }

            @Override
            public void mouseMoved(MouseEvent event) {
                screen.mouseMoved(toGamePoint(event));
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                screen.mouseMoved(toGamePoint(event));
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent event) {
                screen.mouseWheel(event.getWheelRotation());
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                screen.releaseAllKeys();
            }
        });
    }
}
