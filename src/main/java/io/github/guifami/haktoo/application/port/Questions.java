package io.github.guifami.haktoo.application.port;

import io.github.guifami.haktoo.domain.Question;
import java.util.List;

public interface Questions {

    /** In the order of the quiz. */
    List<Question> all();

    /** Adds the question or replaces the one that has the same number. */
    void save(Question question);

    void remove(int number);
}
