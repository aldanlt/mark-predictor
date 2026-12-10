package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositorio de estudiantes en memoria: es el que usan los tests, porque no necesita MySQL.
 * La aplicación usa JpaStudentRepository, que hereda de este y guarda los datos en MySQL.
 */
public class StudentRepository implements Repository<Student, Integer> {

    private final Map<Integer, Student> students = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(students.values());
    }

    @Override
    public Student findById(Integer id) {
        return students.get(id);
    }

    @Override
    public Student create(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("No se puede registrar un estudiante null");
        }
        student.setId(nextId++);
        students.put(student.getId(), student);
        return student;
    }

    @Override
    public Student update(Integer id, Student student) {
        student.setId(id);
        students.put(id, student);
        return student;
    }

    @Override
    public boolean delete(Integer id) {
        return students.remove(id) != null;
    }
}
