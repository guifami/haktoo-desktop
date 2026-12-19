package io.github.guifami.haktoo.infrastructure;

import io.github.guifami.haktoo.application.port.Questions;
import io.github.guifami.haktoo.domain.Question;
import java.util.List;

public final class MySqlQuestions implements Questions {

    private final Database database;

    public MySqlQuestions(Database database) {
        this.database = database;
    }

    @Override
    public List<Question> all() {
        return database.query(
                row -> new Question(
                        row.getInt("number"),
                        row.getString("text"),
                        List.of(row.getString("option_a"), row.getString("option_b"),
                                row.getString("option_c"), row.getString("option_d")),
                        row.getInt("answer")),
                "SELECT * FROM questions ORDER BY number");
    }

    @Override
    public void save(Question question) {
        var options = question.options();
        database.update("REPLACE INTO questions VALUES (?, ?, ?, ?, ?, ?, ?)",
                question.number(), question.text(),
                options.get(0), options.get(1), options.get(2), options.get(3), question.answer());
    }

    @Override
    public void remove(int number) {
        database.update("DELETE FROM questions WHERE number = ?", number);
    }
}
