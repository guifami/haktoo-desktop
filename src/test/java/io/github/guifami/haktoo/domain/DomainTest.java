package io.github.guifami.haktoo.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.guifami.haktoo.InMemory;
import java.time.Duration;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DomainTest {

    private static final List<String> OPTIONS = List.of("a", "b", "c", "d");

    private final InMemory.TestClock clock = new InMemory.TestClock();
    private final User user = new User(1, "ana", "ana@example.com", "22.00001-0", "hash", false);

    @Test
    void textsLoseTheSpacesAroundThem() {
        assertThat(new User(1, " ana ", " ana@example.com ", " 1 ", "hash", false))
                .isEqualTo(new User(1, "ana", "ana@example.com", "1", "hash", false));
    }

    @ParameterizedTest
    @CsvSource(textBlock = """
            '',  ana@example.com, 1,           Preencha o campo Usuário.
            ana, '  ',            1,           Preencha o campo E-mail.
            ana, ana@example.com, 12345678901, O campo RA aceita no máximo 10 caracteres.
            ana, ana.example.com, 1,           Informe um e-mail válido.
            """)
    void userNeedsValidData(String name, String email, String enrollment, String message) {
        assertThatThrownBy(() -> new User(0, name, email, enrollment, "hash", false))
                .isInstanceOf(InvalidDataException.class).hasMessage(message);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 11})
    void quizHasNoPlaceForOtherNumbers(int number) {
        assertThatThrownBy(() -> new Question(number, "?", OPTIONS, 0)).hasMessage("O quiz tem apenas 10 perguntas.");
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 4})
    void questionNeedsARightOption(int answer) {
        assertThatThrownBy(() -> new Question(1, "?", OPTIONS, answer)).hasMessage("Marque a alternativa correta.");
    }

    @Test
    void optionsOfAQuestionAreDifferent() {
        assertThatThrownBy(() -> new Question(1, "?", List.of("a", "b", "c", " a "), 0))
                .hasMessage("As quatro alternativas precisam ser diferentes.");
    }

    @Test
    void everyRightAnswerCounts() {
        var quiz = quiz();

        IntStream.range(0, Quiz.SIZE).forEach(position -> {
            assertThat(quiz.current().number()).isEqualTo(position + 1);
            assertThat(quiz.isLast()).isEqualTo(position == Quiz.SIZE - 1);
            quiz.answer(position % 2);
        });

        assertThat(quiz.result())
                .isEqualTo(new Result(user, "Ana Souza", "Computação", Quiz.SIZE / 2, clock.instant()));
    }

    @Test
    void answerDoesNotCountAfterTheEndOfTheTime() {
        var quiz = quiz();
        assertThat(quiz.remaining()).isEqualTo(Quiz.TIME_LIMIT);

        clock.advance(Quiz.TIME_LIMIT.minusSeconds(1));
        assertThat(quiz.isTimeOver()).isFalse();
        quiz.answer(0);
        clock.advance(Duration.ofSeconds(1));
        quiz.answer(0);
        clock.advance(Duration.ofHours(1));

        assertThat(quiz.isTimeOver()).isTrue();
        assertThat(quiz.remaining()).isZero();
        assertThat(quiz.result().score()).isEqualTo(1);
    }

    @Test
    void quizNeedsEveryQuestion() {
        assertThatThrownBy(() -> new Quiz(user, "Ana", "Computação", List.of(InMemory.question(1)), clock))
                .hasMessage("O quiz ainda não tem 10 perguntas.");
    }

    private Quiz quiz() {
        var questions = IntStream.rangeClosed(1, Quiz.SIZE).mapToObj(InMemory::question).toList();
        return new Quiz(user, " Ana Souza ", "Computação", questions, clock);
    }
}
