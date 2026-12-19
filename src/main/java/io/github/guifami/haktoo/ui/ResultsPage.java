package io.github.guifami.haktoo.ui;

import io.github.guifami.haktoo.application.Classroom;
import io.github.guifami.haktoo.domain.Quiz;
import io.github.guifami.haktoo.domain.Result;
import io.github.guifami.haktoo.domain.User;
import java.awt.BorderLayout;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

final class ResultsPage extends JPanel {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final int[] WIDTHS = {220, 110, 240, 90, 150};

    private final transient Classroom classroom;
    private final transient Tasks tasks;
    private final transient User user;
    private final JLabel title = Look.title("Resultados");
    private final DefaultTableModel table =
            new DefaultTableModel(new String[] {"Nome", "RA", "Curso", "Acertos", "Data"}, 0);

    ResultsPage(Classroom classroom, Tasks tasks, User user, String message) {
        super(new BorderLayout(0, 20));
        this.classroom = classroom;
        this.tasks = tasks;
        this.user = user;
        setOpaque(false);

        var top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title);
        if (!message.isEmpty()) {
            title.setText(message);
        }
        if (user.teacher()) {
            top.add(Look.confirmButton("Apagar resultados", "Clique de novo para apagar tudo", this::clear),
                    BorderLayout.EAST);
        }
        add(top, BorderLayout.NORTH);

        var view = Look.styled(new JTable(table), "rowHeight: 40; showHorizontalLines: true");
        view.setDefaultEditor(Object.class, null);
        view.setFillsViewportHeight(true);
        for (var column = 0; column < WIDTHS.length; column++) {
            view.getColumnModel().getColumn(column).setPreferredWidth(WIDTHS[column]);
        }
        add(Look.card(new JScrollPane(view)));
        load();
    }

    private void load() {
        tasks.run(() -> classroom.resultsFor(user), this::show, this::fail);
    }

    private void clear() {
        tasks.run(() -> {
            classroom.clearResults(user);
            return List.<Result>of();
        }, this::show, this::fail);
    }

    private void show(List<Result> results) {
        table.setRowCount(0);
        for (var result : results) {
            table.addRow(new Object[] {
                    result.studentName(), result.user().enrollment(), result.course(),
                    result.score() + " de " + Quiz.SIZE,
                    DATE.format(result.finishedAt().atZone(ZoneId.systemDefault()))});
        }
    }

    private void fail(Exception exception) {
        title.setText("Não foi possível falar com o banco.");
    }
}
