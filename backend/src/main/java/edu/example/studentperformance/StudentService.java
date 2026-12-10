package edu.example.studentperformance;

import org.springframework.stereotype.Service;

import java.util.List;

/** Reglas de los estudiantes: registro, consulta, modificación, borrado y predicción general. */
@Service
public class StudentService {

    public static final String INVALID_STUDENT = "El nombre es obligatorio y las horas no pueden ser negativas";

    private final StudentRepository repository;
    private final PredictionClient predictionClient;

    public StudentService(StudentRepository repository, PredictionClient predictionClient) {
        this.repository = repository;
        this.predictionClient = predictionClient;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    /** Devuelve null si no existe. */
    public Student getStudent(int id) {
        return repository.findById(id);
    }

    /** Como getStudent, pero si no existe lanza un error 404. */
    public Student getExistingStudent(int id) {
        Student student = getStudent(id);
        if (student == null) {
            throw new NotFoundException("No existe el estudiante " + id);
        }
        return student;
    }

    /** Devuelve null si los datos no son válidos. */
    public Student createStudent(Student student) {
        if (!isValid(student)) {
            return null;
        }
        return repository.create(student);
    }

    /** Devuelve null si el estudiante no existe o los datos no son válidos. */
    public Student updateStudent(int id, Student student) {
        if (repository.findById(id) == null || !isValid(student)) {
            return null;
        }
        return repository.update(id, student);
    }

    /** Devuelve false si no existía. */
    public boolean deleteStudent(int id) {
        return repository.delete(id);
    }

    /** Nota prevista (0-10) según las horas de estudio. Devuelve -1 si el estudiante no existe. */
    public double predictGrade(int id) {
        Student student = repository.findById(id);
        if (student == null) {
            return -1;
        }
        return predictionClient.requestPrediction(student.getStudyHours());
    }

    private boolean isValid(Student student) {
        return student != null
                && student.getName() != null
                && !student.getName().isBlank()
                && student.getStudyHours() >= 0;
    }
}
