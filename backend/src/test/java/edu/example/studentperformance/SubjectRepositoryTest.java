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

/**
 * HT-02 · SubjectRepository real (JPA). @DataJpaTest lo ejecuta contra una base de datos H2 en memoria,
 * no contra MySQL, y deshace los cambios al acabar cada test.
 */
@DataJpaTest
@Import(SubjectRepository.class)
class SubjectRepositoryTest {

    @Autowired
    private SubjectRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void subjectRepositoryFindAllNeverReturnsNull() {
        assertNotNull(repository.findAll());
    }

    @Test
    void subjectRepositoryFindAllReturnsEmptyList() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void subjectRepositoryCannotCreateNullSubject() {
        assertThrows(IllegalArgumentException.class, () -> repository.create(null));
    }

    @Test
    void subjectRepositoryCreatesSubjectWithId() {
        Subject created = repository.create(new Subject("Algoritmos", Difficulty.DIFICIL));
        assertTrue(created.getId() > 0);
    }

    @Test
    void subjectRepositoryFindByIdReturnsExistingSubject() {
        // Arrange
        Subject created = repository.create(new Subject("Algoritmos", Difficulty.DIFICIL));
        entityManager.flush();
        entityManager.clear();   // obliga a leerla de la base de datos
        // Act
        Subject found = repository.findById(created.getId());
        // Assert
        assertEquals("Algoritmos", found.getName());
        assertEquals(Difficulty.DIFICIL, found.getDifficulty());
    }

    @Test
    void subjectRepositoryUpdateModifiesSubject() {
        // Arrange
        Subject created = repository.create(new Subject("Algoritmos", Difficulty.DIFICIL));
        entityManager.flush();
        entityManager.clear();
        Subject changes = new Subject("Algoritmos II", Difficulty.MEDIA);
        // Act
        repository.update(created.getId(), changes);
        entityManager.flush();
        entityManager.clear();
        // Assert
        Subject stored = repository.findById(created.getId());
        assertEquals("Algoritmos II", stored.getName());
        assertEquals(Difficulty.MEDIA, stored.getDifficulty());
    }
}
