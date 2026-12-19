package io.github.guifami.haktoo.ui;

import io.github.guifami.haktoo.domain.Question;
import io.github.guifami.haktoo.domain.Quiz;
import io.github.guifami.haktoo.domain.User;
import io.github.guifami.haktoo.ui.App.Services;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JToggleButton;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** One question at a time, with the clock always in sight. */
final class QuizScreen extends JPanel {

    private static final int REFRESH_MILLISECONDS = 250;
    private static final int THREE_LINES = 96;

    private final transient Services services;
    private final transient Tasks tasks;
    private final transient User user;
    private final transient Quiz quiz;
    private final App app;

    private final JLabel position = Look.styled(new JLabel(), "foreground: #fff; font: bold +2");
    private final JLabel clock = Look.styled(new JLabel(), "foreground: #fff; font: bold +8 $monospaced.font");
    private final JProgressBar progress = new JProgressBar(0, Quiz.SIZE);
    private final JLabel text = Look.styled(new JLabel(), "font: bold +9");
    private final ButtonGroup group = new ButtonGroup();
    private final List<JToggleButton> options = new ArrayList<>();
    private final JLabel message = Look.styled(new JLabel(" "), "foreground: #c7502a");
    private final JButton next = Look.button("Próxima", this::next);
    private final Timer timer = new Timer(REFRESH_MILLISECONDS, event -> refresh());
    private boolean finished;

    QuizScreen(App app, Services services, Tasks tasks, User user, Quiz quiz) {
        super(new BorderLayout());
        this.app = app;
        this.services = services;
        this.tasks = tasks;
        this.user = user;
        this.quiz = quiz;
        setBackground(Look.PAGE);

        var top = new JPanel(new BorderLayout());
        top.setBackground(Look.NAVY);
        top.setBorder(new EmptyBorder(18, 40, 18, 40));
        top.add(position, BorderLayout.WEST);
        top.add(clock, BorderLayout.EAST);
        var header = new JPanel(new BorderLayout());
        header.add(top);
        header.add(Look.styled(progress, "arc: 0; foreground: #c7502a"), BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        var answers = new JPanel(new GridLayout(Question.OPTIONS, 1, 0, 12));
        answers.setOpaque(false);
        for (var index = 0; index < Question.OPTIONS; index++) {
            var option = Look.styled(new JToggleButton(),
                    "background: #fff; selectedBackground: #1a1c5e; selectedForeground: #fff; margin: 14,20,14,20;"
                            + "font: +2");
            option.setHorizontalAlignment(JToggleButton.LEFT);
            option.addActionListener(event -> next.setEnabled(true));
            group.add(option);
            options.add(option);
            answers.add(option);
        }
        var bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(message);
        bottom.add(next, BorderLayout.EAST);

        text.setPreferredSize(new Dimension(0, THREE_LINES));
        text.setVerticalAlignment(JLabel.BOTTOM);
        var body = new JPanel(new BorderLayout(0, 28));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(16, 120, 40, 120));
        body.add(text, BorderLayout.NORTH);
        body.add(answers);
        body.add(bottom, BorderLayout.SOUTH);
        add(body);

        showQuestion();
        refresh();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    /** Updates the clock, and ends the quiz when there is no time left. */
    void refresh() {
        var remaining = quiz.remaining();
        clock.setText("%02d:%02d".formatted(remaining.toMinutes(), remaining.toSecondsPart()));
        if (remaining.isZero() && !finished) {
            finish("O tempo acabou.");
        }
    }

    private void next() {
        if (finished) {
            finish("");
            return;
        }
        var isLast = quiz.isLast();
        quiz.answer(options.indexOf(options.stream().filter(JToggleButton::isSelected).findFirst().orElseThrow()));
        if (isLast) {
            finish("");
        } else {
            showQuestion();
        }
    }

    private void showQuestion() {
        var question = quiz.current();
        position.setText("Pergunta " + question.number() + " de " + Quiz.SIZE);
        progress.setValue(question.number());
        text.setText("<html>" + escape(question.text()) + "</html>");
        for (var index = 0; index < Question.OPTIONS; index++) {
            options.get(index).setText((char) ('A' + index) + "   " + question.options().get(index));
        }
        group.clearSelection();
        next.setEnabled(false);
        next.setText(quiz.isLast() ? "Enviar respostas" : "Próxima");
    }

    private void finish(String reason) {
        finished = true;
        next.setEnabled(false);
        options.forEach(option -> option.setEnabled(false));
        tasks.run(() -> services.classroom().finish(quiz),
                result -> app.showResults(services, user,
                        (reason + " Você acertou " + result.score() + " de " + Quiz.SIZE + ".").strip()),
                exception -> {
                    message.setText("Não foi possível guardar o resultado.");
                    next.setText("Tentar de novo");
                    next.setEnabled(true);
                });
    }

    /** The text of a question can have "&lt;", and the label understands HTML. */
    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;");
    }
}
