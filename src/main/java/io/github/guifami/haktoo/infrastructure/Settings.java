package io.github.guifami.haktoo.infrastructure;

import java.util.Map;

/** Values from the environment. The standard ones are those of the Docker Compose of this project. */
public record Settings(
        String databaseUrl, String databaseUser, String databasePassword,
        String mailHost, int mailPort, String mailFrom,
        String teacherPassword) {

    public static Settings from(Map<String, String> environment) {
        return new Settings(
                environment.getOrDefault("HAKTOO_DATABASE_URL", "jdbc:mysql://localhost:3310/haktoo"),
                environment.getOrDefault("HAKTOO_DATABASE_USER", "haktoo"),
                environment.getOrDefault("HAKTOO_DATABASE_PASSWORD", "haktoo"),
                environment.getOrDefault("HAKTOO_MAIL_HOST", "localhost"),
                Integer.parseInt(environment.getOrDefault("HAKTOO_MAIL_PORT", "1025")),
                environment.getOrDefault("HAKTOO_MAIL_FROM", "haktoo@example.com"),
                environment.getOrDefault("HAKTOO_TEACHER_PASSWORD", "professor"));
    }
}
