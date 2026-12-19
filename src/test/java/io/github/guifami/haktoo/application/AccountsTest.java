package io.github.guifami.haktoo.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.guifami.haktoo.InMemory;
import io.github.guifami.haktoo.domain.InvalidDataException;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class AccountsTest {

    private final InMemory memory = new InMemory();
    private final Accounts accounts = memory.accounts;

    @Test
    void whoRegistersIsAStudentAndCanLogIn() {
        var student = memory.student();

        assertThat(student.teacher()).isFalse();
        assertThat(student.passwordHash()).isNotEqualTo(InMemory.PASSWORD);
        assertThat(accounts.logIn(" ana ", InMemory.PASSWORD)).isEqualTo(student);
    }

    /** In the first version, whoever chose a name and a password that start with "admin" became the administrator. */
    @Test
    void nameDoesNotMakeATeacher() {
        assertThat(accounts.register("admin", "admin@example.com", "1", "admin-123").teacher()).isFalse();
    }

    @Test
    void teacherIsCreatedOnlyOnce() {
        accounts.createTeacher("professor", "outro@example.com", "outra-senha");

        assertThat(memory.users).hasSize(1);
        assertThat(memory.teacher().teacher()).isTrue();
    }

    @ParameterizedTest
    @CsvSource({"ana, errada-123", "ninguem, senha-boa"})
    void loginDoesNotSayWhatIsWrong(String name, String password) {
        memory.student();

        assertThatThrownBy(() -> accounts.logIn(name, password)).hasMessage("Usuário ou senha incorretos.");
    }

    @ParameterizedTest
    @CsvSource({"Ana, 2, Este nome de usuário já existe.", "bia, 22.00001-0, Este RA já está cadastrado."})
    void nameAndEnrollmentAreUnique(String name, String enrollment, String message) {
        memory.student();

        assertThatThrownBy(() -> accounts.register(name, "x@example.com", enrollment, InMemory.PASSWORD))
                .isInstanceOf(InvalidDataException.class).hasMessage(message);
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234567", "123456789012345678901234567890123456789012345678901"})
    void passwordHasALimitedSize(String password) {
        assertThatThrownBy(() -> accounts.register("bia", "bia@example.com", "2", password))
                .hasMessage("A senha deve ter de 8 a 50 caracteres.");
    }

    @Test
    void codeOfTheEmailAllowsANewPassword() {
        memory.student();

        var recovery = accounts.recover(" 22.00001-0 ", " ANA@example.com ");
        assertThat(memory.mails).containsExactly("ana@example.com " + InMemory.CODE);
        recovery.confirm(" " + InMemory.CODE + " ");
        assertThatThrownBy(() -> recovery.changePassword("curta")).hasMessageContaining("8 a 50");
        recovery.changePassword("senha-nova");

        assertThat(accounts.logIn("ana", "senha-nova").name()).isEqualTo("ana");
        assertThatThrownBy(() -> accounts.logIn("ana", InMemory.PASSWORD)).hasMessageContaining("incorretos");
    }

    @Test
    void passwordOnlyChangesAfterTheCode() {
        memory.student();
        var recovery = accounts.recover("22.00001-0", "ana@example.com");

        assertThatThrownBy(() -> recovery.confirm("000000")).hasMessage("Código incorreto.");
        assertThatThrownBy(() -> recovery.changePassword("senha-nova")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void codeStopsWorkingAfterFiveMistakes() {
        memory.student();
        var recovery = accounts.recover("22.00001-0", "ana@example.com");

        for (var attempt = 0; attempt < 5; attempt++) {
            assertThatThrownBy(() -> recovery.confirm("000000")).hasMessage("Código incorreto.");
        }
        assertThatThrownBy(() -> recovery.confirm(InMemory.CODE)).hasMessage("Este código não vale mais. Peça outro.");
    }

    @Test
    void codeExpires() {
        memory.student();
        var recovery = accounts.recover("22.00001-0", "ana@example.com");

        memory.clock.advance(Duration.ofMinutes(15));

        assertThatThrownBy(() -> recovery.confirm(InMemory.CODE)).hasMessage("Este código não vale mais. Peça outro.");
    }

    @ParameterizedTest
    @CsvSource({"22.00001-0, outra@example.com", "0, ana@example.com"})
    void enrollmentAndEmailBelongToTheSameAccount(String enrollment, String email) {
        memory.student();

        assertThatThrownBy(() -> accounts.recover(enrollment, email))
                .hasMessage("O RA e o e-mail não são da mesma conta.");
        assertThat(memory.mails).isEmpty();
    }
}
