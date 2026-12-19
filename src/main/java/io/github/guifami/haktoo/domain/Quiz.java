package io.github.guifami.haktoo.domain;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** A quiz being answered: goes from question to question, never back, until the last one or the end of the time. */
public final class Quiz {

    public static final int SIZE = 10;
    public static final Duration TIME_LIMIT = Duration.ofMinutes(10);

    private final User user;
    private final String studentName;
    private final String course;
    private final List<Question> questions;
    private final Clock clock;
    private final Instant deadline;
    private int position;
    private int score;

    public Quiz(User user, String studentName, String course, List<Question> questions, Clock clock) {
        this.user = user;
        this.studentName = Rules.text("Nome completo", studentName, 100);
        this.course = Rules.text("Curso", course, 50);
        Rules.check(questions.size() == SIZE, "O quiz ainda não tem " + SIZE + " perguntas.");
        this.questions = List.copyOf(questions);
        this.clock = clock;
        this.deadline = clock.instant().plus(TIME_LIMIT);
    }

    public Question current() {
        return questions.get(position);
    }

    public boolean isLast() {
        return position == SIZE - 1;
    }

    /** Counts the answer and goes to the next question. An answer after the end of the time does not count. */
    public void answer(int option) {
        if (!isTimeOver() && option == current().answer()) {
            score++;
        }
        if (!isLast()) {
            position++;
        }
    }

    public Duration remaining() {
        var remaining = Duration.between(clock.instant(), deadline);
        return remaining.isNegative() ? Duration.ZERO : remaining;
    }

    public boolean isTimeOver() {
        return remaining().isZero();
    }

    public Result result() {
        return new Result(user, studentName, course, score, clock.instant());
    }
}
