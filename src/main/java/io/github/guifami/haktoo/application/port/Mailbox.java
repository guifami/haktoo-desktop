package io.github.guifami.haktoo.application.port;

import io.github.guifami.haktoo.domain.User;

public interface Mailbox {

    void sendRecoveryCode(User user, String code);
}
