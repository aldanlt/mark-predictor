package edu.example.studentperformance;

import org.springframework.stereotype.Component;

import java.util.List;

/** Repositorio de matrículas. */
@Component
public class EnrollmentRepository extends JpaRepositoryBase<Enrollment> {

    public EnrollmentRepository() {
        super(Enrollment.class);
    }

    /** Historial de un estudiante, del curso más antiguo al más reciente. */
    public List<Enrollment> findByStudentId(int studentId) {
        return entityManager.createQuery(
                        "SELECT e FROM Enrollment e WHERE e.student.id = :studentId "
                                + "ORDER BY e.course.startDate, e.subject.name", Enrollment.class)
                .setParameter("studentId", studentId)
                .getResultList();
    }

    public boolean exists(int studentId, int subjectId, int courseId) {
        return count("SELECT COUNT(e) FROM Enrollment e WHERE e.student.id = :a AND e.subject.id = :b "
                + "AND e.course.id = :c", studentId, subjectId, courseId) > 0;
    }

    public boolean existsByCourseId(int courseId) {
        return count("SELECT COUNT(e) FROM Enrollment e WHERE e.course.id = :a", courseId) > 0;
    }

    public boolean existsBySubjectId(int subjectId) {
        return count("SELECT COUNT(e) FROM Enrollment e WHERE e.subject.id = :a", subjectId) > 0;
    }

    /** Ejecuta una consulta COUNT con parámetros :a, :b, :c... en orden. */
    private long count(String query, int... values) {
        var typedQuery = entityManager.createQuery(query, Long.class);
        String[] names = {"a", "b", "c"};
        for (int i = 0; i < values.length; i++) {
            typedQuery.setParameter(names[i], values[i]);
        }
        return typedQuery.getSingleResult();
    }
}
