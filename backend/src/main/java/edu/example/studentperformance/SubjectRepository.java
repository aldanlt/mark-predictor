package edu.example.studentperformance;

import org.springframework.stereotype.Component;

/** Repositorio de asignaturas. */
@Component
public class SubjectRepository extends JpaRepositoryBase<Subject> {

    public SubjectRepository() {
        super(Subject.class);
    }

    /** Devuelve null si no hay ninguna con ese nombre. */
    public Subject findByName(String name) {
        return entityManager.createQuery("SELECT s FROM Subject s WHERE s.name = :name", Subject.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst().orElse(null);
    }
}
