package edu.example.studentperformance;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** HT-05 · Observer: publicador real y observadores simulados con Mockito. */
class ObserverTest {

    private static AcademicEvent event() {
        return new AcademicEvent(EventType.MATRICULA_REGISTRADA, 1, "Ana", "Matrícula en Algoritmos (2025/2026)",
                "Algoritmos", "2025/2026", null, LocalDateTime.of(2026, 12, 10, 10, 0));
    }

    /** Comprueba que el observador recibió UN evento del tipo indicado y del estudiante 1. */
    private static void assertReceived(AcademicEventObserver observer, EventType type) {
        ArgumentCaptor<AcademicEvent> received = ArgumentCaptor.forClass(AcademicEvent.class);
        verify(observer, times(1)).onEvent(received.capture());
        assertEquals(type, received.getValue().type());
        assertEquals(1, received.getValue().studentId());
    }

    @Test
    void eventPublisherNotifiesRegisteredObserver() {
        // Arrange
        AcademicEventObserver observer = mock(AcademicEventObserver.class);
        AcademicEventPublisher publisher = new AcademicEventPublisher(new ArrayList<>());
        publisher.subscribe(observer);
        AcademicEvent event = event();
        // Act
        publisher.publish(event);
        // Assert
        verify(observer).onEvent(event);
    }

    @Test
    void eventPublisherNotifiesAllRegisteredObservers() {
        AcademicEventObserver first = mock(AcademicEventObserver.class);
        AcademicEventObserver second = mock(AcademicEventObserver.class);
        AcademicEventPublisher publisher = new AcademicEventPublisher(new ArrayList<>(List.of(first, second)));
        AcademicEvent event = event();
        publisher.publish(event);
        verify(first).onEvent(event);
        verify(second).onEvent(event);
    }

    @Test
    void eventPublisherWorksWithoutObservers() {
        AcademicEventPublisher publisher = new AcademicEventPublisher(new ArrayList<>());
        assertDoesNotThrow(() -> publisher.publish(event()));
    }

    @Test
    void enrollmentCreationPublishesAcademicEvent() {
        MockedServices app = new MockedServices();
        app.enrollmentService.create(new EnrollmentRequest(1, 10, 200, 4.0, null));
        assertReceived(app.notificationObserver, EventType.MATRICULA_REGISTRADA);
        assertReceived(app.activityObserver, EventType.MATRICULA_REGISTRADA);
    }

    @Test
    void gradeCreationPublishesAcademicEvent() {
        // Arrange: matrícula sin nota
        MockedServices app = new MockedServices();
        app.history(app.enrollment(1, app.algoritmos, app.course2025, 4.0, null));
        // Act: se registra la nota
        app.enrollmentService.update(1, new EnrollmentRequest(1, 10, 200, 4.0, 7.0));
        // Assert
        assertReceived(app.notificationObserver, EventType.CALIFICACION_REGISTRADA);
        assertReceived(app.activityObserver, EventType.CALIFICACION_REGISTRADA);
    }

    @Test
    void gradeUpdatePublishesAcademicEvent() {
        MockedServices app = new MockedServices();
        app.history(app.enrollment(1, app.algoritmos, app.course2025, 4.0, 5.0));
        app.enrollmentService.update(1, new EnrollmentRequest(1, 10, 200, 4.0, 8.0));
        assertReceived(app.notificationObserver, EventType.CALIFICACION_MODIFICADA);
        assertReceived(app.activityObserver, EventType.CALIFICACION_MODIFICADA);
    }

    @Test
    void failedEnrollmentDoesNotPublishAcademicEvent() {
        // Arrange: ya está matriculada en esa asignatura y curso
        MockedServices app = new MockedServices();
        when(app.enrollmentRepository.exists(1, 10, 200)).thenReturn(true);
        // Act
        assertThrows(ConflictException.class,
                () -> app.enrollmentService.create(new EnrollmentRequest(1, 10, 200, 4.0, null)));
        // Assert
        verifyNoInteractions(app.notificationObserver, app.activityObserver);
    }

    @Test
    void failedGradeUpdateDoesNotPublishAcademicEvent() {
        MockedServices app = new MockedServices();
        Enrollment enrollment = app.enrollment(1, app.algoritmos, app.course2025, 4.0, 5.0);
        app.history(enrollment);
        assertThrows(IllegalArgumentException.class,
                () -> app.enrollmentService.update(1, new EnrollmentRequest(1, 10, 200, 4.0, 11.0)));
        verifyNoInteractions(app.notificationObserver, app.activityObserver);
        assertEquals(5.0, enrollment.getGrade());   // la nota no ha cambiado
    }
}
