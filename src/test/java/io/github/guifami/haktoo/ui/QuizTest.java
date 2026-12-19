package io.github.guifami.haktoo.ui;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.guifami.haktoo.domain.Question;
import io.github.guifami.haktoo.domain.Quiz;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class QuizTest {

    private final Screen screen = new Screen();

    @BeforeEach
    void logIn() {
        screen.memory.student();
        screen.logIn("ana");
    }

    @Test
    void scoreAppearsAfterTheLastQuestion() {
        start();
        for (var number = 1; number < Quiz.SIZE; number++) {
            assertThat(screen.texts()).contains("Pergunta " + number + " de 10", "10:00");
            assertThat(screen.button("Próxima").isEnabled()).isFalse();
            screen.click(number == 1 ? "B   errada" : "A   certa").click("Próxima");
        }
        screen.click("A   certa").click("Enviar respostas");

        assertThat(screen.texts()).contains("Você acertou 9 de 10.");
        assertThat(screen.rows()).containsExactly(List.of("Ana Souza", "22.00001-0", "Computação", "9 de 10"));
    }

    @Test
    void quizEndsWithTheTime() {
        start();
        screen.click("A   certa").click("Próxima");
        var quiz = screen.first(QuizScreen.class);

        screen.memory.clock.advance(Quiz.TIME_LIMIT.minusSeconds(61));
        quiz.refresh();
        assertThat(screen.texts()).contains("01:01");
        screen.memory.clock.advance(Quiz.TIME_LIMIT);
        quiz.refresh();

        assertThat(screen.texts()).contains("O tempo acabou. Você acertou 1 de 10.");
    }

    @Test
    void resultIsNotLostWhenTheDatabaseFails() {
        start();
        screen.memory.offline = true;
        screen.memory.clock.advance(Quiz.TIME_LIMIT);
        var quiz = screen.first(QuizScreen.class);
        quiz.refresh();
        quiz.refresh();
        assertThat(screen.texts()).contains("Não foi possível guardar o resultado.");

        screen.memory.offline = false;
        screen.click("Tentar de novo");

        assertThat(screen.texts()).contains("Você acertou 0 de 10.");
        assertThat(screen.memory.results).hasSize(1);
    }

    @Test
    void clockOnlyRunsWhileTheScreenIsOpen() throws InterruptedException {
        start();
        var quiz = screen.first(QuizScreen.class);
        screen.memory.clock.advance(Quiz.TIME_LIMIT);

        quiz.addNotify();
        for (var wait = 0; wait < 100 && screen.memory.results.isEmpty(); wait++) {
            Thread.sleep(50);
        }
        quiz.removeNotify();

        assertThat(screen.memory.results).hasSize(1);
    }

    @Test
    void questionCanHaveHtmlInItsText() {
        screen.memory.questions.put(1, new Question(1, "O que faz <b> & <i>?", List.of("a", "b", "c", "d"), 0));

        start();

        assertThat(screen.texts()).contains("O que faz &lt;b> &amp; &lt;i>?");
    }

    @Test
    void quizDoesNotStartIncomplete() {
        screen.memory.questions.remove(7);

        start();

        assertThat(screen.texts()).contains("O quiz ainda não tem 10 perguntas.");
    }

    private void start() {
        screen.type("Nome completo", "Ana Souza").type("Curso", "Computação").click("Começar");
    }
}
