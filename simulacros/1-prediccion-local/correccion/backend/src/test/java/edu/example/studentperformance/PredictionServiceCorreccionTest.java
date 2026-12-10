package edu.example.studentperformance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Prueba el servicio completo sin base de datos y sin microservicio Python (objetos simulados con Mockito). */
class PredictionServiceCorreccionTest {

    private final EnrollmentService enrollmentService = mock(EnrollmentService.class);
    private final PredictionClient python = mock(PredictionClient.class);
    private final PredictionService service = new PredictionService(enrollmentService,
            new PredictorFactory(python, new LocalPredictionAdapter()));

    @BeforeEach
    void ana() {
        List<Enrollment> history = List.of(enrollment("Algoritmos", 5, 4.0), enrollment("Bases de Datos", 10, 6.0));
        when(enrollmentService.history(1)).thenReturn(history);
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
    void laEstrategiaLocalUsaLasNotasDeLasOtrasMatriculasYNoLlamaAPython() {
        List<EnrollmentPrediction> predictions = service.predictEnrollments(1, "local");
        assertEquals(5.7, predictions.get(0).predictedGrade());   // nota 6 de la otra matrícula, 5 horas
        assertEquals(5.8, predictions.get(1).predictedGrade());   // nota 4 de la otra matrícula, 10 horas
        assertEquals("local", predictions.get(0).strategy());
        verifyNoInteractions(python);
    }

    @Test
    void lasDemasEstrategiasSiguenUsandoPython() {
        when(python.predict(5, Difficulty.MEDIA, "historial", List.of(6.0)))
                .thenReturn(new PredictionResult("historial", 7.5, 1, 6.9));
        when(python.predict(10, Difficulty.MEDIA, "historial", List.of(4.0)))
                .thenReturn(new PredictionResult("historial", 10, 1, 7.6));
        List<EnrollmentPrediction> predictions = service.predictEnrollments(1, "historial");
        assertEquals(6.9, predictions.get(0).predictedGrade());
        assertEquals(7.6, predictions.get(1).predictedGrade());
    }
}
