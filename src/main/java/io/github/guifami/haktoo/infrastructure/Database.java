package io.github.guifami.haktoo.infrastructure;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.Flyway;

/** Runs SQL. Values never enter the text of a command, only its parameters. */
public final class Database implements AutoCloseable {

    private final HikariDataSource source;

    /** Connects and creates or updates the tables. */
    public Database(String url, String user, String password) {
        var config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(4);
        source = new HikariDataSource(config);
        Flyway.configure().dataSource(source).load().migrate();
    }

    <T> List<T> query(Row<T> row, String sql, Object... parameters) {
        return run(sql, parameters, statement -> {
            try (var rows = statement.executeQuery()) {
                var found = new ArrayList<T>();
                while (rows.next()) {
                    found.add(row.read(rows));
                }
                return found;
            }
        });
    }

    void update(String sql, Object... parameters) {
        run(sql, parameters, PreparedStatement::executeUpdate);
    }

    @Override
    public void close() {
        source.close();
    }

    private <T> T run(String sql, Object[] parameters, Command<T> command) {
        try (var connection = source.getConnection(); var statement = connection.prepareStatement(sql)) {
            for (var index = 0; index < parameters.length; index++) {
                statement.setObject(index + 1, parameters[index]);
            }
            return command.run(statement);
        } catch (SQLException exception) {
            throw new IllegalStateException("The database did not answer", exception);
        }
    }

    @FunctionalInterface
    interface Row<T> {
        T read(ResultSet row) throws SQLException;
    }

    @FunctionalInterface
    private interface Command<T> {
        T run(PreparedStatement statement) throws SQLException;
    }
}
