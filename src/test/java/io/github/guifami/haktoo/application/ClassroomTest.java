package io.github.guifami.haktoo.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.guifami.haktoo.InMemory;
import org.junit.jupiter.api.Test;

class ClassroomTest {

    private final InMemory memory = new InMemory();
    private final Classroom classroom = memory.classroom;

    @Test
    void finishedQuizIsKept() {
        var student = memory.student();
        var quiz = classroom.start(student, "Ana Souza", "Computação");
        quiz.answer(0);

        var result = classroom.finish(quiz);

        assertThat(result.score()).isEqualTo(1);
        assertThat(classroom.resultsFor(student)).containsExactly(result);
    }

    @Test
    void onlyTheTeacherSeesEverybody() {
        var ana = memory.student();
        var bia = memory.accounts.register("bia", "bia@example.com", "2", InMemory.PASSWORD);
        classroom.finish(classroom.start(ana, "Ana", "Computação"));
        classroom.finish(classroom.start(bia, "Bia", "Design"));

        assertThat(classroom.resultsFor(bia)).singleElement().extracting("studentName").isEqualTo("Bia");
        assertThat(classroom.resultsFor(memory.teacher())).extracting("studentName").containsExactly("Bia", "Ana");
    }

    @Test
    void teacherChangesTheQuiz() {
        var teacher = memory.teacher();
        classroom.finish(classroom.start(teacher, "Prof", "Computação"));

        classroom.remove(teacher, InMemory.question(3));
        assertThat(classroom.questions(teacher)).hasSize(9);
        classroom.save(teacher, InMemory.question(3));
        assertThat(classroom.questions(teacher)).hasSize(10);
        classroom.clearResults(teacher);
        assertThat(classroom.resultsFor(teacher)).isEmpty();
    }

    @Test
    void studentCannotSeeTheAnswersOrChangeTheQuiz() {
        var student = memory.student();
        var question = InMemory.question(1);

        assertThatThrownBy(() -> classroom.questions(student)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> classroom.save(student, question)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> classroom.remove(student, question)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> classroom.clearResults(student)).isInstanceOf(IllegalStateException.class);
    }
}
