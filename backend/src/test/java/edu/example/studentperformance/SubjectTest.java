package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** HT-01 · Subject: nombre y una de las tres dificultades. */
class SubjectTest {

    @Test
    void subjectCanBeCreatedWithValidData() {
        Subject subject = new Subject("Algoritmos", Difficulty.DIFICIL);
        assertEquals("Algoritmos", subject.getName());
        assertEquals(Difficulty.DIFICIL, subject.getDifficulty());
    }

    @Test
    void subjectCannotBeCreatedWithNullName() {
        assertThrows(IllegalArgumentException.class, () -> new Subject(null, Difficulty.MEDIA));
    }

    @Test
    void subjectCannotBeCreatedWithEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Subject("", Difficulty.MEDIA));
    }

    @Test
    void subjectCannotBeCreatedWithNullDifficulty() {
        assertThrows(IllegalArgumentException.class, () -> new Subject("Algoritmos", null));
    }

    @Test
    void subjectAcceptsEasyDifficulty() {
        assertEquals(Difficulty.FACIL, new Subject("Inglés", Difficulty.valueOf("FACIL")).getDifficulty());
    }

    @Test
    void subjectAcceptsMediumDifficulty() {
        assertEquals(Difficulty.MEDIA, new Subject("Bases de Datos", Difficulty.valueOf("MEDIA")).getDifficulty());
    }

    @Test
    void subjectAcceptsHardDifficulty() {
        assertEquals(Difficulty.DIFICIL, new Subject("Algoritmos", Difficulty.valueOf("DIFICIL")).getDifficulty());
    }

    @Test
    void subjectRejectsInvalidDifficulty() {
        // Solo existen FACIL, MEDIA y DIFICIL
        assertThrows(IllegalArgumentException.class, () -> new Subject("Física", Difficulty.valueOf("IMPOSIBLE")));
    }
}
