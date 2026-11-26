package es.uvigo.markpredictor.repository;

import es.uvigo.markpredictor.model.Profesor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Repositorio de profesores: el CRUD lo hereda de JpaRepositoryBase. */
@Component
public class ProfesorRepository extends JpaRepositoryBase<Profesor> {

    public ProfesorRepository() {
        super(Profesor.class);
    }

    /** En JPQL se usa el nombre de la CLASE (Profesor) y de sus ATRIBUTOS (email), no los de la tabla. */
    public Optional<Profesor> findByEmail(String email) {
        return entityManager.createQuery("SELECT p FROM Profesor p WHERE p.email = :email", Profesor.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst();
    }
}
