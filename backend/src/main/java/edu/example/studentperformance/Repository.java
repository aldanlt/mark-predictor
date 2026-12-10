package edu.example.studentperformance;

import java.util.List;

/**
 * PATRÓN REPOSITORY (P8 · HU-01).
 *
 * Contrato común con las operaciones CRUD de acceso a datos.
 * T  = tipo de la entidad (Student, Subject...)
 * ID = tipo de su identificador (Integer)
 *
 * Los servicios (lógica de negocio) solo usan estos métodos: no saben nada de SQL ni de MySQL.
 */
public interface Repository<T, ID> {

    /** Consultar todas las entidades. */
    List<T> findAll();

    /** Consultar una entidad por su identificador (null si no existe). */
    T findById(ID id);

    /** Registrar una nueva entidad. */
    T create(T entity);

    /** Actualizar una entidad existente. */
    T update(ID id, T entity);

    /** Eliminar una entidad (false si no existía). */
    boolean delete(ID id);
}
