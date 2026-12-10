package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Montaje común de los tests con Mockito: se SIMULAN los repositorios (MySQL), los clientes de los
 * microservicios (HTTP) y los observadores; los servicios, la fachada y el publicador son los REALES.
 *
 * Datos: Ana (id 1); Algoritmos (10, difícil) e Inglés (11, fácil); cursos 2024/2025 (100) y 2025/2026 (200),
 * con las dos asignaturas en cada uno.
 */
class MockedServices {

    final StudentRepository studentRepository = mock(StudentRepository.class);
    final SubjectRepository subjectRepository = mock(SubjectRepository.class);
    final CourseRepository courseRepository = mock(CourseRepository.class);
    final EnrollmentRepository enrollmentRepository = mock(EnrollmentRepository.class);
    final PredictionClient predictionClient = mock(PredictionClient.class);
    final ReportServiceClient reportServiceClient = mock(ReportServiceClient.class);
    final AcademicEventObserver notificationObserver = mock(AcademicEventObserver.class);
    final AcademicEventObserver activityObserver = mock(AcademicEventObserver.class);

    final AcademicEventPublisher publisher =
            new AcademicEventPublisher(new ArrayList<>(List.of(notificationObserver, activityObserver)));
    final StudentService studentService = new StudentService(studentRepository, predictionClient);
    final SubjectService subjectService = new SubjectService(subjectRepository, courseRepository, enrollmentRepository);
    final CourseService courseService = new CourseService(courseRepository, enrollmentRepository, subjectService);
    final EnrollmentService enrollmentService = new EnrollmentService(enrollmentRepository, studentService,
            subjectService, courseService, publisher);
    final PredictionService predictionService = new PredictionService(enrollmentService, predictionClient);
    final AcademicReportFacade reportFacade = new AcademicReportFacade(studentService, enrollmentService,
            predictionService, new ReportFactory(), new ReportServiceAdapter(reportServiceClient));

    final Student ana = TestData.student(1, "Ana");
    final Subject algoritmos = TestData.subject(10, "Algoritmos", Difficulty.DIFICIL);
    final Subject ingles = TestData.subject(11, "Inglés", Difficulty.FACIL);
    final Course course2024 = TestData.course(100, 2024, algoritmos, ingles);
    final Course course2025 = TestData.course(200, 2025, algoritmos, ingles);

    MockedServices() {
        when(studentRepository.findById(1)).thenReturn(ana);
        when(subjectRepository.findById(10)).thenReturn(algoritmos);
        when(subjectRepository.findById(11)).thenReturn(ingles);
        when(courseRepository.findById(100)).thenReturn(course2024);
        when(courseRepository.findById(200)).thenReturn(course2025);
        // El microservicio "responde" siempre lo mismo: así ningún test hace una petición HTTP real
        when(predictionClient.predict(anyDouble(), any(), any(), anyList()))
                .thenReturn(new PredictionResult("dificultad", 6.0, 0.8, 4.8));
    }

    /** Matrícula ya guardada de Ana, con id. */
    Enrollment enrollment(int id, Subject subject, Course course, double studyHours, Double grade) {
        return TestData.enrollment(id, ana, subject, course, studyHours, grade);
    }

    /** Ana tiene estas matrículas en el repositorio. */
    void history(Enrollment... enrollments) {
        when(enrollmentRepository.findByStudentId(1)).thenReturn(List.of(enrollments));
        for (Enrollment e : enrollments) {
            when(enrollmentRepository.findById(e.getId())).thenReturn(e);
        }
    }
}
