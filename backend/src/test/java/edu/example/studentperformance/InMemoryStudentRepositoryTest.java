package edu.example.studentperformance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** HT-02 · StudentRepository: implementación en memoria del proyecto (no usa MySQL). */
class InMemoryStudentRepositoryTest {

    private StudentRepository repository;

    @BeforeEach
    void setUp() {
        repository = new StudentRepository();   // vacío en cada test
    }

    @Test
    void studentRepositoryFindAllNeverReturnsNull() {
        assertNotNull(repository.findAll());
    }

    @Test
    void studentRepositoryFindAllReturnsEmptyList() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void studentRepositoryCannotCreateNullStudent() {
        assertThrows(IllegalArgumentException.class, () -> repository.create(null));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void studentRepositoryCreatesStudentWithId() {
        // Arrange
        Student student = new Student("Ana", 5.0);
        // Act
        Student created = repository.create(student);
        // Assert
        assertTrue(created.getId() > 0);
    }

    @Test
    void studentRepositoryFindByIdReturnsExistingStudent() {
        Student created = repository.create(new Student("Ana", 5.0));
        Student found = repository.findById(created.getId());
        assertSame(created, found);
        assertEquals("Ana", found.getName());
    }

    @Test
    void studentRepositoryDeleteRemovesStudent() {
        Student created = repository.create(new Student("Ana", 5.0));
        assertTrue(repository.delete(created.getId()));
        assertNull(repository.findById(created.getId()));
        assertTrue(repository.findAll().isEmpty());
    }
}
