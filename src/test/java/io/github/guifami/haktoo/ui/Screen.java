package io.github.guifami.haktoo.ui;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.guifami.haktoo.InMemory;
import java.awt.Component;
import java.awt.Container;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.swing.AbstractButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Uses the program as a person would, by the texts on the screen. */
final class Screen {

    final InMemory memory = new InMemory();
    final App app;

    Screen() {
        this(false);
    }

    Screen(boolean offline) {
        Look.install();
        memory.offline = offline;
        app = new App(this::connect, new ImmediateTasks());
    }

    /** Enters with an account that exists. */
    Screen logIn(String name) {
        return type("Usuário", name).type("Senha", InMemory.PASSWORD).click("Entrar");
    }

    Screen type(String field, String text) {
        field(field).setText(text);
        return this;
    }

    Screen click(String text) {
        var button = button(text);
        assertThat(button.isEnabled()).as(text + " is enabled").isTrue();
        button.doClick(0);
        return this;
    }

    AbstractButton button(String text) {
        return all(AbstractButton.class)
                .filter(button -> Objects.equals(button.getText(), text)).findFirst()
                .orElseThrow(() -> new AssertionError("There is no button " + text + " in " + texts()));
    }

    JTextField field(String name) {
        return all(JTextField.class).filter(field -> name.equals(field.getName())).findFirst()
                .orElseThrow(() -> new AssertionError("There is no field " + name + " in " + texts()));
    }

    <T extends Component> T first(Class<T> type) {
        return all(type).findFirst().orElseThrow();
    }

    /** What the labels say, without the HTML. */
    String texts() {
        return String.join("\n", all(JLabel.class)
                .map(JLabel::getText).filter(Objects::nonNull).map(text -> text.replaceAll("<[^>]+>", "")).toList());
    }

    List<List<Object>> rows() {
        var model = first(JTable.class).getModel();
        return java.util.stream.IntStream.range(0, model.getRowCount())
                .mapToObj(row -> Stream.of(0, 1, 2, 3).map(column -> model.getValueAt(row, column)).toList())
                .toList();
    }

    private <T extends Component> Stream<T> all(Class<T> type) {
        return all(app).filter(type::isInstance).map(type::cast);
    }

    private static Stream<Component> all(Container container) {
        return Arrays.stream(container.getComponents()).flatMap(component ->
                Stream.concat(Stream.of(component), component instanceof Container inside ? all(inside) : Stream.of()));
    }

    private App.Services connect() {
        memory.teacher();
        return new App.Services(memory.accounts, memory.classroom);
    }

    private static final class ImmediateTasks implements Tasks {

        @Override
        public <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onFailure) {
            T value;
            try {
                value = work.call();
            } catch (Exception exception) {
                onFailure.accept(exception);
                return;
            }
            onSuccess.accept(value);
        }
    }
}
