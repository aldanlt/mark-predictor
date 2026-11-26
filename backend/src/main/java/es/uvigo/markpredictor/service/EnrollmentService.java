package es.uvigo.markpredictor.service;

import es.uvigo.markpredictor.config.ReglasAcademicas;
import es.uvigo.markpredictor.dto.EnrollmentRequest;
import es.uvigo.markpredictor.event.AcademicEvent;
import es.uvigo.markpredictor.event.AcademicEventPublisher;
import es.uvigo.markpredictor.exception.BadRequestException;
import es.uvigo.markpredictor.exception.ConflictException;
import es.uvigo.markpredictor.exception.NotFoundException;
import es.uvigo.markpredictor.model.Course;
import es.uvigo.markpredictor.model.Enrollment;
import es.uvigo.markpredictor.model.EventType;
import es.uvigo.markpredictor.model.Student;
import es.uvigo.markpredictor.model.Subject;
import es.uvigo.markpredictor.repository.EnrollmentRepository;
import es.uvigo.markpredictor.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Matrículas, calificaciones e historial académico.
 * Cuando una operación termina bien, publica un evento (patrón Observer, P8 · HU-03).
 */
@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final SubjectService subjectService;
    private final CourseService courseService;
    private final AcademicEventPublisher eventPublisher;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, StudentRepository studentRepository,
                             SubjectService subjectService, CourseService courseService,
                             AcademicEventPublisher eventPublisher) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.subjectService = subjectService;
        this.courseService = courseService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Enrollment create(EnrollmentRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new NotFoundException("No existe el estudiante " + request.studentId()));
        return enroll(student, request.subjectId(), request.courseId(), request.studyHours(), request.grade());
    }

    /** Matricula a un estudiante comprobando todas las reglas. */
    public Enrollment enroll(Student student, Long subjectId, Long courseId, double studyHours, Double grade) {
        if (courseId == null) {
            throw new BadRequestException("Hay que indicar el curso académico de la matrícula");
        }
        Subject subject = subjectService.findById(subjectId);
        Course course = courseService.findById(courseId);
        checkHoursAndGrade(studyHours, grade);

        boolean taughtInCourse = course.getSubjects().stream().anyMatch(s -> s.getId().equals(subject.getId()));
        if (!taughtInCourse) {
            throw new BadRequestException(subject.getName() + " no se imparte en el curso " + course.getName());
        }
        if (enrollmentRepository.exists(student.getId(), subjectId, courseId)) {
            throw new ConflictException(student.getName() + " ya está matriculado/a en " + subject.getName()
                    + " en el curso " + course.getName());
        }
        int maximo = ReglasAcademicas.getInstance().getMaxAsignaturasPorCurso();
        if (enrollmentRepository.countByStudentAndCourse(student.getId(), courseId) >= maximo) {
            throw new BadRequestException("No se puede tener más de " + maximo + " asignaturas en un curso");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setSubject(subject);
        enrollment.setCourse(course);
        enrollment.setStudyHours(studyHours);
        enrollment.setGrade(grade);
        student.getEnrollments().add(enrollment);
        enrollmentRepository.save(enrollment);

        // La matrícula ya se ha guardado: ahora se avisa a los observadores
        publish(EventType.MATRICULA_REGISTRADA, enrollment,
                "Matrícula en " + subject.getName() + " (" + course.getName() + ")");
        if (grade != null) {
            publish(EventType.CALIFICACION_REGISTRADA, enrollment,
                    "Nota de " + subject.getName() + " (" + course.getName() + "): " + grade);
        }
        return enrollment;
    }

    /** Cambiar las horas o poner/modificar la nota más tarde. */
    @Transactional
    public Enrollment update(Long id, EnrollmentRequest request) {
        Enrollment enrollment = findById(id);
        checkHoursAndGrade(request.studyHours(), request.grade());

        Double oldGrade = enrollment.getGrade();
        enrollment.setStudyHours(request.studyHours());
        enrollment.setGrade(request.grade());
        enrollmentRepository.update(enrollment);

        String where = enrollment.getSubject().getName() + " (" + enrollment.getCourse().getName() + ")";
        if (oldGrade == null && request.grade() != null) {
            publish(EventType.CALIFICACION_REGISTRADA, enrollment, "Nota de " + where + ": " + request.grade());
        } else if (oldGrade != null && !Objects.equals(oldGrade, request.grade())) {
            String newGrade = request.grade() == null ? "sin nota" : request.grade().toString();
            publish(EventType.CALIFICACION_MODIFICADA, enrollment,
                    "Nota de " + where + " cambiada de " + oldGrade + " a " + newGrade);
        }
        return enrollment;
    }

    public void delete(Long id) {
        Enrollment enrollment = findById(id);
        enrollment.getStudent().getEnrollments().remove(enrollment);
        enrollmentRepository.deleteById(id);
        publish(EventType.MATRICULA_ELIMINADA, enrollment, "Matrícula eliminada en "
                + enrollment.getSubject().getName() + " (" + enrollment.getCourse().getName() + ")");
    }

    public Enrollment findById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe la matrícula " + id));
    }

    /** Historial completo de un estudiante, del curso más antiguo al más reciente. */
    public List<Enrollment> history(Long studentId) {
        if (studentRepository.findById(studentId).isEmpty()) {
            throw new NotFoundException("No existe el estudiante " + studentId);
        }
        return enrollmentRepository.findByStudentId(studentId);
    }

    private void publish(EventType type, Enrollment e, String description) {
        eventPublisher.publish(new AcademicEvent(type, e.getStudent().getId(), e.getStudent().getName(),
                description, e.getSubject().getName(), e.getCourse().getName(), e.getGrade(),
                LocalDateTime.now()));
    }

    private void checkHoursAndGrade(double studyHours, Double grade) {
        if (studyHours < 0) {
            throw new BadRequestException("Las horas de estudio no pueden ser negativas");
        }
        if (grade != null && (grade < 0 || grade > 10)) {
            throw new BadRequestException("La calificación debe estar entre 0 y 10");
        }
    }
}
