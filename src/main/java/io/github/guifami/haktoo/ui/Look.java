package io.github.guifami.haktoo.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import java.awt.Color;
import java.awt.Image;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Colors, fonts and the small parts that every screen uses. The colors come from the panda. */
public final class Look {

    static final Color NAVY = new Color(0x1a1c5e);
    /** Lighter than the hat of the panda, so it stays visible. */
    static final Color BRAND = new Color(0x3a3fa6);
    static final Color PAGE = new Color(0xf1f2f9);
    static final Color MUTED = new Color(0x5a5e80);

    private Look() {
    }

    public static void install() {
        FlatInterFont.install();
        FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);
        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@accentColor", "#c7502a",
                "@background", "#ffffff",
                "@foreground", "#1a1c5e",
                "defaultFont", "15",
                "Component.arc", "12",
                "Button.arc", "12",
                "TextComponent.arc", "12",
                "Component.focusWidth", "2"));
        FlatLightLaf.setup();
    }

    /** The mascot. Its big pixels stay sharp because the size only grows or shrinks by whole pixels. */
    public static ImageIcon panda(int size) {
        var image = new ImageIcon(Look.class.getResource("/haktoo/panda.png")).getImage();
        return new ImageIcon(image.getScaledInstance(size, size, Image.SCALE_AREA_AVERAGING));
    }

    static JLabel title(String text) {
        return styled(new JLabel(text), "font: bold +14");
    }

    static JLabel subtitle(String text) {
        return styled(new JLabel(text), "font: bold +4");
    }

    /** Text that goes to the next line when it does not fit. */
    static JLabel paragraph(String text) {
        return styled(new JLabel("<html>" + text + "</html>"), "foreground: #5a5e80");
    }

    static JButton button(String text, Runnable action) {
        return button(text, action,
                "background: #1a1c5e; foreground: #fff; hoverBackground: #2b2f8a; borderWidth: 0;"
                        + "disabledBackground: #c9cbdd; disabledText: #5a5e80; font: bold; margin: 10,20,10,20");
    }

    static JButton link(String text, Runnable action) {
        var link = button(text, action, "foreground: #c7502a; borderWidth: 0; background: null; margin: 6,8,6,8");
        link.setContentAreaFilled(false);
        return link;
    }

    /** Asks for a second click, for what cannot be undone. */
    static JButton confirmButton(String text, String question, Runnable action) {
        var button = button(text, null,
                "foreground: #c7502a; borderColor: #c7502a; background: #fff; margin: 9,19,9,19");
        button.addActionListener(event -> {
            if (button.getText().equals(question)) {
                button.setText(text);
                action.run();
            } else {
                button.setText(question);
            }
        });
        return button;
    }

    static JPanel card(JComponent content) {
        var card = new JPanel(new java.awt.BorderLayout());
        card.setBorder(new EmptyBorder(28, 32, 28, 32));
        card.add(content);
        return styled(card, "arc: 20; background: #fff");
    }

    static <T extends JComponent> T styled(T component, String style) {
        component.putClientProperty(FlatClientProperties.STYLE, style);
        return component;
    }

    private static JButton button(String text, Runnable action, String style) {
        var button = styled(new JButton(text), style);
        if (action != null) {
            button.addActionListener(event -> action.run());
        }
        return button;
    }
}
