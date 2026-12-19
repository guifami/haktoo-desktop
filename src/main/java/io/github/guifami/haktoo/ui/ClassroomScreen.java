package io.github.guifami.haktoo.ui;

import io.github.guifami.haktoo.domain.User;
import io.github.guifami.haktoo.ui.App.Services;
import java.awt.BorderLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** What appears after the login: a menu at the top and one page below it. */
final class ClassroomScreen extends JPanel {

    private final transient Services services;
    private final transient Tasks tasks;
    private final transient User user;
    private final App app;
    private final JPanel page = new JPanel(new BorderLayout());

    ClassroomScreen(App app, Services services, Tasks tasks, User user) {
        super(new BorderLayout());
        this.app = app;
        this.services = services;
        this.tasks = tasks;
        this.user = user;

        var menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.X_AXIS));
        menu.setBackground(Look.NAVY);
        menu.setBorder(new EmptyBorder(10, 28, 10, 28));
        menu.add(new JLabel(Look.panda(44)));
        menu.add(Box.createHorizontalStrut(12));
        menu.add(Look.styled(new JLabel("Haktoo"), "font: bold +6; foreground: #fff"));
        menu.add(Box.createHorizontalStrut(28));
        addItem(menu, "Quiz", this::showStart);
        addItem(menu, "Resultados", () -> showResults(""));
        if (user.teacher()) {
            addItem(menu, "Perguntas", this::showQuestions);
        }
        menu.add(Box.createHorizontalGlue());
        menu.add(Look.styled(new JLabel(user.name()), "foreground: #d5d7f5"));
        menu.add(Box.createHorizontalStrut(12));
        addItem(menu, "Sair", () -> app.showLogin(services, ""));
        add(menu, BorderLayout.NORTH);

        page.setBackground(Look.PAGE);
        page.setBorder(new EmptyBorder(32, 40, 32, 40));
        add(page);
        showStart();
    }

    void showResults(String message) {
        show(new ResultsPage(services.classroom(), tasks, user, message));
    }

    private void showStart() {
        show(new StartPage(app, services, tasks, user));
    }

    private void showQuestions() {
        show(new QuestionsPage(services.classroom(), tasks, user));
    }

    private void show(JComponent content) {
        page.removeAll();
        page.add(content);
        page.revalidate();
        page.repaint();
    }

    private static void addItem(JPanel menu, String text, Runnable action) {
        menu.add(Look.styled(Look.link(text, action), "foreground: #fff; borderWidth: 0; margin: 8,14,8,14"));
    }
}
