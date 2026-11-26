package es.uvigo.markpredictor.event;

import es.uvigo.markpredictor.external.ServicioCorreo;
import es.uvigo.markpredictor.model.EventType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CorreoObserverTest {

    /** Servicio de correo falso: en vez de enviar, guarda el asunto. */
    static class FakeCorreo extends ServicioCorreo {
        String asunto;

        @Override
        public boolean enviarCorreo(String destinatario, String asunto, String cuerpo) {
            this.asunto = asunto;
            return true;
        }
    }

    private AcademicEvent nota(double grade) {
        return new AcademicEvent(EventType.CALIFICACION_REGISTRADA, 1L, "Ana", "Nota", "Algoritmos",
                "2025/2026", grade, LocalDateTime.now());
    }

    @Test
    void avisaCuandoHayUnSuspenso() {
        FakeCorreo correo = new FakeCorreo();
        new CorreoObserver(correo).onEvent(nota(3.5));
        assertEquals("Suspenso de Ana", correo.asunto);
    }

    @Test
    void noAvisaSiAprueba() {
        FakeCorreo correo = new FakeCorreo();
        new CorreoObserver(correo).onEvent(nota(7));
        assertNull(correo.asunto);
    }
}
