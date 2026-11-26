package es.uvigo.markpredictor.report;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportDecoratorTest {

    private final List<EnrollmentRecord> historial = List.of(
            new EnrollmentRecord("Algoritmos", "2024/2025", 3, 3.5),
            new EnrollmentRecord("Algoritmos", "2025/2026", 6, 6.2),
            new EnrollmentRecord("Ingeniería del Software", "2025/2026", 5, null));

    private final AcademicReport basico = new CsvReport(1L, "Ana", historial);

    @Test
    void elInformeBasicoNoTieneSeccionesExtra() {
        assertTrue(basico.getExtraSections().isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void estadisticasSoloCuentanLasMatriculasConNota() {
        AcademicReport informe = new StatisticsDecorator(basico);
        Map<String, Object> estadisticas = (Map<String, Object>) informe.getExtraSections().get("statistics");

        assertEquals(3, estadisticas.get("total_enrollments"));
        assertEquals(1, estadisticas.get("passed"));
        assertEquals(1, estadisticas.get("failed"));
        assertEquals(4.85, estadisticas.get("average_grade"));
    }

    @Test
    void losDecoradoresSeCombinanYConservanElFormato() {
        AcademicReport informe = new SummaryDecorator(new StatisticsDecorator(basico));

        assertEquals(List.of("statistics", "summary"), List.copyOf(informe.getExtraSections().keySet()));
        assertEquals("csv", informe.getFormat());                         // delega en el informe decorado
        assertEquals("informe_estudiante_1.csv", informe.getFileName());
        assertEquals(3, informe.getEnrollments().size());
    }

    @Test
    @SuppressWarnings("unchecked")
    void resumenSinNotasLoIndica() {
        AcademicReport sinNotas = new JsonReport(2L, "Bruno",
                List.of(new EnrollmentRecord("Bases de Datos", "2025/2026", 8, null)));
        Map<String, Object> resumen = (Map<String, Object>) new SummaryDecorator(sinNotas)
                .getExtraSections().get("summary");

        assertEquals("Sin calificaciones", resumen.get("best_subject"));
        assertEquals(1, resumen.get("academic_years"));
    }
}
