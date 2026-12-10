package edu.example.studentperformance;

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
    private final StudentService studentService;
    private final SubjectService subjectService;
    private final CourseService courseService;
    private final AcademicEventPublisher eventPublisher;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, StudentService studentService,
                             SubjectService subjectService, CourseService courseService,
                             AcademicEventPublisher eventPublisher) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentService = studentService;
        this.subjectService = subjectService;
        this.courseService = courseService;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Registra un estudiante y lo matricula en las asignaturas marcadas en el formulario (P6 · HU-04).
     * @Transactional: si falla una matrícula, no se guarda nada (ni el estudiante ni las notificaciones).
     */
    @Transactional
    public Student registerStudent(StudentRequest request) {
        Student student = studentService.createStudent(new Student(0, request.name(), request.studyHours()));
        if (student == null) {
            throw new BadRequestException(StudentService.INVALID_STUDENT);
        }
        if (request.subjects() != null) {
            for (StudentRequest.SelectedSubject selected : request.subjects()) {
                enroll(student, selected.subjectId(), request.courseId(), selected.studyHours(), null);
            }
        }
        return student;
    }

    @Transactional
    public Enrollment create(EnrollmentRequest request) {
        Student student = studentService.getExistingStudent(request.studentId());
        return enroll(student, request.subjectId(), request.courseId(), request.studyHours(), request.grade());
    }

    /** Matricula a un estudiante comprobando todas las reglas. */
    public Enrollment enroll(Student student, int subjectId, int courseId, double studyHours, Double grade) {
        if (courseId == 0) {
            throw new BadRequestException("Hay que indicar el curso académico de la matrícula");
        }
        Subject subject = subjectService.findById(subjectId);
        Course course = courseService.findById(courseId);
        Enrollment.checkHoursAndGrade(studyHours, grade);

        boolean taughtInCourse = course.getSubjects().stream().anyMatch(s -> s.getId() == subject.getId());
        if (!taughtInCourse) {
            throw new BadRequestException(subject.getName() + " no se imparte en el curso " + course.getName());
        }
        if (enrollmentRepository.exists(student.getId(), subjectId, courseId)) {
            throw new ConflictException(student.getName() + " ya está matriculado/a en " + subject.getName()
                    + " en el curso " + course.getName());
        }

        Enrollment enrollment = new Enrollment(student, subject, course, studyHours, grade);
        student.getEnrollments().add(enrollment);
        enrollmentRepository.create(enrollment);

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
    public Enrollment update(int id, EnrollmentRequest request) {
        Enrollment enrollment = findById(id);
        Enrollment.checkHoursAndGrade(request.studyHours(), request.grade());   // antes de cambiar nada

        Double oldGrade = enrollment.getGrade();
        enrollment.setStudyHours(request.studyHours());
        enrollment.setGrade(request.grade());
        enrollmentRepository.update(id, enrollment);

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

    public void delete(int id) {
        Enrollment enrollment = findById(id);
        enrollment.getStudent().getEnrollments().remove(enrollment);
        enrollmentRepository.delete(id);
    }

    public Enrollment findById(int id) {
        Enrollment enrollment = enrollmentRepository.findById(id);
        if (enrollment == null) {
            throw new NotFoundException("No existe la matrícula " + id);
        }
        return enrollment;
    }

    /** Historial completo de un estudiante, del curso más antiguo al más reciente. */
    public List<Enrollment> history(int studentId) {
        studentService.getExistingStudent(studentId);   // 404 si no existe
        return enrollmentRepository.findByStudentId(studentId);
    }

    private void publish(EventType type, Enrollment e, String description) {
        eventPublisher.publish(new AcademicEvent(type, e.getStudent().getId(), e.getStudent().getName(),
                description, e.getSubject().getName(), e.getCourse().getName(), e.getGrade(),
                LocalDateTime.now()));
    }
}
