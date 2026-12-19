package io.github.guifami.haktoo.domain;

/** Something that the person can fix. The message is written for them. */
public final class InvalidDataException extends RuntimeException {

    public InvalidDataException(String message) {
        super(message);
    }
}
