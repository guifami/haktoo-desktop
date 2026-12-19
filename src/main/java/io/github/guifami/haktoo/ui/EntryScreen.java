package io.github.guifami.haktoo.ui;

import java.awt.Color;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** What appears before the login: the panda on one side and a form on the other. */
final class EntryScreen extends JPanel {

    EntryScreen(Form form) {
        super(new GridLayout(1, 2));

        var brand = new Form(null);
        brand.line(centered(new JLabel(Look.panda(230))), 0);
        brand.line(centered(Look.styled(new JLabel("Haktoo"), "font: bold +34; foreground: #fff")), 24);
        brand.line(centered(Look.styled(new JLabel("O quiz da sala de aula"), "font: +4; foreground: #e3e4fa")), 4);
        add(centered(brand, Look.BRAND));
        add(centered(form, Color.WHITE));
    }

    private static JLabel centered(JLabel label) {
        label.setHorizontalAlignment(JLabel.CENTER);
        return label;
    }

    private static JPanel centered(Form form, Color background) {
        var side = new JPanel(new GridBagLayout());
        side.setBackground(background);
        side.add(form);
        return side;
    }
}
