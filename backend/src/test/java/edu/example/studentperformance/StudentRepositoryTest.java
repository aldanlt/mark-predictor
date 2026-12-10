package edu.example.studentperformance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentRepositoryTest {
    private StudentRepository repository;

    @BeforeEach
    void setUp() {
        repository = new StudentRepository();
    }

    @Test
    void emptyRepositoryContainsNoStudents() {
        // Preparación (Arrange): se utiliza el repositorio nuevo creado antes de la
        // prueba.

        // Ejecución (Act)
        List<Student> students = repository.findAll();

        // Verificación (Assert)
        assertTrue(students.isEmpty());
    }

    @Test
    void studentCanBeCreated() {
        // Preparación (Arrange)
        Student student = new Student(0, "Ana", 5.0);

        // Ejecución (Act)
        Student createdStudent = repository.create(student);

        // Verificación (Assert)
        assertEquals(1, createdStudent.getId());
        assertNotNull(repository.findById(1));
        // Verificación (Assert)
        Student storedStudent = repository.findById(1);

        assertNotNull(storedStudent);
        assertEquals("Ana", storedStudent.getName());
        assertEquals(5.0, storedStudent.getStudyHours());
    }

    @Test
    void multipleStudentsCanBeCreated() {
        // Preparación (Arrange)
        Student firstStudent = new Student(0, "Ana", 5.0);
        Student secondStudent = new Student(0, "Luis", 3.0);

        // Ejecución (Act)
        repository.create(firstStudent);
        repository.create(secondStudent);

        // Verificación (Assert)
        assertEquals(2, repository.findAll().size());
    }

    @Test
    void existingStudentCanBeFound() {
        // Preparación (Arrange)
        Student student = repository.create(new Student(0, "Ana", 5.0));

        // Ejecución (Act)
        Student foundStudent = repository.findById(student.getId());

        // Verificación (Assert)
        assertEquals("Ana", foundStudent.getName());
    }

    @Test
    void nonexistentStudentReturnsNull() {
        // Preparación (Arrange): el repositorio no contiene el identificador indicado.

        // Ejecución (Act)
        Student foundStudent = repository.findById(99);

        // Verificación (Assert)
        assertNull(foundStudent);
    }

    @Test
    void existingStudentCanBeUpdated() {
        // Preparación (Arrange)
        Student student = repository.create(new Student(0, "Ana", 5.0));
        Student newData = new Student(0, "Ana Updated", 6.0);

        // Ejecución (Act)
        repository.update(student.getId(), newData);

        // Verificación (Assert)
        Student updatedStudent = repository.findById(student.getId());
        assertEquals("Ana Updated", updatedStudent.getName());
        assertEquals(6.0, updatedStudent.getStudyHours());
    }

    @Test
    void existingStudentCanBeDeleted() {
        // Preparación (Arrange)
        Student student = repository.create(new Student(0, "Ana", 5.0));

        // Ejecución (Act)
        boolean deleted = repository.delete(student.getId());

        // Verificación (Assert)
        assertTrue(deleted);
        assertFalse(repository.findAll().contains(student));
    }
}
