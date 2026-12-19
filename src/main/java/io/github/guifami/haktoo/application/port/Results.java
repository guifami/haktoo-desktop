package io.github.guifami.haktoo.application.port;

import io.github.guifami.haktoo.domain.Result;
import io.github.guifami.haktoo.domain.User;
import java.util.List;

/** Both lists start with the newest. */
public interface Results {

    List<Result> all();

    List<Result> of(User user);

    void add(Result result);

    void clear();
}
