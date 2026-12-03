package es.uvigo.markpredictor.report;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XmlReportAdapterCorreccionTest {

    private final ReportGenerator adapter = new XmlReportAdapter();

    private static AcademicReport report(String student, EnrollmentRecord... enrollments) {
        return new XmlReport(1L, student, List.of(enrollments));
    }

    @Test
    void generaElDocumentoCompleto() {
        String xml = adapter.generate(report("Ana",
                new EnrollmentRecord("Algoritmos", "2024/2025", 3, 3.5),
                new EnrollmentRecord("Algoritmos", "2025/2026", 6, 6.2)));
        assertEquals("""
                <?xml version="1.0" encoding="UTF-8"?>
                <report owner="Ana">
                  <enrollment subject="Algoritmos" course="2024/2025" hours="3.0" grade="3.5"/>
                  <enrollment subject="Algoritmos" course="2025/2026" hours="6.0" grade="6.2"/>
                </report>
                """, xml);
    }

    @Test
    void unaMatriculaSinNotaDejaElAtributoVacio() {
        String xml = adapter.generate(report("Ana", new EnrollmentRecord("Redes", "2025/2026", 4, null)));
        assertTrue(xml.contains("<enrollment subject=\"Redes\" course=\"2025/2026\" hours=\"4.0\" grade=\"\"/>"), xml);
    }

    @Test
    void unEstudianteSinMatriculasTieneUnInformeVacio() {
        assertEquals("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<report owner=\"Ana\">\n</report>\n",
                adapter.generate(report("Ana")));
    }

    @Test
    void dosInformesSeguidosNoSeMezclan() {
        adapter.generate(report("Ana", new EnrollmentRecord("Algoritmos", "2025/2026", 6, 6.2)));
        String second = adapter.generate(report("Bruno", new EnrollmentRecord("Redes", "2025/2026", 4, 8.0)));
        assertFalse(second.contains("Ana"), second);
        assertFalse(second.contains("Algoritmos"), second);
    }

    @Test
    void incluyeLaSeccionDeUnDecorador() {
        String xml = adapter.generate(new StatisticsDecorator(
                report("Ana", new EnrollmentRecord("Algoritmos", "2025/2026", 6, 6.2))));
        assertTrue(xml.contains(
                "<statistics total_enrollments=\"1\" passed=\"1\" failed=\"0\" average_grade=\"6.2\"/>"), xml);
    }

    @Test
    void incluyeVariosDecoradoresEnOrden() {
        String xml = adapter.generate(new SummaryDecorator(new StatisticsDecorator(
                report("Ana", new EnrollmentRecord("Algoritmos", "2025/2026", 6, 6.2)))));
        assertTrue(xml.indexOf("<enrollment ") < xml.indexOf("<statistics "), xml);
        assertTrue(xml.indexOf("<statistics ") < xml.indexOf("<summary "), xml);
    }
}
