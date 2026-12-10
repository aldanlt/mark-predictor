package edu.example.studentperformance;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** HT-03 · CourseService real con los repositorios simulados. */
class CourseServiceTest {

    private final MockedServices app = new MockedServices();
    private final CourseService service = app.courseService;

    private static CourseRequest request(String name) {
        return new CourseRequest(name, LocalDate.of(2026, 9, 1), LocalDate.of(2027, 7, 31), List.of(10));
    }

    @Test
    void courseServiceCreatesValidCourse() {
        // Act
        service.create(request("2026/2027"));
        // Assert: el curso que llega al repositorio es el pedido
        ArgumentCaptor<Course> saved = ArgumentCaptor.forClass(Course.class);
        verify(app.courseRepository).create(saved.capture());
        assertEquals("2026/2027", saved.getValue().getName());
        assertEquals(LocalDate.of(2026, 9, 1), saved.getValue().getStartDate());
        assertEquals(List.of(app.algoritmos), saved.getValue().getSubjects());
    }

    @Test
    void courseServiceRejectsDuplicatedCourse() {
        when(app.courseRepository.findByName("2025/2026")).thenReturn(app.course2025);
        assertThrows(ConflictException.class, () -> service.create(request("2025/2026")));
        verify(app.courseRepository, never()).create(any());
    }

    @Test
    void courseServiceDeletesCourseWithoutEnrollments() {
        when(app.enrollmentRepository.existsByCourseId(200)).thenReturn(false);
        service.delete(200);
        verify(app.courseRepository).delete(200);
    }

    @Test
    void courseServiceDoesNotDeleteCourseWithEnrollments() {
        when(app.enrollmentRepository.existsByCourseId(200)).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.delete(200));
        verify(app.courseRepository, never()).delete(anyInt());
    }
}
