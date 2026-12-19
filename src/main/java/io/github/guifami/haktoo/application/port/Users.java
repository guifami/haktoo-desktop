package io.github.guifami.haktoo.application.port;

import io.github.guifami.haktoo.domain.User;
import java.util.Optional;

public interface Users {

    Optional<User> findByName(String name);

    Optional<User> findByEnrollment(String enrollment);

    void add(User user);

    void changePassword(User user, String passwordHash);
}
