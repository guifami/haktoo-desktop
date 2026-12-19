package io.github.guifami.haktoo.application.port;

public interface Passwords {

    String hash(String password);

    boolean matches(String password, String hash);
}
