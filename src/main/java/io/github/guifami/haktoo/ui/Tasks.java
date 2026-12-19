package io.github.guifami.haktoo.ui;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Runs slow work, such as talking to the database, without freezing the window. */
public interface Tasks {

    /** The two consumers run in the thread of the window. */
    <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Exception> onFailure);
}
