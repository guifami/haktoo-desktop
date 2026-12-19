package io.github.guifami.haktoo.application;

import io.github.guifami.haktoo.application.port.Questions;
import io.github.guifami.haktoo.application.port.Results;
import io.github.guifami.haktoo.domain.Question;
import io.github.guifami.haktoo.domain.Quiz;
import io.github.guifami.haktoo.domain.Result;
import io.github.guifami.haktoo.domain.User;
import java.time.Clock;
import java.util.List;

/** What each person can do after the login. */
public final class Classroom {

    private final Questions questions;
    private final Results results;
    private final Clock clock;

    public Classroom(Questions questions, Results results, Clock clock) {
        this.questions = questions;
        this.results = results;
        this.clock = clock;
    }

    public Quiz start(User user, String studentName, String course) {
        return new Quiz(user, studentName, course, questions.all(), clock);
    }

    public Result finish(Quiz quiz) {
        var result = quiz.result();
        results.add(result);
        return result;
    }

    /** The teacher sees everybody, and each student only sees what is theirs. */
    public List<Result> resultsFor(User user) {
        return user.teacher() ? results.all() : results.of(user);
    }

    public void clearResults(User user) {
        requireTeacher(user);
        results.clear();
    }

    public List<Question> questions(User user) {
        requireTeacher(user);
        return questions.all();
    }

    public void save(User user, Question question) {
        requireTeacher(user);
        questions.save(question);
    }

    public void remove(User user, Question question) {
        requireTeacher(user);
        questions.remove(question.number());
    }

    private static void requireTeacher(User user) {
        if (!user.teacher()) {
            throw new IllegalStateException("Only the teacher can do this");
        }
    }
}
