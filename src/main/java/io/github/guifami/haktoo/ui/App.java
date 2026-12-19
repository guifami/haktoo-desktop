package io.github.guifami.haktoo.ui;

import io.github.guifami.haktoo.application.Accounts;
import io.github.guifami.haktoo.application.Classroom;
import io.github.guifami.haktoo.domain.Quiz;
import io.github.guifami.haktoo.domain.User;
import java.awt.BorderLayout;
import java.util.concurrent.Callable;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Everything inside the window: shows one screen at a time and knows how to go from one to another. */
public final class App extends JPanel {

    private final transient Tasks tasks;

    /** What the program does, without any screen. */
    public record Services(Accounts accounts, Classroom classroom) {
    }

    public App(Callable<Services> connect, Tasks tasks) {
        super(new BorderLayout());
        this.tasks = tasks;
        var start = new StartScreen(tasks, connect, services -> showLogin(services, ""));
        show(start);
        start.connect();
    }

    void showLogin(Services services, String message) {
        show(new EntryScreen(EntryForms.login(this, services, tasks, message)));
    }

    void showRegistration(Services services) {
        show(new EntryScreen(EntryForms.registration(this, services, tasks)));
    }

    void showRecovery(Services services) {
        show(new EntryScreen(EntryForms.recovery(this, services, tasks)));
    }

    void showCode(Services services, Accounts.Recovery recovery) {
        show(new EntryScreen(EntryForms.code(this, services, tasks, recovery)));
    }

    void showNewPassword(Services services, Accounts.Recovery recovery) {
        show(new EntryScreen(EntryForms.newPassword(this, services, tasks, recovery)));
    }

    void showClassroom(Services services, User user) {
        show(new ClassroomScreen(this, services, tasks, user));
    }

    void showQuiz(Services services, User user, Quiz quiz) {
        show(new QuizScreen(this, services, tasks, user, quiz));
    }

    /** @param message how the quiz ended */
    void showResults(Services services, User user, String message) {
        var classroom = new ClassroomScreen(this, services, tasks, user);
        classroom.showResults(message);
        show(classroom);
    }

    private void show(JComponent screen) {
        removeAll();
        add(screen);
        revalidate();
        repaint();
    }
}
