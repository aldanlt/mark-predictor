package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/** HT-06 · Decorator. Historial de ejemplo del enunciado: notas 8, 4, 6, 5 y una sin nota. */
class DecoratorTest {

    private static final List<EnrollmentRecord> HISTORY = List.of(
            new EnrollmentRecord("Bases de Datos", "2024/2025", 5, 8.0),
            new EnrollmentRecord("Algoritmos", "2024/2025", 3, 4.0),
            new EnrollmentRecord("Algoritmos", "2025/2026", 6, 6.0),
            new EnrollmentRecord("Inglés", "2025/2026", 2, 5.0),
            new EnrollmentRecord("Física", "2025/2026", 4, null));

    private final AcademicReport basic = new CsvReport(1, "Ana", HISTORY);

    @SuppressWarnings("unchecked")
    private static Map<String, Object> section(AcademicReport report, String name) {
        return (Map<String, Object>) report.getExtraSections().get(name);
    }

    private Map<String, Object> statistics() {
        return section(new StatisticsDecorator(basic), "statistics");
    }

    private Map<String, Object> summary() {
        return section(new SummaryDecorator(basic), "summary");
    }

    @Test
    void statisticsDecoratorCalculatesTotalEnrollments() {
        assertEquals(5, statistics().get("total_enrollments"));
    }

    @Test
    void statisticsDecoratorCalculatesPassedSubjects() {
        assertEquals(3, statistics().get("passed"));   // 8, 6 y 5 (el 5 aprueba)
    }

    @Test
    void statisticsDecoratorCalculatesFailedSubjects() {
        assertEquals(1, statistics().get("failed"));   // el 4
    }

    @Test
    void statisticsDecoratorCalculatesAverageIgnoringNullGrades() {
        assertEquals(5.75, statistics().get("average_grade"));   // (8 + 4 + 6 + 5) / 4
    }

    @Test
    void statisticsDecoratorHandlesEmptyAcademicHistory() {
        Map<String, Object> empty = section(new StatisticsDecorator(new CsvReport(1, "Ana", List.of())), "statistics");
        assertEquals(0, empty.get("total_enrollments"));
        assertEquals(0, empty.get("passed"));
        assertEquals(0, empty.get("failed"));
        assertEquals("Sin calificaciones", empty.get("average_grade"));   // media no disponible
    }

    @Test
    void summaryDecoratorFindsHighestGrade() {
        assertEquals("Bases de Datos (2024/2025): 8.0", summary().get("best_subject"));
    }

    @Test
    void summaryDecoratorFindsLowestGrade() {
        assertEquals("Algoritmos (2024/2025): 4.0", summary().get("worst_subject"));
    }

    @Test
    void summaryDecoratorCountsDifferentAcademicCourses() {
        assertEquals(2, summary().get("academic_years"));
    }

    @Test
    void predictionDecoratorUsesMostRecentCourse() {
        // Arrange: una matrícula de 2024/2025 (3 h) y dos de 2025/2026 (6 h y 2 h)
        MockedServices app = new MockedServices();
        app.history(app.enrollment(1, app.algoritmos, app.course2024, 3.0, 4.0),
                app.enrollment(2, app.algoritmos, app.course2025, 6.0, null),
                app.enrollment(3, app.ingles, app.course2025, 2.0, null));
        AcademicReport report = new PredictionsDecorator(new JsonReport(1, "Ana", HISTORY), app.predictionService);
        // Act
        List<?> predictions = (List<?>) report.getExtraSections().get("predictions");
        // Assert: solo se piden las dos del curso más reciente
        verify(app.predictionClient, times(2)).predict(anyDouble(), any(), any(), anyList());
        verify(app.predictionClient, never()).predict(eq(3.0), any(), any(), anyList());
        assertEquals(2, predictions.size());
        for (Object row : predictions) {
            assertEquals("2025/2026", ((Map<?, ?>) row).get("academic_year"));
        }
    }

    @Test
    void predictionDecoratorHandlesMissingEnrollments() {
        MockedServices app = new MockedServices();
        AcademicReport report = new PredictionsDecorator(new JsonReport(1, "Ana", List.of()), app.predictionService);
        assertEquals(List.of(), report.getExtraSections().get("predictions"));
        verifyNoInteractions(app.predictionClient);
    }

    @Test
    void combinedDecoratorsPreserveAllReportInformation() {
        // Arrange
        MockedServices app = new MockedServices();
        app.history(app.enrollment(1, app.algoritmos, app.course2025, 6.0, 6.0));
        // Act
        AcademicReport report = new SummaryDecorator(
                new PredictionsDecorator(new StatisticsDecorator(basic), app.predictionService));
        Map<String, Object> sections = report.getExtraSections();
        // Assert: el informe original se conserva...
        assertEquals("csv", report.getFormat());
        assertEquals(1, report.getStudentId());
        assertEquals("Ana", report.getStudentName());
        assertEquals(HISTORY, report.getEnrollments());
        // ...y tiene las tres secciones adicionales
        assertEquals(List.of("statistics", "predictions", "summary"), List.copyOf(sections.keySet()));
        assertTrue(basic.getExtraSections().isEmpty());
    }
}
