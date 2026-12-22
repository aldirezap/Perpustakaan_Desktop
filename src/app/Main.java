package app;

import app.ui.LoginFrame;
import app.ui.kit.Theme;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.init();
            new LoginFrame().setVisible(true);
        });
    }
}
