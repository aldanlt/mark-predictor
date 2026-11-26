package es.uvigo.markpredictor.repository;

import es.uvigo.markpredictor.model.Enrollment;
import org.springframework.stereotype.Component;

import java.util.List;

/** Repositorio de matrículas. */
@Component
public class EnrollmentRepository extends JpaRepositoryBase<Enrollment> {

    public EnrollmentRepository() {
        super(Enrollment.class);
    }

    /** Historial de un estudiante, del curso más antiguo al más reciente. */
    public List<Enrollment> findByStudentId(Long studentId) {
        return entityManager.createQuery(
                        "SELECT e FROM Enrollment e WHERE e.student.id = :studentId "
                                + "ORDER BY e.course.startDate, e.subject.name", Enrollment.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }

    public boolean exists(Long studentId, Long subjectId, Long courseId) {
        return count("SELECT COUNT(e) FROM Enrollment e WHERE e.student.id = :a AND e.subject.id = :b "
                + "AND e.course.id = :c", studentId, subjectId, courseId) > 0;
    }

    public boolean existsByCourseId(Long courseId) {
        return count("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :a", courseId) > 0;
    }

    public boolean existsBySubjectId(Long subjectId) {
        return count("SELECT COUNT(e) FROM Enrollment e WHERE e.subject.id = :a", subjectId) > 0;
    }

    /** ¿Cuántas asignaturas tiene el estudiante en ese curso? */
    public long countByStudentAndCourse(Long studentId, Long courseId) {
        return count("SELECT COUNT(e) FROM Enrollment e WHERE e.student.id = :a AND e.course.id = :b",
                studentId, courseId);
    }

    /** Ejecuta una consulta COUNT con parámetros :a, :b, :c... en orden. */
    private long count(String query, Long... values) {
        var typedQuery = entityManager.createQuery(query, Long.class);
        String[] names = {"a", "b", "c"};
        for (int i = 0; i < values.length; i++) {
            typedQuery.setParameter(names[i], values[i]);
        }
        return typedQuery.getSingleResult();
    }
}
