package io.github.guifami.haktoo.ui;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

public final class BackgroundTasks implements Tasks {

    @Override
    public <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onFailure) {
        Thread.startVirtualThread(() -> {
            try {
                var value = work.call();
                SwingUtilities.invokeLater(() -> onSuccess.accept(value));
            } catch (Exception exception) {
                SwingUtilities.invokeLater(() -> onFailure.accept(exception));
            }
        });
    }
}
