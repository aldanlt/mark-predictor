package es.uvigo.markpredictor.repository;

import java.util.List;
import java.util.Optional;

/**
 * PATRÓN REPOSITORY (P8 · HU-01).
 *
 * Contrato común con las operaciones CRUD de acceso a datos.
 * T  = tipo de la entidad (Student, Subject...)
 * ID = tipo de su identificador (Long)
 *
 * Los servicios (lógica de negocio) solo usan estos métodos: no saben nada de SQL ni de MySQL.
 */
public interface Repository<T, ID> {

    /** Registrar una nueva entidad. */
    T save(T entity);

    /** Consultar una entidad por su identificador (vacío si no existe). */
    Optional<T> findById(ID id);

    /** Consultar todas las entidades. */
    List<T> findAll();

    /** Actualizar una entidad existente. */
    T update(T entity);

    /** Eliminar una entidad. */
    void deleteById(ID id);
}
