package es.uvigo.markpredictor.service;

import es.uvigo.markpredictor.exception.BadRequestException;
import es.uvigo.markpredictor.exception.ConflictException;
import es.uvigo.markpredictor.exception.NotFoundException;
import es.uvigo.markpredictor.model.Subject;
import es.uvigo.markpredictor.repository.CourseRepository;
import es.uvigo.markpredictor.repository.EnrollmentRepository;
import es.uvigo.markpredictor.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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

    public Subject findById(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe la asignatura " + id));
    }

    public Subject create(Subject data) {
        Subject subject = new Subject();
        copyValidated(subject, data);
        return subjectRepository.save(subject);
    }

    public Subject update(Long id, Subject data) {
        Subject subject = findById(id);
        copyValidated(subject, data);
        return subjectRepository.update(subject);
    }

    public void delete(Long id) {
        Subject subject = findById(id);
        if (enrollmentRepository.existsBySubjectId(id) || courseRepository.existsWithSubject(id)) {
            throw new ConflictException("No se puede eliminar " + subject.getName()
                    + " porque se imparte en algún curso o tiene matrículas");
        }
        subjectRepository.deleteById(id);
    }

    /** Comprueba los datos y los copia en la asignatura. */
    private void copyValidated(Subject subject, Subject data) {
        if (data.getName() == null || data.getName().isBlank()) {
            throw new BadRequestException("El nombre de la asignatura es obligatorio");
        }
        if (data.getDifficulty() == null) {
            throw new BadRequestException("La dificultad es obligatoria: FACIL, MEDIA o DIFICIL");
        }
        String name = data.getName().trim();
        Optional<Subject> sameName = subjectRepository.findByName(name);
        if (sameName.isPresent() && !sameName.get().getId().equals(subject.getId())) {
            throw new ConflictException("Ya existe una asignatura llamada " + name);
        }
        subject.setName(name);
        subject.setDifficulty(data.getDifficulty());
    }
}
