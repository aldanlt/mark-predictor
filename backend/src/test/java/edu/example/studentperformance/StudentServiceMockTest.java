package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** HT-03 · StudentService real con el repositorio simulado. */
class StudentServiceMockTest {

    private final StudentRepository repository = mock(StudentRepository.class);
    private final StudentService service = new StudentService(repository, mock(PredictionClient.class));

    @Test
    void studentServiceReturnsAllStudents() {
        // Arrange
        List<Student> stored = List.of(TestData.student(1, "Ana"), TestData.student(2, "Bruno"));
        when(repository.findAll()).thenReturn(stored);
        // Act
        List<Student> students = service.getAllStudents();
        // Assert
        assertEquals(stored, students);
        verify(repository).findAll();
    }

    @Test
    void studentServiceReturnsEmptyStudentList() {
        when(repository.findAll()).thenReturn(List.of());
        assertTrue(service.getAllStudents().isEmpty());
        verify(repository).findAll();
    }

    @Test
    void studentServiceFindsExistingStudent() {
        Student ana = TestData.student(1, "Ana");
        when(repository.findById(1)).thenReturn(ana);
        assertSame(ana, service.getStudent(1));
    }

    @Test
    void studentServiceHandlesNonExistingStudent() {
        // Contrato: getStudent devuelve null y getExistingStudent lanza NotFoundException (404)
        when(repository.findById(99)).thenReturn(null);
        assertNull(service.getStudent(99));
        assertThrows(NotFoundException.class, () -> service.getExistingStudent(99));
    }

    @Test
    void studentServiceRejectsNullStudentWithoutSaving() {
        // Contrato del profesor: createStudent devuelve null si los datos no son válidos
        assertNull(service.createStudent(null));
        verify(repository, never()).create(any());
    }
}
