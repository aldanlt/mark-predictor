package es.uvigo.markpredictor.report;

import es.uvigo.markpredictor.client.PredictionResult;
import es.uvigo.markpredictor.model.Student;
import es.uvigo.markpredictor.service.EnrollmentService;
import es.uvigo.markpredictor.service.PredictionService;
import es.uvigo.markpredictor.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class TrendDecoratorCorreccionTest {

    private final PredictionService predictions = mock(PredictionService.class);

    private static AcademicReport report(Double... grades) {
        List<EnrollmentRecord> records = new ArrayList<>();
        for (Double grade : grades) {
            records.add(new EnrollmentRecord("Asignatura", "2025/2026", 5, grade));
        }
        return new CsvReport(1L, "Ana", records);
    }

    private void pythonPredicts(double score) {
        when(predictions.predictStudent(1L, "tendencia"))
                .thenReturn(new PredictionResult("tendencia", score, 1, score));
    }

    private Object trend(AcademicReport report) {
        return new TrendDecorator(report, predictions).getExtraSections().get("trend");
    }

    @Test
    void esUnDecorador() {
        assertInstanceOf(ReportDecorator.class, new TrendDecorator(report(), predictions));
    }

    @Test
    void comparaLaMediaConLaPrediccion() {
        pythonPredicts(80);
        assertEquals(Map.of("current_average", 50.0, "predicted_score", 80.0, "direction", "SUBE"),
                trend(report(4.0, 6.0)));
    }

    /** La media de 4 y 6 es 50 sobre 100. Solo SUBE o BAJA si la diferencia es MAYOR que 5. */
    @ParameterizedTest
    @CsvSource({"55.01, SUBE", "55, ESTABLE", "50, ESTABLE", "45, ESTABLE", "44.99, BAJA"})
    void laDireccionDependeDeLaDiferencia(double score, String direction) {
        pythonPredicts(score);
        assertEquals(direction, ((Map<?, ?>) trend(report(4.0, 6.0))).get("direction"));
    }

    @Test
    void lasMatriculasSinNotaNoCuentan() {
        pythonPredicts(80);
        assertEquals(50.0, ((Map<?, ?>) trend(report(4.0, null, 6.0))).get("current_average"));
    }

    @Test
    void conMenosDeDosNotasNoHayDatosNiSeLlamaAPython() {
        assertEquals(Map.of("direction", "SIN DATOS"), trend(report()));
        assertEquals(Map.of("direction", "SIN DATOS"), trend(report(6.0, null)));
        verifyNoInteractions(predictions);
    }

    @Test
    void seCombinaConOtrosDecoradores() {
        pythonPredicts(80);
        AcademicReport report = new TrendDecorator(new StatisticsDecorator(report(4.0, 6.0)), predictions);
        assertEquals(List.of("statistics", "trend"), List.copyOf(report.getExtraSections().keySet()));
        assertEquals("csv", report.getFormat());
    }

    @Test
    void laFachadaSoloAnadeLaTendenciaSiSePide() {
        StudentService students = mock(StudentService.class);
        EnrollmentService enrollments = mock(EnrollmentService.class);
        Student ana = mock(Student.class);
        when(ana.getId()).thenReturn(1L);
        when(ana.getName()).thenReturn("Ana");
        when(students.findById(1L)).thenReturn(ana);
        when(enrollments.history(1L)).thenReturn(List.of());
        // Generador falso: devuelve los nombres de las secciones del informe
        AcademicReportFacade facade = new AcademicReportFacade(students, enrollments, predictions,
                new ReportFactory(), report -> report.getExtraSections().keySet().toString());

        assertEquals("[trend]", facade.generateReport(1L, "csv", false, false, false, true).content());
        assertEquals("[statistics, summary, trend]",
                facade.generateReport(1L, "csv", true, false, true, true).content());
        assertFalse(facade.generateReport(1L, "csv", true, false, true, false).content().contains("trend"));
        assertEquals("[]", facade.generateReport(1L, "csv").content());
    }
}
