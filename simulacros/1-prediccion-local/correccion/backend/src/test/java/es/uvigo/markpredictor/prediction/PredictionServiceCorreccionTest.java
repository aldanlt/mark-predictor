package es.uvigo.markpredictor.prediction;

import es.uvigo.markpredictor.client.PredictionClient;
import es.uvigo.markpredictor.client.PredictionResult;
import es.uvigo.markpredictor.dto.EnrollmentPrediction;
import es.uvigo.markpredictor.model.Course;
import es.uvigo.markpredictor.model.Difficulty;
import es.uvigo.markpredictor.model.Enrollment;
import es.uvigo.markpredictor.model.Student;
import es.uvigo.markpredictor.model.Subject;
import es.uvigo.markpredictor.service.EnrollmentService;
import es.uvigo.markpredictor.service.PredictionService;
import es.uvigo.markpredictor.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Prueba el servicio completo sin base de datos y sin microservicio Python (objetos simulados con Mockito). */
class PredictionServiceCorreccionTest {

    private final StudentService studentService = mock(StudentService.class);
    private final EnrollmentService enrollmentService = mock(EnrollmentService.class);
    private final PredictionClient python = mock(PredictionClient.class);
    private final PredictionService service = new PredictionService(studentService, enrollmentService,
            new PredictorFactory(python, new LocalPredictionAdapter()));

    @BeforeEach
    void ana() {
        Student ana = new Student();
        ana.setName("Ana");
        ana.setStudyHours(5);
        ana.setAttendance(80);
        ana.setPreviousGrade(9);
        when(studentService.findById(1L)).thenReturn(ana);
        List<Enrollment> history = List.of(enrollment("Algoritmos", 5, 4.0), enrollment("Bases de Datos", 10, 6.0));
        when(enrollmentService.history(1L)).thenReturn(history);
    }

    private static Enrollment enrollment(String name, double hours, Double grade) {
        Subject subject = new Subject();
        subject.setName(name);
        subject.setDifficulty(Difficulty.MEDIA);
        Course course = new Course();
        course.setName("2025/2026");
        Enrollment enrollment = new Enrollment();
        enrollment.setSubject(subject);
        enrollment.setCourse(course);
        enrollment.setStudyHours(hours);
        enrollment.setGrade(grade);
        return enrollment;
    }

    @Test
    void laPrediccionGeneralLocalNoLlamaAPython() {
        assertEquals(new PredictionResult("local", 46.0, 1.0, 46.0), service.predictStudent(1L, "local"));
        verifyNoInteractions(python);
    }

    @Test
    void laPrediccionPorMatriculaUsaLasNotasDeLasOtrasMatriculas() {
        List<EnrollmentPrediction> predictions = service.predictEnrollments(1L, "local");
        assertEquals(53.0, predictions.get(0).score());   // nota 6 de la otra matrícula, 5 horas
        assertEquals(54.0, predictions.get(1).score());   // nota 4 de la otra matrícula, 10 horas
        assertEquals("local", predictions.get(0).strategy());
        verifyNoInteractions(python);
    }

    @Test
    void lasDemasEstrategiasSiguenUsandoPython() {
        PredictionResult fromPython = new PredictionResult("historial", 70, 1, 66);
        when(python.predict(5, 80, 9, null, "historial", List.of(4.0, 6.0))).thenReturn(fromPython);
        assertSame(fromPython, service.predictStudent(1L, "historial"));
    }
}
