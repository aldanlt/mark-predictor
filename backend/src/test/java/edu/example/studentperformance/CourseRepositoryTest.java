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

/** HT-02 · CourseRepository real (JPA) sobre H2 en memoria. */
@DataJpaTest
@Import(CourseRepository.class)
class CourseRepositoryTest {

    @Autowired
    private CourseRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    private static Course course2025() {
        return new Course("2025/2026", LocalDate.of(2025, 9, 1), LocalDate.of(2026, 7, 31));
    }

    @Test
    void courseRepositoryFindAllNeverReturnsNull() {
        assertNotNull(repository.findAll());
    }

    @Test
    void courseRepositoryFindAllReturnsEmptyList() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void courseRepositoryCannotCreateNullCourse() {
        assertThrows(IllegalArgumentException.class, () -> repository.create(null));
    }

    @Test
    void courseRepositoryCreatesCourseWithId() {
        Course created = repository.create(course2025());
        assertTrue(created.getId() > 0);
    }

    @Test
    void courseRepositoryFindByIdReturnsExistingCourse() {
        Course created = repository.create(course2025());
        entityManager.flush();
        entityManager.clear();
        Course found = repository.findById(created.getId());
        assertEquals("2025/2026", found.getName());
        assertEquals(LocalDate.of(2025, 9, 1), found.getStartDate());
    }

    @Test
    void courseRepositoryDeleteRemovesCourse() {
        // Arrange
        Course created = repository.create(course2025());
        entityManager.flush();
        // Act
        boolean deleted = repository.delete(created.getId());
        entityManager.flush();
        entityManager.clear();
        // Assert
        assertTrue(deleted);
        assertNull(repository.findById(created.getId()));
    }
}
