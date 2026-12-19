package io.github.guifami.haktoo.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.guifami.haktoo.InMemory;
import io.github.guifami.haktoo.domain.Quiz;
import io.github.guifami.haktoo.domain.Result;
import io.github.guifami.haktoo.domain.User;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.mysql.MySQLContainer;

/** Uses a real MySQL and a real mail server, in containers. */
class InfrastructureTest {

    private static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");
    private static final GenericContainer<?> MAILPIT =
            new GenericContainer<>("axllent/mailpit:v1.35").withExposedPorts(1025, 8025);
    private static Database database;

    private final MySqlUsers users = new MySqlUsers(database);
    private final MySqlQuestions questions = new MySqlQuestions(database);
    private final MySqlResults results = new MySqlResults(database);

    @BeforeAll
    static void start() {
        MYSQL.start();
        MAILPIT.start();
        database = new Database(MYSQL.getJdbcUrl(), MYSQL.getUsername(), MYSQL.getPassword());
    }

    @AfterAll
    static void stop() {
        database.close();
        MYSQL.stop();
        MAILPIT.stop();
    }

    @BeforeEach
    void clean() {
        database.update("DELETE FROM results");
        database.update("DELETE FROM users");
    }

    @Test
    void usersAreFoundByNameAndEnrollment() {
        var user = add("ana'; DROP TABLE users; -- 🐼", "1", true);

        assertThat(users.findByName(user.name())).contains(user);
        assertThat(users.findByEnrollment("1")).contains(user);
        assertThat(users.findByName("ninguém")).isEmpty();
        assertThat(user.teacher()).isTrue();
    }

    @Test
    void passwordChangesOnlyForOneUser() {
        var ana = add("ana", "1", false);
        var bia = add("bia", "2", false);

        users.changePassword(ana, "new");

        assertThat(users.findByName("ana").orElseThrow().passwordHash()).isEqualTo("new");
        assertThat(users.findByName("bia")).contains(bia);
    }

    @Test
    void quizComesReadyAndCanChange() {
        var first = questions.all();
        assertThat(first).hasSize(Quiz.SIZE).extracting("number").isSorted();

        questions.remove(4);
        assertThat(questions.all()).hasSize(Quiz.SIZE - 1);
        questions.save(InMemory.question(4));
        questions.save(InMemory.question(5));

        assertThat(questions.all()).hasSize(Quiz.SIZE).contains(InMemory.question(4), InMemory.question(5));
        first.forEach(questions::save);
        assertThat(questions.all()).isEqualTo(first);
    }

    @Test
    void newestResultsComeFirst() {
        var ana = add("ana", "1", false);
        var bia = add("bia", "2", false);
        var older = new Result(ana, "Ana Souza", "Computação", 7, Instant.parse("2026-01-10T12:00:00Z"));
        var newer = new Result(bia, "Bia Lima", "Design", 10, Instant.parse("2026-01-11T12:00:00Z"));
        results.add(older);
        results.add(newer);

        assertThat(results.all()).containsExactly(newer, older);
        assertThat(results.of(ana)).containsExactly(older);
        results.clear();
        assertThat(results.all()).isEmpty();
    }

    @Test
    void failureInTheDatabaseIsNotHidden() {
        assertThatThrownBy(() -> database.update("DELETE FROM nothing"))
                .isInstanceOf(IllegalStateException.class).hasRootCauseInstanceOf(java.sql.SQLException.class);
    }

    @Test
    void codeArrivesByEmail() throws IOException, InterruptedException {
        mailbox(MAILPIT.getMappedPort(1025)).sendRecoveryCode(ana(), InMemory.CODE);

        var page = URI.create("http://" + MAILPIT.getHost() + ":" + MAILPIT.getMappedPort(8025) + "/view/latest.txt");
        try (var client = HttpClient.newHttpClient()) {
            var message = client.send(HttpRequest.newBuilder(page).build(), BodyHandlers.ofString()).body();
            assertThat(message).contains("Olá, ana!", "Seu código para criar outra senha é " + InMemory.CODE);
        }
    }

    @Test
    void mailServerThatDoesNotAnswerIsAFailure() {
        assertThatThrownBy(() -> mailbox(1).sendRecoveryCode(ana(), InMemory.CODE))
                .isInstanceOf(IllegalStateException.class).hasMessage("The mail server did not answer");
    }

    @Test
    void passwordIsKeptAsASaltedHash() {
        var passwords = new Pbkdf2Passwords();
        var hash = passwords.hash("senha-boa");

        assertThat(hash).doesNotContain("senha-boa").isNotEqualTo(passwords.hash("senha-boa"));
        assertThat(passwords.matches("senha-boa", hash)).isTrue();
        assertThat(passwords.matches("senha-ruim", hash)).isFalse();
        assertThatThrownBy(() -> Pbkdf2Passwords.derive("nothing", "senha-boa", new byte[16]))
                .hasMessage("This Java has no nothing");
    }

    @Test
    void environmentReplacesTheStandardSettings() {
        assertThat(Settings.from(Map.of()).mailPort()).isEqualTo(1025);
        assertThat(Settings.from(Map.of("HAKTOO_MAIL_HOST", "mail")).mailHost()).isEqualTo("mail");
    }

    private User add(String name, String enrollment, boolean teacher) {
        users.add(new User(0, name, name.substring(0, 3) + "@example.com", enrollment, "hash", teacher));
        return users.findByName(name).orElseThrow();
    }

    private static User ana() {
        return new User(1, "ana", "ana@example.com", "1", "hash", false);
    }

    private static SmtpMailbox mailbox(int port) {
        return new SmtpMailbox(MAILPIT.getHost(), port, "haktoo@example.com");
    }
}
