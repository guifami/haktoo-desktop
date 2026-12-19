package io.github.guifami.haktoo;

import io.github.guifami.haktoo.application.Accounts;
import io.github.guifami.haktoo.application.Classroom;
import io.github.guifami.haktoo.infrastructure.Database;
import io.github.guifami.haktoo.infrastructure.MySqlQuestions;
import io.github.guifami.haktoo.infrastructure.MySqlResults;
import io.github.guifami.haktoo.infrastructure.MySqlUsers;
import io.github.guifami.haktoo.infrastructure.Pbkdf2Passwords;
import io.github.guifami.haktoo.infrastructure.Settings;
import io.github.guifami.haktoo.infrastructure.SmtpMailbox;
import io.github.guifami.haktoo.ui.App;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.Map;
import java.util.concurrent.Callable;

/** Connects to the database and puts the parts together. */
final class ServicesFactory implements Callable<App.Services> {

    private final Settings settings;

    ServicesFactory(Map<String, String> environment) {
        settings = Settings.from(environment);
    }

    @Override
    public App.Services call() {
        var clock = Clock.systemDefaultZone();
        var database = new Database(
                settings.databaseUrl(), settings.databaseUser(), settings.databasePassword());
        var mailbox = new SmtpMailbox(settings.mailHost(), settings.mailPort(), settings.mailFrom());
        var accounts = new Accounts(
                new MySqlUsers(database), new Pbkdf2Passwords(), mailbox, new SecureRandom(), clock);
        accounts.createTeacher("professor", settings.mailFrom(), settings.teacherPassword());
        return new App.Services(
                accounts, new Classroom(new MySqlQuestions(database), new MySqlResults(database), clock));
    }
}
