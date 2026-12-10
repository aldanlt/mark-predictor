package edu.example.studentperformance;

import org.springframework.stereotype.Component;

/** Repositorio de cursos académicos. */
@Component
public class CourseRepository extends JpaRepositoryBase<Course> {

    public CourseRepository() {
        super(Course.class);
    }

    /** Devuelve null si no hay ninguno con ese nombre. */
    public Course findByName(String name) {
        return entityManager.createQuery("SELECT c FROM Course c WHERE c.name = :name", Course.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst().orElse(null);
    }

    /** ¿Hay algún curso en el que se imparta esta asignatura? */
    public boolean existsWithSubject(int subjectId) {
        Long total = entityManager.createQuery(
                        "SELECT COUNT(c) FROM Course c JOIN c.subjects s WHERE s.id = :subjectId", Long.class)
                .setParameter("subjectId", subjectId)
                .getSingleResult();
        return total > 0;
    }
}
