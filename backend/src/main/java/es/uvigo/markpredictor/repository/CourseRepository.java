package es.uvigo.markpredictor.repository;

import es.uvigo.markpredictor.model.Course;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Repositorio de cursos académicos. */
@Component
public class CourseRepository extends JpaRepositoryBase<Course> {

    public CourseRepository() {
        super(Course.class);
    }

    public Optional<Course> findByName(String name) {
        return entityManager.createQuery("SELECT c FROM Course c WHERE c.name = :name", Course.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }

    /** ¿Hay algún curso en el que se imparta esta asignatura? */
    public boolean existsWithSubject(Long subjectId) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(c) FROM Course c JOIN c.subjects s WHERE s.id = :subjectId", Long.class)
                .setParameter("subjectId", subjectId)
                .getSingleResult();
        return total > 0;
    }
}
