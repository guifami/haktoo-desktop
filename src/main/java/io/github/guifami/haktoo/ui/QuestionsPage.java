package io.github.guifami.haktoo.ui;

import io.github.guifami.haktoo.application.Classroom;
import io.github.guifami.haktoo.domain.Question;
import io.github.guifami.haktoo.domain.Quiz;
import io.github.guifami.haktoo.domain.User;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/** The ten places of the quiz on one side, and the question of the chosen one on the other. */
final class QuestionsPage extends JPanel {

    private final transient Classroom classroom;
    private final transient Tasks tasks;
    private final transient User user;
    private final transient List<Optional<Question>> places = new ArrayList<>();
    private final DefaultListModel<String> names = new DefaultListModel<>();
    private final JList<String> list = new JList<>(names);
    private final Form form;
    private final JTextField text;
    private final List<JTextField> options = new ArrayList<>();
    private final List<JRadioButton> answers = new ArrayList<>();
    private final ButtonGroup group = new ButtonGroup();

    QuestionsPage(Classroom classroom, Tasks tasks, User user) {
        super(new BorderLayout(24, 0));
        this.classroom = classroom;
        this.tasks = tasks;
        this.user = user;
        setOpaque(false);

        form = new Form(tasks);
        text = form.text("Pergunta");
        for (var index = 0; index < Question.OPTIONS; index++) {
            var letter = (char) ('A' + index);
            options.add(form.text("Alternativa " + letter));
            var answer = new JRadioButton("A correta é a " + letter);
            answers.add(answer);
            group.add(answer);
            form.line(answer, 2);
        }
        form.submit("Salvar", this::save, message -> load(list.getSelectedIndex(), message))
                .line(Look.confirmButton("Apagar", "Clique de novo para apagar", this::remove), 8);

        list.setName("Perguntas");
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(44);
        // The list takes the width of the window, and the long texts end with "...".
        list.setFixedCellWidth(1);
        list.addListSelectionListener(event -> showSelected());
        Look.styled(list, "selectionArc: 10; cellMargins: 4,12,4,12;"
                + "selectionBackground: #e3e4fa; selectionForeground: #1a1c5e;"
                + "selectionInactiveBackground: #e3e4fa; selectionInactiveForeground: #1a1c5e");
        var places = Look.card(new JScrollPane(list));
        places.setPreferredSize(new Dimension(380, 0));
        add(places, BorderLayout.WEST);
        var scroll = Look.styled(new JScrollPane(form), "border: null");
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(Look.card(scroll));
        load(0, "");
    }

    private void load(int selected, String message) {
        tasks.run(() -> classroom.questions(user), questions -> {
            places.clear();
            names.clear();
            for (var number = 1; number <= Quiz.SIZE; number++) {
                var place = number;
                var question = questions.stream().filter(found -> found.number() == place).findFirst();
                places.add(question);
                names.addElement(number + ".  " + question.map(Question::text).orElse("(vazia)"));
            }
            list.setSelectedIndex(selected);
            form.show(message);
        }, form::fail);
    }

    private void showSelected() {
        var question = list.isSelectionEmpty() ? Optional.<Question>empty() : places.get(list.getSelectedIndex());
        form.show("");
        text.setText(question.map(Question::text).orElse(""));
        group.clearSelection();
        for (var index = 0; index < Question.OPTIONS; index++) {
            var position = index;
            options.get(index).setText(question.map(found -> found.options().get(position)).orElse(""));
            answers.get(index).setSelected(question.filter(found -> found.answer() == position).isPresent());
        }
    }

    private Callable<String> save() {
        var number = list.getSelectedIndex() + 1;
        var typedText = text.getText();
        var typedOptions = options.stream().map(JTextField::getText).toList();
        var answer = answers.indexOf(answers.stream().filter(JRadioButton::isSelected).findFirst().orElse(null));
        return () -> {
            classroom.save(user, new Question(number, typedText, typedOptions, answer));
            return "Pergunta salva.";
        };
    }

    private void remove() {
        var selected = list.getSelectedIndex();
        var place = places.get(selected);
        tasks.run(() -> {
            place.ifPresent(question -> classroom.remove(user, question));
            return "Pergunta apagada.";
        }, message -> load(selected, message), form::fail);
    }
}
