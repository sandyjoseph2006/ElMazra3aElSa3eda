package farm.ui;

import javax.swing.JFrame;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** The main window. */
public class GameWindow extends JFrame {
    private static final long serialVersionUID = 1L;

    private final GamePanel panel = new GamePanel();

    public GameWindow() {
        super("El Mazra3a El Sa3eda");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        add(panel);
        pack();
        setMinimumSize(new Dimension(640, 480));
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                panel.getScreen().onClose();
            }
        });
    }

    public void open() {
        setVisible(true);
        panel.start();
    }
}
