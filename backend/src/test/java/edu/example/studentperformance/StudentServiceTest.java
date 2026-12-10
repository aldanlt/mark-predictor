package edu.example.studentperformance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentServiceTest {
    private StudentRepository repository;
    private StudentService service;

    @BeforeEach
    void setUp() {
        repository = new StudentRepository();
        PredictionClient unusedPredictionClient = null;
        service = new StudentService(repository, unusedPredictionClient);
    }

    @Test
    void validStudentCanBeCreated() {
        // Preparación (Arrange)
        Student student = new Student(0, "Ana", 5.0);

        // Ejecución (Act)
        Student createdStudent = service.createStudent(student);

        // Verificación (Assert)
        assertNotNull(createdStudent);
        assertEquals(1, createdStudent.getId());
    }

    @Test
    void emptyNameIsRejected() {
        // Preparación (Arrange)
        Student student = new Student(0, "   ", 5.0);

        // Ejecución (Act)
        Student createdStudent = service.createStudent(student);

        // Verificación (Assert)
        assertNull(createdStudent);
    }

    @Test
    void nullNameIsRejected() {
        // Preparación (Arrange)
        Student student = new Student(0, null, 5.0);

        // Ejecución (Act)
        Student createdStudent = service.createStudent(student);

        // Verificación (Assert)
        assertNull(createdStudent);
    }

    @Test
    void negativeStudyHoursAreRejected() {
        // Preparación (Arrange)
        Student student = new Student(0, "Ana", -1.0);

        // Ejecución (Act)
        Student createdStudent = service.createStudent(student);

        // Verificación (Assert)
        assertNull(createdStudent);
    }

    @Test
    void zeroStudyHoursAreAccepted() {
        // Preparación (Arrange)
        Student student = new Student(0, "Ana", 0.0);

        // Ejecución (Act)
        Student createdStudent = service.createStudent(student);

        // Verificación (Assert)
        assertNotNull(createdStudent);
    }

    @Test
    void existingStudentCanBeRetrieved() {
        // Preparación (Arrange)
        Student createdStudent = service.createStudent(new Student(0, "Ana", 5.0));

        // Ejecución (Act)
        Student foundStudent = service.getStudent(createdStudent.getId());

        // Verificación (Assert)
        assertEquals("Ana", foundStudent.getName());
    }

    @Test
    void nonexistentStudentReturnsNull() {
        // Preparación (Arrange): no se crea ningún estudiante.

        // Ejecución (Act)
        Student foundStudent = service.getStudent(99);

        // Verificación (Assert)
        assertNull(foundStudent);
    }

    @Test
    void existingStudentCanBeUpdated() {
        // Preparación (Arrange)
        Student createdStudent = service.createStudent(new Student(0, "Ana", 5.0));
        Student newData = new Student(0, "Ana Updated", 6.0);

        // Ejecución (Act)
        Student updatedStudent = service.updateStudent(createdStudent.getId(), newData);

        // Verificación (Assert)
        assertEquals("Ana Updated", updatedStudent.getName());
        assertEquals(6.0, updatedStudent.getStudyHours());
    }

    @Test
    void existingStudentCanBeDeleted() {
        // Preparación (Arrange)
        Student createdStudent = service.createStudent(new Student(0, "Ana", 5.0));

        // Ejecución (Act)
        boolean deleted = service.deleteStudent(createdStudent.getId());

        // Verificación (Assert)
        assertTrue(deleted);
        assertFalse(repository.findAll().contains(createdStudent));
    }
}
