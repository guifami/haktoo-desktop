package io.github.guifami.haktoo.ui;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

class BackgroundTasksTest {

    private final CompletableFuture<String> answer = new CompletableFuture<>();

    @Test
    void workLeavesTheWindowFree() throws Exception {
        new BackgroundTasks().run(
                SwingUtilities::isEventDispatchThread,
                inWindow -> answer.complete(inWindow + " " + SwingUtilities.isEventDispatchThread()),
                answer::completeExceptionally);

        assertThat(answer.get(5, TimeUnit.SECONDS)).isEqualTo("false true");
    }

    @Test
    void failureGoesBackToTheWindow() throws Exception {
        new BackgroundTasks().run(
                () -> {
                    throw new IllegalStateException("offline");
                },
                value -> answer.complete("success"),
                exception -> answer.complete(exception.getMessage() + " " + SwingUtilities.isEventDispatchThread()));

        assertThat(answer.get(5, TimeUnit.SECONDS)).isEqualTo("offline true");
    }
}
