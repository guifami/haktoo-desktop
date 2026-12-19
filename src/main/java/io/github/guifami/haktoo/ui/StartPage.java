package io.github.guifami.haktoo.ui;

import io.github.guifami.haktoo.domain.Quiz;
import io.github.guifami.haktoo.domain.User;
import io.github.guifami.haktoo.ui.App.Services;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.JPanel;

/** The rules and the form that starts the quiz. */
final class StartPage extends JPanel {

    StartPage(App app, Services services, Tasks tasks, User user) {
        super(new GridBagLayout());
        setOpaque(false);

        var form = new Form(tasks).line(Look.title("Olá, " + user.name() + "!"), 0);
        var studentName = form.text("Nome completo");
        var course = form.text("Curso");
        form.submit("Começar",
                () -> {
                    var typedName = studentName.getText();
                    var typedCourse = course.getText();
                    return () -> services.classroom().start(user, typedName, typedCourse);
                },
                quiz -> app.showQuiz(services, user, quiz));

        var rules = new Form(tasks).line(Look.subtitle("Como funciona"), 0);
        rule(rules, "São " + Quiz.SIZE + " perguntas, e cada uma tem só uma alternativa correta.");
        rule(rules, "Você tem " + Quiz.TIME_LIMIT.toMinutes()
                + " minutos. Quando o tempo acaba, o quiz é enviado como está.");
        rule(rules, "Não dá para voltar a uma pergunta anterior.");
        rule(rules, "A pontuação aparece no final e fica guardada em Resultados.");

        var cards = new JPanel(new GridLayout(1, 2, 24, 0));
        cards.setOpaque(false);
        cards.add(Look.card(top(form)));
        cards.add(Look.card(top(rules)));
        add(cards);
    }

    private static void rule(Form rules, String text) {
        rules.line(Look.paragraph("<body style='width: 260px'>" + text), 16);
    }

    private static JPanel top(Form form) {
        var panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panel.setOpaque(false);
        panel.add(form);
        return panel;
    }
}
