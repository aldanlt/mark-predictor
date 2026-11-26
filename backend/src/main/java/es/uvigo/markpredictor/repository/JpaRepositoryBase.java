package es.uvigo.markpredictor.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación común de Repository para MySQL usando JPA (EntityManager).
 * Cada repositorio concreto hereda de esta clase y solo indica su entidad,
 * así el CRUD no se repite cuatro veces.
 */
@Transactional
public abstract class JpaRepositoryBase<T> implements Repository<T, Long> {

    /** Objeto de JPA que habla con la base de datos. */
    @PersistenceContext
    protected EntityManager entityManager;

    private final Class<T> entityClass;

    protected JpaRepositoryBase(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    @Override
    public T save(T entity) {
        entityManager.persist(entity);   // INSERT
        return entity;
    }

    @Override
    public Optional<T> findById(Long id) {
        return Optional.ofNullable(entityManager.find(entityClass, id));   // SELECT ... WHERE id = ?
    }

    @Override
    public List<T> findAll() {
        String query = "SELECT e FROM " + entityClass.getSimpleName() + " e ORDER BY e.id";
        return entityManager.createQuery(query, entityClass).getResultList();
    }

    @Override
    public T update(T entity) {
        return entityManager.merge(entity);   // UPDATE
    }

    @Override
    public void deleteById(Long id) {
        findById(id).ifPresent(entityManager::remove);   // DELETE
    }
}
