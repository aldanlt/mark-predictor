package es.uvigo.markpredictor.config;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReglasAcademicasTest {

    @Test
    void siempreDevuelveLaMismaInstancia() {
        assertSame(ReglasAcademicas.getInstance(), ReglasAcademicas.getInstance());
    }

    @Test
    void elConstructorEsPrivado() throws NoSuchMethodException {
        int modifiers = ReglasAcademicas.class.getDeclaredConstructor().getModifiers();
        assertTrue(Modifier.isPrivate(modifiers));
    }

    @Test
    void tieneLasReglas() {
        assertEquals(5.0, ReglasAcademicas.getInstance().getNotaAprobado());
        assertEquals(6, ReglasAcademicas.getInstance().getMaxAsignaturasPorCurso());
    }
}
