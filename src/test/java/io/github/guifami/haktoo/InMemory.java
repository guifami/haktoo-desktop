package io.github.guifami.haktoo;

import io.github.guifami.haktoo.application.Accounts;
import io.github.guifami.haktoo.application.Classroom;
import io.github.guifami.haktoo.application.port.Mailbox;
import io.github.guifami.haktoo.application.port.Passwords;
import io.github.guifami.haktoo.application.port.Questions;
import io.github.guifami.haktoo.application.port.Results;
import io.github.guifami.haktoo.application.port.Users;
import io.github.guifami.haktoo.domain.Question;
import io.github.guifami.haktoo.domain.Quiz;
import io.github.guifami.haktoo.domain.Result;
import io.github.guifami.haktoo.domain.User;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;

/** Everything that the program needs, without a database, an e-mail server or a real clock. */
public final class InMemory {

    public static final String CODE = "123456";
    public static final String PASSWORD = "senha-boa";

    public final List<User> users = new ArrayList<>();
    public final TreeMap<Integer, Question> questions = new TreeMap<>();
    public final List<Result> results = new ArrayList<>();
    public final List<String> mails = new ArrayList<>();
    public final TestClock clock = new TestClock();
    /** When true, the database does not answer. */
    public boolean offline;

    public final Accounts accounts =
            new Accounts(new UserList(), new PlainPasswords(), new MailList(), new FixedRandom(), clock);
    public final Classroom classroom = new Classroom(new QuestionMap(), new ResultList(), clock);

    /** The right option of every question is the first one. */
    public InMemory() {
        IntStream.rangeClosed(1, Quiz.SIZE).forEach(number -> questions.put(number, question(number)));
        accounts.createTeacher("professor", "professor@example.com", PASSWORD);
    }

    public static Question question(int number) {
        return new Question(number, "Pergunta " + number + "?", List.of("certa", "errada", "quase", "nunca"), 0);
    }

    public User student() {
        return accounts.register("ana", "ana@example.com", "22.00001-0", PASSWORD);
    }

    public User teacher() {
        return accounts.logIn("professor", PASSWORD);
    }

    private void checkOnline() {
        if (offline) {
            throw new IllegalStateException("offline");
        }
    }

    public static final class TestClock extends Clock {

        private Instant now = Instant.parse("2026-01-10T12:00:00Z");

        public void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            throw new UnsupportedOperationException();
        }
    }

    private static final class FixedRandom implements RandomGenerator {

        @Override
        public long nextLong() {
            throw new UnsupportedOperationException();
        }

        @Override
        public int nextInt(int origin, int bound) {
            return Integer.parseInt(CODE);
        }
    }

    private static final class PlainPasswords implements Passwords {

        @Override
        public String hash(String password) {
            return "hash of " + password;
        }

        @Override
        public boolean matches(String password, String hash) {
            return hash(password).equals(hash);
        }
    }

    private final class MailList implements Mailbox {

        @Override
        public void sendRecoveryCode(User user, String code) {
            mails.add(user.email() + " " + code);
        }
    }

    private final class UserList implements Users {

        @Override
        public Optional<User> findByName(String name) {
            checkOnline();
            return users.stream().filter(user -> user.name().equalsIgnoreCase(name)).findFirst();
        }

        @Override
        public Optional<User> findByEnrollment(String enrollment) {
            return users.stream().filter(user -> user.enrollment().equals(enrollment)).findFirst();
        }

        @Override
        public void add(User user) {
            users.add(with(user, users.size() + 1L, user.passwordHash()));
        }

        @Override
        public void changePassword(User user, String passwordHash) {
            users.replaceAll(found -> found.id() == user.id() ? with(found, found.id(), passwordHash) : found);
        }

        private static User with(User user, long id, String passwordHash) {
            return new User(id, user.name(), user.email(), user.enrollment(), passwordHash, user.teacher());
        }
    }

    private final class QuestionMap implements Questions {

        @Override
        public List<Question> all() {
            checkOnline();
            return List.copyOf(questions.values());
        }

        @Override
        public void save(Question question) {
            questions.put(question.number(), question);
        }

        @Override
        public void remove(int number) {
            questions.remove(number);
        }
    }

    private final class ResultList implements Results {

        @Override
        public List<Result> all() {
            checkOnline();
            return results.reversed();
        }

        @Override
        public List<Result> of(User user) {
            return all().stream().filter(result -> result.user().id() == user.id()).toList();
        }

        @Override
        public void add(Result result) {
            checkOnline();
            results.add(result);
        }

        @Override
        public void clear() {
            results.clear();
        }
    }
}
