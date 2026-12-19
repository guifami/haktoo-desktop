package io.github.guifami.haktoo.domain;

import java.util.List;

/**
 * @param number from 1 to {@link Quiz#SIZE}
 * @param answer position of the right option, starting at zero
 */
public record Question(int number, String text, List<String> options, int answer) {

    public static final int OPTIONS = 4;

    public Question {
        Rules.check(number >= 1 && number <= Quiz.SIZE, "O quiz tem apenas " + Quiz.SIZE + " perguntas.");
        text = Rules.text("Pergunta", text, 100);
        options = options.stream().map(option -> Rules.text("Alternativa", option, 70)).toList();
        Rules.check(options.stream().distinct().count() == OPTIONS, "As quatro alternativas precisam ser diferentes.");
        Rules.check(answer >= 0 && answer < OPTIONS, "Marque a alternativa correta.");
    }
}
