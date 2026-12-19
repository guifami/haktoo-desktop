package io.github.guifami.haktoo.domain;

/** Checks shared by everything that a person types. */
public final class Rules {

    private Rules() {
    }

    /** @return the text without the spaces around it */
    public static String text(String field, String value, int maximumLength) {
        var text = value.strip();
        check(!text.isEmpty(), "Preencha o campo " + field + ".");
        check(text.length() <= maximumLength,
                "O campo " + field + " aceita no máximo " + maximumLength + " caracteres.");
        return text;
    }

    public static void check(boolean valid, String message) {
        if (!valid) {
            throw new InvalidDataException(message);
        }
    }
}
