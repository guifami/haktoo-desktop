package io.github.guifami.haktoo.infrastructure;

import io.github.guifami.haktoo.application.port.Results;
import io.github.guifami.haktoo.domain.Result;
import io.github.guifami.haktoo.domain.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public final class MySqlResults implements Results {

    private static final String SELECT = "SELECT * FROM results JOIN users ON users.id = user_id ";
    private static final String NEWEST_FIRST = "ORDER BY finished_at DESC, results.id DESC";

    private final Database database;

    public MySqlResults(Database database) {
        this.database = database;
    }

    @Override
    public List<Result> all() {
        return database.query(MySqlResults::read, SELECT + NEWEST_FIRST);
    }

    @Override
    public List<Result> of(User user) {
        return database.query(MySqlResults::read, SELECT + "WHERE user_id = ? " + NEWEST_FIRST, user.id());
    }

    @Override
    public void add(Result result) {
        database.update(
                "INSERT INTO results (user_id, student_name, course, score, finished_at) VALUES (?, ?, ?, ?, ?)",
                result.user().id(), result.studentName(), result.course(), result.score(),
                Timestamp.from(result.finishedAt()));
    }

    @Override
    public void clear() {
        database.update("DELETE FROM results");
    }

    private static Result read(ResultSet row) throws SQLException {
        return new Result(MySqlUsers.read(row), row.getString("student_name"), row.getString("course"),
                row.getInt("score"), row.getTimestamp("finished_at").toInstant());
    }
}
