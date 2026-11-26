package es.uvigo.markpredictor.report;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RiskDecoratorTest {

    @Test
    @SuppressWarnings("unchecked")
    void calculaElRiesgoConLaClaseDada() {
        AcademicReport basico = new CsvReport(1L, "Ana", List.of(
                new EnrollmentRecord("Algoritmos", "2024/2025", 3, 3.5),
                new EnrollmentRecord("Algoritmos", "2025/2026", 6, 6.2),
                new EnrollmentRecord("Ingeniería del Software", "2025/2026", 5, null)));

        AcademicReport informe = new RiskDecorator(new StatisticsDecorator(basico));
        Map<String, Object> riesgo = (Map<String, Object>) informe.getExtraSections().get("risk");

        assertEquals("ALTO", riesgo.get("risk_level"));          // media 4.85 < 5
        assertEquals(2, riesgo.get("graded_enrollments"));
        assertEquals(4.67, riesgo.get("average_study_hours"));   // (3 + 6 + 5) / 3
        assertEquals(List.of("statistics", "risk"), List.copyOf(informe.getExtraSections().keySet()));
    }
}
