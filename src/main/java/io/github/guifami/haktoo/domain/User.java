package io.github.guifami.haktoo.domain;

/**
 * @param id         zero until the database creates it
 * @param enrollment the number that the school gives to each student
 * @param teacher    can change the questions and see the results of everybody
 */
public record User(long id, String name, String email, String enrollment, String passwordHash, boolean teacher) {

    public User {
        name = Rules.text("Usuário", name, 50);
        email = Rules.text("E-mail", email, 100);
        Rules.check(email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"), "Informe um e-mail válido.");
        enrollment = Rules.text("RA", enrollment, 10);
    }
}
