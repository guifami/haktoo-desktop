package io.github.guifami.haktoo.ui;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.guifami.haktoo.InMemory;
import javax.swing.JList;
import javax.swing.JTable;
import org.junit.jupiter.api.Test;

class TeacherTest {

    private final Screen screen = new Screen();

    @Test
    void studentHasNoTeacherButtons() {
        screen.memory.student();
        screen.logIn("ana").click("Resultados");

        assertThat(screen.texts()).contains("Resultados");
        assertThatThrownBy(() -> screen.button("Perguntas")).isInstanceOf(AssertionError.class);
        assertThatThrownBy(() -> screen.button("Apagar resultados")).isInstanceOf(AssertionError.class);
    }

    @Test
    void resultsAreErasedWithTwoClicks() {
        var student = screen.memory.student();
        screen.memory.classroom.finish(screen.memory.classroom.start(student, "Ana Souza", "Computação"));
        screen.logIn("professor").click("Resultados");
        assertThat(screen.rows()).hasSize(1);
        assertThat(screen.first(JTable.class).editCellAt(0, 0)).isFalse();

        screen.click("Apagar resultados");
        assertThat(screen.rows()).hasSize(1);
        screen.click("Clique de novo para apagar tudo");

        assertThat(screen.rows()).isEmpty();
        assertThat(screen.memory.results).isEmpty();
    }

    @Test
    void resultsPageSaysThatTheDatabaseFailed() {
        screen.logIn("professor");
        screen.memory.offline = true;

        screen.click("Resultados");

        assertThat(screen.texts()).contains("Não foi possível falar com o banco.");
    }

    @Test
    void questionIsChanged() {
        screen.logIn("professor").click("Perguntas");
        assertThat(screen.field("Pergunta").getText()).isEqualTo("Pergunta 1?");
        assertThat(screen.button("A correta é a A").isSelected()).isTrue();

        select(2);
        screen.type("Pergunta", "Quanto é 2 + 2?").type("Alternativa B", "4").click("A correta é a B").click("Salvar");

        assertThat(screen.texts()).contains("Pergunta salva.");
        assertThat(screen.first(JList.class).getSelectedValue()).isEqualTo("3.  Quanto é 2 + 2?");
        assertThat(screen.memory.questions.get(3).answer()).isEqualTo(1);
    }

    @Test
    void emptyPlaceWaitsForAQuestion() {
        screen.logIn("professor").click("Perguntas");
        select(1);
        screen.click("Apagar").click("Clique de novo para apagar");
        assertThat(screen.texts()).contains("Pergunta apagada.");
        assertThat(screen.memory.questions).doesNotContainKey(2);
        assertThat(screen.first(JList.class).getSelectedValue()).isEqualTo("2.  (vazia)");

        screen.type("Pergunta", "Nova?").type("Alternativa A", "a").type("Alternativa B", "b")
                .type("Alternativa C", "c").type("Alternativa D", "d").click("Salvar");
        assertThat(screen.texts()).contains("Marque a alternativa correta.");
        screen.click("A correta é a D").click("Salvar");

        assertThat(screen.memory.questions.get(2).options()).containsExactly("a", "b", "c", "d");
        assertThat(screen.memory.questions.get(2)).isNotEqualTo(InMemory.question(2));
    }

    private void select(int index) {
        screen.first(JList.class).setSelectedIndex(index);
    }
}
