package io.github.guifami.haktoo;

import io.github.guifami.haktoo.ui.App;
import io.github.guifami.haktoo.ui.BackgroundTasks;
import io.github.guifami.haktoo.ui.Look;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Opens the window. */
public final class Haktoo {

    private Haktoo() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Look.install();
            var services = new ServicesFactory(System.getenv());
            var frame = new JFrame("Haktoo");
            frame.setIconImage(Look.panda(128).getImage());
            frame.setContentPane(new App(services, new BackgroundTasks()));
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setMinimumSize(new Dimension(900, 640));
            frame.setSize(1100, 740);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
