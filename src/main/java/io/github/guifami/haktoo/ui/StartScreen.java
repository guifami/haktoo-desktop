package io.github.guifami.haktoo.ui;

import java.awt.BorderLayout;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.JPanel;

/** Waits for the database. When it does not answer, says what to do. */
final class StartScreen extends JPanel {

    private final Form form;

    <T> StartScreen(Tasks tasks, Callable<T> connect, Consumer<T> onSuccess) {
        super(new BorderLayout());
        form = new Form(tasks)
                .line(Look.title("Abrindo..."), 0)
                .line(Look.paragraph("O banco precisa estar no ar:<br>docker compose up"), 10)
                .submit("Tentar de novo", () -> connect, onSuccess);
        add(new EntryScreen(form));
    }

    void connect() {
        form.submit();
    }
}
