package io.github.guifami.haktoo.ui;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.guifami.haktoo.InMemory;
import org.junit.jupiter.api.Test;

class EntryTest {

    private final Screen screen = new Screen();

    @Test
    void programWaitsForTheDatabase() {
        var waiting = new Screen(true);
        assertThat(waiting.texts()).contains("Algo deu errado", "docker compose up");

        waiting.memory.offline = false;
        waiting.click("Tentar de novo");

        assertThat(waiting.texts()).contains("Entre com a sua conta");
    }

    @Test
    void wrongPasswordIsExplained() {
        screen.type("Usuário", "professor").type("Senha", "errada").click("Entrar");

        assertThat(screen.texts()).contains("Usuário ou senha incorretos.");
        assertThat(screen.button("Entrar").isEnabled()).isTrue();
    }

    @Test
    void enterKeySendsTheForm() {
        screen.type("Usuário", "professor").type("Senha", InMemory.PASSWORD);

        screen.field("Senha").postActionEvent();

        assertThat(screen.texts()).contains("Olá, professor!");
    }

    @Test
    void newStudentGoesStraightToTheQuiz() {
        screen.click("Ainda não tem uma conta? Cadastre-se")
                .type("Usuário", "bia").type("E-mail", "bia@example.com").type("RA", "2")
                .type("Senha", "curta").click("Cadastrar");
        assertThat(screen.texts()).contains("A senha deve ter de 8 a 50 caracteres.");

        screen.type("Senha", InMemory.PASSWORD).click("Cadastrar");

        assertThat(screen.texts()).contains("Olá, bia!");
    }

    @Test
    void forgottenPasswordIsReplaced() {
        screen.memory.student();

        screen.click("Esqueci a senha").type("RA", "22.00001-0").type("E-mail", "ana@example.com")
                .click("Enviar código");
        screen.type("Código", "000000").click("Continuar");
        assertThat(screen.texts()).contains("Código incorreto.");
        screen.type("Código", InMemory.CODE).click("Continuar");
        screen.type("Nova senha", "senha-nova").type("Confirme a senha", "senha-velha").click("Salvar");
        assertThat(screen.texts()).contains("As senhas são diferentes.");
        screen.type("Confirme a senha", "senha-nova").click("Salvar");

        assertThat(screen.texts()).contains("Senha alterada. Agora é só entrar.");
        screen.type("Usuário", "ana").type("Senha", "senha-nova").click("Entrar");
        assertThat(screen.texts()).contains("Olá, ana!");
    }

    @Test
    void everyFormHasAWayBack() {
        screen.memory.student();

        screen.click("Ainda não tem uma conta? Cadastre-se").click("Já tenho uma conta");
        screen.click("Esqueci a senha").click("Voltar");
        screen.click("Esqueci a senha").type("RA", "22.00001-0").type("E-mail", "ana@example.com")
                .click("Enviar código").click("Pedir outro código");
        assertThat(screen.texts()).contains("Crie outra senha");
        screen.click("Voltar").logIn("ana").click("Sair");

        assertThat(screen.texts()).contains("Entre com a sua conta");
    }
}
