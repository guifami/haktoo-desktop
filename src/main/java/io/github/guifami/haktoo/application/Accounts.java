package io.github.guifami.haktoo.application;

import io.github.guifami.haktoo.application.port.Mailbox;
import io.github.guifami.haktoo.application.port.Passwords;
import io.github.guifami.haktoo.application.port.Users;
import io.github.guifami.haktoo.domain.InvalidDataException;
import io.github.guifami.haktoo.domain.Rules;
import io.github.guifami.haktoo.domain.User;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.random.RandomGenerator;

public final class Accounts {

    private static final int MINIMUM_PASSWORD = 8;
    private static final int MAXIMUM_PASSWORD = 50;

    private final Users users;
    private final Passwords passwords;
    private final Mailbox mailbox;
    private final RandomGenerator random;
    private final Clock clock;

    public Accounts(Users users, Passwords passwords, Mailbox mailbox, RandomGenerator random, Clock clock) {
        this.users = users;
        this.passwords = passwords;
        this.mailbox = mailbox;
        this.random = random;
        this.clock = clock;
    }

    /** Nobody registers as a teacher: that account comes from the settings. */
    public User register(String name, String email, String enrollment, String password) {
        return add(name, email, enrollment, password, false);
    }

    /** Creates the account of the teacher in the first time that the program opens. */
    public void createTeacher(String name, String email, String password) {
        if (users.findByName(name).isEmpty()) {
            add(name, email, "PROF", password, true);
        }
    }

    public User logIn(String name, String password) {
        return users.findByName(name.strip())
                .filter(user -> passwords.matches(password, user.passwordHash()))
                .orElseThrow(() -> new InvalidDataException("Usuário ou senha incorretos."));
    }

    /** Sends a code to the e-mail of the account. */
    public Recovery recover(String enrollment, String email) {
        var user = users.findByEnrollment(enrollment.strip())
                .filter(found -> found.email().equalsIgnoreCase(email.strip()))
                .orElseThrow(() -> new InvalidDataException("O RA e o e-mail não são da mesma conta."));
        var code = String.valueOf(random.nextInt(100_000, 1_000_000));
        mailbox.sendRecoveryCode(user, code);
        return new Recovery(user, code, clock.instant().plus(Recovery.VALIDITY));
    }

    private User add(String name, String email, String enrollment, String password, boolean teacher) {
        checkPassword(password);
        var user = new User(0, name, email, enrollment, passwords.hash(password), teacher);
        Rules.check(users.findByName(user.name()).isEmpty(), "Este nome de usuário já existe.");
        Rules.check(users.findByEnrollment(user.enrollment()).isEmpty(), "Este RA já está cadastrado.");
        users.add(user);
        return users.findByName(user.name()).orElseThrow();
    }

    private static void checkPassword(String password) {
        Rules.check(password.length() >= MINIMUM_PASSWORD && password.length() <= MAXIMUM_PASSWORD,
                "A senha deve ter de " + MINIMUM_PASSWORD + " a " + MAXIMUM_PASSWORD + " caracteres.");
    }

    /** A request for a new password, waiting for the code of the e-mail. */
    public final class Recovery {

        static final Duration VALIDITY = Duration.ofMinutes(15);
        private static final int ATTEMPTS = 5;

        private final User user;
        private final String code;
        private final Instant deadline;
        private int attempts;
        private boolean confirmed;

        private Recovery(User user, String code, Instant deadline) {
            this.user = user;
            this.code = code;
            this.deadline = deadline;
        }

        public void confirm(String typed) {
            attempts++;
            Rules.check(attempts <= ATTEMPTS && clock.instant().isBefore(deadline),
                    "Este código não vale mais. Peça outro.");
            Rules.check(code.equals(typed.strip()), "Código incorreto.");
            confirmed = true;
        }

        public void changePassword(String password) {
            if (!confirmed) {
                throw new IllegalStateException("The code was not confirmed");
            }
            checkPassword(password);
            users.changePassword(user, passwords.hash(password));
        }
    }
}
