package es.uvigo.markpredictor.report;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoggingReportGeneratorTest {

    @Test
    void elProxyDevuelveLoMismoQueElObjetoReal() {
        ReportServiceAdapter real = new ReportServiceAdapter(new ReportServiceAdapterTest.FakeClient());
        ReportGenerator proxy = new LoggingReportGenerator(real);
        AcademicReport report = new CsvReport(1L, "Ana", List.of());

        assertEquals("contenido generado", proxy.generate(report));
    }
}
