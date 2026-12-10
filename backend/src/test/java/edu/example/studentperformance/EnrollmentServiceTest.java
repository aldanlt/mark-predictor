package edu.example.studentperformance;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** HT-03 · EnrollmentService real con repositorios simulados. */
class EnrollmentServiceTest {

    private final MockedServices app = new MockedServices();
    private final EnrollmentService service = app.enrollmentService;

    @Test
    void enrollmentServiceCreatesValidEnrollment() {
        // Act
        Enrollment created = service.create(new EnrollmentRequest(1, 10, 200, 4.0, null));
        // Assert
        ArgumentCaptor<Enrollment> saved = ArgumentCaptor.forClass(Enrollment.class);
        verify(app.enrollmentRepository).create(saved.capture());
        assertSame(created, saved.getValue());
        assertSame(app.ana, created.getStudent());
        assertSame(app.algoritmos, created.getSubject());
        assertSame(app.course2025, created.getCourse());
        assertEquals(4.0, created.getStudyHours());
        assertNull(created.getGrade());
    }

    @Test
    void enrollmentServiceRejectsNonExistingStudent() {
        assertThrows(NotFoundException.class, () -> service.create(new EnrollmentRequest(99, 10, 200, 4.0, null)));
        verify(app.enrollmentRepository, never()).create(any());
    }

    @Test
    void enrollmentServiceRejectsNonExistingSubject() {
        assertThrows(NotFoundException.class, () -> service.create(new EnrollmentRequest(1, 99, 200, 4.0, null)));
        verify(app.enrollmentRepository, never()).create(any());
    }

    @Test
    void enrollmentServiceRejectsNonExistingCourse() {
        assertThrows(NotFoundException.class, () -> service.create(new EnrollmentRequest(1, 10, 999, 4.0, null)));
        verify(app.enrollmentRepository, never()).create(any());
    }

    @Test
    void enrollmentServiceRejectsDuplicatedEnrollment() {
        when(app.enrollmentRepository.exists(1, 10, 200)).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.create(new EnrollmentRequest(1, 10, 200, 4.0, null)));
        verify(app.enrollmentRepository, never()).create(any());
    }

    @Test
    void enrollmentServiceAllowsSameSubjectInDifferentCourse() {
        // Arrange: Ana ya cursó Algoritmos en 2024/2025
        when(app.enrollmentRepository.exists(1, 10, 100)).thenReturn(true);
        // Act: la repite en 2025/2026
        Enrollment created = service.create(new EnrollmentRequest(1, 10, 200, 6.0, null));
        // Assert
        verify(app.enrollmentRepository).create(created);
        assertSame(app.course2025, created.getCourse());
    }

    @Test
    void enrollmentServiceUpdatesGradeWithoutChangingOtherEnrollments() {
        // Arrange
        Enrollment first = app.enrollment(1, app.algoritmos, app.course2025, 4.0, 5.0);
        Enrollment other = app.enrollment(2, app.ingles, app.course2025, 2.0, 7.0);
        app.history(first, other);
        // Act
        service.update(1, new EnrollmentRequest(1, 10, 200, 4.0, 8.0));
        // Assert
        assertEquals(8.0, first.getGrade());
        assertEquals(7.0, other.getGrade());
        assertEquals(2.0, other.getStudyHours());
        verify(app.enrollmentRepository).update(eq(1), same(first));
        verify(app.enrollmentRepository, never()).update(eq(2), any());
    }
}
