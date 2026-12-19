package io.github.guifami.haktoo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.testcontainers.mysql.MySQLContainer;

class ServicesFactoryTest {

    @Test
    void createsTheTeacherAndAQuizReadyToAnswer() {
        try (var mysql = new MySQLContainer("mysql:8.4")) {
            mysql.start();
            var factory = new ServicesFactory(Map.of(
                    "HAKTOO_DATABASE_URL", mysql.getJdbcUrl(),
                    "HAKTOO_DATABASE_USER", mysql.getUsername(),
                    "HAKTOO_DATABASE_PASSWORD", mysql.getPassword(),
                    "HAKTOO_TEACHER_PASSWORD", "only-for-the-test"));

            var services = factory.call();
            var teacher = services.accounts().logIn("professor", "only-for-the-test");

            assertThat(teacher.teacher()).isTrue();
            assertThat(services.classroom().start(teacher, "Professor", "Computação").isLast()).isFalse();
        }
    }
}
