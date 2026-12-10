package edu.example.studentperformance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        return new CsvReport(1, "Ana", records);
    }

    /** La predicción que devolverá el servicio para las notas 4 y 6. */
    private void pythonPredicts(double grade) {
        when(predictions.predictTrend(List.of(4.0, 6.0))).thenReturn(grade);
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
        pythonPredicts(8);
        assertEquals(Map.of("current_average", 5.0, "predicted_grade", 8.0, "direction", "SUBE"),
                trend(report(4.0, 6.0)));
    }

    /** La media de 4 y 6 es 5. Solo SUBE o BAJA si la diferencia es MAYOR que 0.5. */
    @ParameterizedTest
    @CsvSource({"5.51, SUBE", "5.5, ESTABLE", "5, ESTABLE", "4.5, ESTABLE", "4.49, BAJA"})
    void laDireccionDependeDeLaDiferencia(double grade, String direction) {
        pythonPredicts(grade);
        assertEquals(direction, ((Map<?, ?>) trend(report(4.0, 6.0))).get("direction"));
    }

    @Test
    void lasMatriculasSinNotaNoCuentan() {
        pythonPredicts(8);
        assertEquals(5.0, ((Map<?, ?>) trend(report(4.0, null, 6.0))).get("current_average"));
    }

    @Test
    void conMenosDeDosNotasNoHayDatosNiSeLlamaAPython() {
        assertEquals(Map.of("direction", "SIN DATOS"), trend(report()));
        assertEquals(Map.of("direction", "SIN DATOS"), trend(report(6.0, null)));
        verifyNoInteractions(predictions);
    }

    @Test
    void seCombinaConOtrosDecoradores() {
        pythonPredicts(8);
        AcademicReport report = new TrendDecorator(new StatisticsDecorator(report(4.0, 6.0)), predictions);
        assertEquals(List.of("statistics", "trend"), List.copyOf(report.getExtraSections().keySet()));
        assertEquals("csv", report.getFormat());
    }

    @Test
    void laFachadaSoloAnadeLaTendenciaSiSePide() {
        StudentService students = mock(StudentService.class);
        EnrollmentService enrollments = mock(EnrollmentService.class);
        when(students.getExistingStudent(1)).thenReturn(new Student(1, "Ana", 5));
        when(enrollments.history(1)).thenReturn(List.of());
        // Generador falso: devuelve los nombres de las secciones del informe
        AcademicReportFacade facade = new AcademicReportFacade(students, enrollments, predictions,
                new ReportFactory(), report -> report.getExtraSections().keySet().toString());

        assertEquals("[trend]", facade.generateReport(1, "csv", List.of("trend")).content());
        assertEquals("[statistics, summary, trend]",
                facade.generateReport(1, "csv", List.of("statistics", "summary", "trend")).content());
        assertEquals("[]", facade.generateReport(1, "csv", List.of()).content());
    }

    @Test
    void elServicioPideLaEstrategiaTendenciaAPython() {
        PredictionClient python = mock(PredictionClient.class);
        when(python.predict(0, null, "tendencia", List.of(4.0, 6.0)))
                .thenReturn(new PredictionResult("tendencia", 8, 1, 8));
        assertEquals(8, new PredictionService(null, python).predictTrend(List.of(4.0, 6.0)));
    }
}
