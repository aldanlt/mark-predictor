package edu.example.studentperformance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementación común de Repository para MySQL usando JPA (EntityManager).
 * Cada repositorio concreto hereda de esta clase y solo indica su entidad,
 * así el CRUD no se repite en cada uno.
 */
@Transactional
public abstract class JpaRepositoryBase<T extends BaseEntity> implements Repository<T, Integer> {

    /** Objeto de JPA que habla con la base de datos. */
    @PersistenceContext
    protected EntityManager entityManager;

    private final Class<T> entityClass;

    protected JpaRepositoryBase(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    @Override
    public List<T> findAll() {
        String query = "SELECT e FROM " + entityClass.getSimpleName() + " e ORDER BY e.id";
        return entityManager.createQuery(query, entityClass).getResultList();
    }

    @Override
    public T findById(Integer id) {
        return entityManager.find(entityClass, id);   // SELECT ... WHERE id = ?
    }

    @Override
    public T create(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("No se puede registrar una entidad null");
        }
        entityManager.persist(entity);   // INSERT
        return entity;
    }

    @Override
    public T update(Integer id, T entity) {
        entity.setId(id);
        return entityManager.merge(entity);   // UPDATE
    }

    @Override
    public boolean delete(Integer id) {
        T entity = findById(id);
        if (entity == null) {
            return false;
        }
        entityManager.remove(entity);   // DELETE
        return true;
    }
}
