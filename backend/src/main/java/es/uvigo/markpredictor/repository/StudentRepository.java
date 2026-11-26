package es.uvigo.markpredictor.repository;

import es.uvigo.markpredictor.model.Student;
import org.springframework.stereotype.Component;

/** Repositorio de estudiantes: el CRUD lo hereda de JpaRepositoryBase. */
@Component
public class StudentRepository extends JpaRepositoryBase<Student> {

    public StudentRepository() {
        super(Student.class);
    }
}
