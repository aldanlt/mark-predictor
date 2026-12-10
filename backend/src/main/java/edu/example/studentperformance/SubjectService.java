package edu.example.studentperformance;

import org.springframework.stereotype.Service;

import java.util.List;

/** Lógica de las asignaturas: registrar, consultar, modificar y eliminar. */
@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public SubjectService(SubjectRepository subjectRepository, CourseRepository courseRepository,
                          EnrollmentRepository enrollmentRepository) {
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public List<Subject> findAll() {
        return subjectRepository.findAll();
    }

    public Subject findById(int id) {
        Subject subject = subjectRepository.findById(id);
        if (subject == null) {
            throw new NotFoundException("No existe la asignatura " + id);
        }
        return subject;
    }

    public Subject create(Subject data) {
        Subject subject = new Subject();
        copyValidated(subject, data);
        return subjectRepository.create(subject);
    }

    public Subject update(int id, Subject data) {
        Subject subject = findById(id);
        copyValidated(subject, data);
        return subjectRepository.update(id, subject);
    }

    public void delete(int id) {
        Subject subject = findById(id);
        if (enrollmentRepository.existsBySubjectId(id) || courseRepository.existsWithSubject(id)) {
            throw new ConflictException("No se puede eliminar " + subject.getName()
                    + " porque se imparte en algún curso o tiene matrículas");
        }
        subjectRepository.delete(id);
    }

    /** Comprueba los datos y los copia en la asignatura. */
    private void copyValidated(Subject subject, Subject data) {
        Subject checked = new Subject(data.getName(), data.getDifficulty());   // lanza error si no es válida
        String name = checked.getName();
        Subject sameName = subjectRepository.findByName(name);
        if (sameName != null && sameName.getId() != subject.getId()) {
            throw new ConflictException("Ya existe una asignatura llamada " + name);
        }
        subject.setName(name);
        subject.setDifficulty(data.getDifficulty());
    }
}
