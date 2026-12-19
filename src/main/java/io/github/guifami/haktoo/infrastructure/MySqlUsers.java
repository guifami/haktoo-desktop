package io.github.guifami.haktoo.infrastructure;

import io.github.guifami.haktoo.application.port.Users;
import io.github.guifami.haktoo.domain.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public final class MySqlUsers implements Users {

    private final Database database;

    public MySqlUsers(Database database) {
        this.database = database;
    }

    @Override
    public Optional<User> findByName(String name) {
        return database.query(MySqlUsers::read, "SELECT * FROM users WHERE name = ?", name).stream().findFirst();
    }

    @Override
    public Optional<User> findByEnrollment(String enrollment) {
        return database.query(MySqlUsers::read, "SELECT * FROM users WHERE enrollment = ?", enrollment)
                .stream().findFirst();
    }

    @Override
    public void add(User user) {
        database.update("INSERT INTO users (name, email, enrollment, password_hash, teacher) VALUES (?, ?, ?, ?, ?)",
                user.name(), user.email(), user.enrollment(), user.passwordHash(), user.teacher());
    }

    @Override
    public void changePassword(User user, String passwordHash) {
        database.update("UPDATE users SET password_hash = ? WHERE id = ?", passwordHash, user.id());
    }

    static User read(ResultSet row) throws SQLException {
        return new User(row.getLong("users.id"), row.getString("name"), row.getString("email"),
                row.getString("enrollment"), row.getString("password_hash"), row.getBoolean("teacher"));
    }
}
