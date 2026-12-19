package io.github.guifami.haktoo.domain;

import java.time.Instant;

/** How somebody did in a quiz. */
public record Result(User user, String studentName, String course, int score, Instant finishedAt) {
}
