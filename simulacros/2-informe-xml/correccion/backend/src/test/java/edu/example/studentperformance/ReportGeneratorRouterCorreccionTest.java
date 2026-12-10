package edu.example.studentperformance;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReportGeneratorRouterCorreccionTest {

    /** Cliente falso: cuenta las llamadas al microservicio Python. */
    static class FakeClient extends ReportServiceClient {
        int calls;

        @Override
        public String createReport(String format, Map<String, Object> pythonData) {
            calls++;
            return "python-" + format;
        }
    }

    private final FakeClient client = new FakeClient();
    private final ReportGenerator router =
            new ReportGeneratorRouter(new ReportServiceAdapter(client), new XmlReportAdapter());

    @Test
    void elXmlSeGeneraEnJavaSinLlamarAPython() {
        assertTrue(router.generate(new XmlReport(1, "Ana", List.of())).startsWith("<?xml"));
        assertEquals(0, client.calls);
    }

    @Test
    void csvYJsonSiguenGenerandoseEnPython() {
        assertEquals("python-csv", router.generate(new CsvReport(1, "Ana", List.of())));
        assertEquals("python-json", router.generate(new JsonReport(1, "Ana", List.of())));
        assertEquals(2, client.calls);
    }

    @Test
    void funcionaAunqueElInformeEsteDecorado() {
        String xml = router.generate(new StatisticsDecorator(new XmlReport(1, "Ana", List.of())));
        assertTrue(xml.contains("<statistics "), xml);
        assertEquals(0, client.calls);
    }

    @Test
    void springInyectaElRouterCuandoSePideUnReportGenerator() {
        try (var context = new AnnotationConfigApplicationContext(ReportServiceClient.class,
                ReportServiceAdapter.class, XmlReportAdapter.class, ReportGeneratorRouter.class)) {
            assertInstanceOf(ReportGeneratorRouter.class, context.getBean(ReportGenerator.class));
        }
    }

    @Test
    void laFachadaGeneraElXmlConPrediccionesSinCambiarSuConstructor() {
        StudentService students = mock(StudentService.class);
        EnrollmentService enrollments = mock(EnrollmentService.class);
        PredictionService predictions = mock(PredictionService.class);
        when(students.getExistingStudent(1)).thenReturn(new Student(1, "Ana", 5));
        when(enrollments.history(1)).thenReturn(List.of());
        when(predictions.predictEnrollments(1, null)).thenReturn(List.of(
                new EnrollmentPrediction(1, "C & Java", "MEDIA", "2025/2026", 5, null, "dificultad", 7.5, 1, 7.5),
                new EnrollmentPrediction(2, "Redes", "FACIL", "2025/2026", 5, null, "dificultad", 7.5, 1.2, 9)));

        GeneratedReport report = new AcademicReportFacade(students, enrollments, predictions, new ReportFactory(), router)
                .generateReport(1, "xml", List.of("predictions"));

        assertEquals("informe_estudiante_1.xml", report.fileName());
        assertTrue(report.content().contains("<predictions subject=\"C &amp; Java\" academic_year=\"2025/2026\" "
                + "strategy=\"dificultad\" predicted_grade=\"7.5\"/>"), report.content());
        assertTrue(report.content().contains("<predictions subject=\"Redes\" "), report.content());
    }
}
