package farm;

import farm.ui.GameWindow;

import javax.swing.SwingUtilities;

/** Starts the game. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameWindow().open());
    }
}
