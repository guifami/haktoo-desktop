package io.github.guifami.haktoo.ui;

import io.github.guifami.haktoo.domain.InvalidDataException;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Fields, one below the other, with a message and a button that waits for the work to finish. */
final class Form extends JPanel {

    private static final String FAILURE = "Algo deu errado. Confira se o banco e o e-mail estão no ar e tente de novo.";

    private static final String FIELD = "margin: 7,10,7,10";

    private final transient Tasks tasks;
    private final JLabel message = Look.paragraph("");
    private JButton submit;

    Form(Tasks tasks) {
        super(new GridBagLayout());
        this.tasks = tasks;
        setOpaque(false);
        Look.styled(message, "foreground: #c7502a");
    }

    /** Puts the component in the next line. */
    Form line(JComponent component, int spaceAbove) {
        return add(component, spaceAbove, GridBagConstraints.HORIZONTAL);
    }

    JTextField text(String label) {
        return Look.styled(field(label, new JTextField(24)), FIELD);
    }

    JPasswordField password(String label) {
        var field = field(label, new JPasswordField(24));
        return Look.styled(field, FIELD + "; showRevealButton: true");
    }

    /**
     * The button does the work, and then the consumer shows what comes next.
     *
     * @param request reads the fields in the thread of the window and gives the work for the other thread
     */
    <T> Form submit(String text, Supplier<Callable<T>> request, Consumer<T> onSuccess) {
        submit = Look.button(text, () -> {
            submit.setEnabled(false);
            message.setText("");
            tasks.run(request.get(), value -> {
                submit.setEnabled(true);
                onSuccess.accept(value);
            }, this::fail);
        });
        return line(message, 10).line(submit, 10);
    }

    /** The same as pressing the button. */
    void submit() {
        submit.doClick();
    }

    Form link(String text, Runnable action) {
        return add(Look.link(text, action), 6, GridBagConstraints.NONE);
    }

    void show(String text) {
        message.setText("<html>" + text + "</html>");
    }

    void fail(Exception exception) {
        submit.setEnabled(true);
        show(exception instanceof InvalidDataException ? exception.getMessage() : FAILURE);
    }

    private <T extends JTextField> T field(String label, T field) {
        var name = new JLabel(label);
        name.setLabelFor(field);
        field.setName(label);
        field.addActionListener(event -> submit());
        line(name, 14).line(field, 5);
        return field;
    }

    private Form add(JComponent component, int spaceAbove, int fill) {
        var position = new GridBagConstraints();
        position.gridx = 0;
        position.weightx = 1;
        position.fill = fill;
        position.insets = new Insets(spaceAbove, 0, 0, 0);
        add(component, position);
        return this;
    }
}
