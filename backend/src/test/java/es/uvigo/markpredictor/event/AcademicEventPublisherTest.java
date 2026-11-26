package es.uvigo.markpredictor.event;

import es.uvigo.markpredictor.model.EventType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AcademicEventPublisherTest {

    /** Observador de prueba que guarda los eventos que recibe. */
    static class FakeObserver implements AcademicEventObserver {
        final List<AcademicEvent> received = new ArrayList<>();

        @Override
        public void onEvent(AcademicEvent event) {
            received.add(event);
        }
    }

    @Test
    void todosLosObservadoresRecibenElMismoEvento() {
        FakeObserver notificaciones = new FakeObserver();
        FakeObserver actividad = new FakeObserver();
        AcademicEventPublisher publisher = new AcademicEventPublisher(List.of(notificaciones));
        publisher.subscribe(actividad);   // se puede añadir un observador nuevo sin tocar los demás

        AcademicEvent event = new AcademicEvent(EventType.CALIFICACION_REGISTRADA, 1L, "Ana",
                "Nota de Algoritmos: 6.2", "Algoritmos", "2025/2026", 6.2, LocalDateTime.now());
        publisher.publish(event);

        assertEquals(List.of(event), notificaciones.received);
        assertEquals(List.of(event), actividad.received);
    }
}
