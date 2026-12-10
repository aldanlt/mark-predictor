package edu.example.studentperformance;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

/** HT-02 · EnrollmentRepository real (JPA) sobre H2 en memoria. */
@DataJpaTest
@Import(EnrollmentRepository.class)
class EnrollmentRepositoryTest {

    @Autowired
    private EnrollmentRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    /** Una matrícula sin guardar de un estudiante, asignatura y curso que sí están guardados. */
    private Enrollment newEnrollment(Double grade) {
        Student ana = entityManager.persist(new Student("Ana", 5.0));
        Subject algoritmos = entityManager.persist(new Subject("Algoritmos", Difficulty.DIFICIL));
        Course course = entityManager.persist(
                new Course("2025/2026", LocalDate.of(2025, 9, 1), LocalDate.of(2026, 7, 31)));
        return new Enrollment(ana, algoritmos, course, 4.0, grade);
    }

    @Test
    void enrollmentRepositoryFindAllNeverReturnsNull() {
        assertNotNull(repository.findAll());
    }

    @Test
    void enrollmentRepositoryFindAllReturnsEmptyList() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void enrollmentRepositoryCannotCreateNullEnrollment() {
        assertThrows(IllegalArgumentException.class, () -> repository.create(null));
    }

    @Test
    void enrollmentRepositoryCreatesEnrollmentWithId() {
        Enrollment created = repository.create(newEnrollment(null));
        assertTrue(created.getId() > 0);
    }

    @Test
    void enrollmentRepositoryFindByIdReturnsExistingEnrollment() {
        Enrollment created = repository.create(newEnrollment(6.5));
        entityManager.flush();
        entityManager.clear();
        Enrollment found = repository.findById(created.getId());
        assertEquals("Ana", found.getStudent().getName());
        assertEquals("Algoritmos", found.getSubject().getName());
        assertEquals(4.0, found.getStudyHours());
        assertEquals(6.5, found.getGrade());
    }

    @Test
    void enrollmentRepositoryUpdateModifiesEnrollment() {
        // Arrange
        Enrollment created = repository.create(newEnrollment(null));
        entityManager.flush();
        // Act: se pone la nota y se cambian las horas
        created.setStudyHours(6.0);
        created.setGrade(8.0);
        repository.update(created.getId(), created);
        entityManager.flush();
        entityManager.clear();
        // Assert
        Enrollment stored = repository.findById(created.getId());
        assertEquals(6.0, stored.getStudyHours());
        assertEquals(8.0, stored.getGrade());
    }
}
