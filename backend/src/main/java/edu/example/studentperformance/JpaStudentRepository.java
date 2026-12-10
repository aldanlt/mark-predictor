package edu.example.studentperformance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Repositorio de estudiantes en MySQL: es el que usa la aplicación. */
@Component
@Transactional
public class JpaStudentRepository extends StudentRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Student> findAll() {
        return entityManager.createQuery("SELECT s FROM Student s ORDER BY s.id", Student.class).getResultList();
    }

    @Override
    public Student findById(Integer id) {
        return entityManager.find(Student.class, id);
    }

    @Override
    public Student create(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("No se puede registrar un estudiante null");
        }
        entityManager.persist(student);
        return student;
    }

    /** Solo copia el nombre y las horas: así el estudiante conserva sus matrículas. */
    @Override
    public Student update(Integer id, Student student) {
        Student stored = findById(id);
        stored.setName(student.getName());
        stored.setStudyHours(student.getStudyHours());
        return stored;   // JPA hace el UPDATE al terminar el método
    }

    /** Borra el estudiante y, con él, sus matrículas. */
    @Override
    public boolean delete(Integer id) {
        Student student = findById(id);
        if (student == null) {
            return false;
        }
        entityManager.remove(student);
        return true;
    }
}
