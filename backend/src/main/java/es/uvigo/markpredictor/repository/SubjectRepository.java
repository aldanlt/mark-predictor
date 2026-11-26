package es.uvigo.markpredictor.repository;

import es.uvigo.markpredictor.model.Subject;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Repositorio de asignaturas. */
@Component
public class SubjectRepository extends JpaRepositoryBase<Subject> {

    public SubjectRepository() {
        super(Subject.class);
    }

    public Optional<Subject> findByName(String name) {
        return entityManager.createQuery("SELECT s FROM Subject s WHERE s.name = :name", Subject.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }
}
