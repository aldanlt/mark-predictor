package es.uvigo.markpredictor.report;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class XmlReportCorreccionTest {

    private final ReportFactory factory = new ReportFactory();

    @ParameterizedTest
    @ValueSource(strings = {"xml", "XML", "Xml"})
    void laFactoriaCreaInformesXml(String format) {
        assertInstanceOf(XmlReport.class, factory.createReport(format, 1L, "Ana", List.of()));
    }

    @Test
    void tieneSuFormatoSuTipoYSuNombreDeFichero() {
        AcademicReport report = factory.createReport("xml", 7L, "Ana", List.of());
        assertEquals("xml", report.getFormat());
        assertEquals("application/xml; charset=UTF-8", report.getContentType());
        assertEquals("informe_estudiante_7.xml", report.getFileName());
    }

    @Test
    void losFormatosDeSiempreSiguenFuncionando() {
        assertInstanceOf(CsvReport.class, factory.createReport("csv", 1L, "Ana", List.of()));
        assertInstanceOf(JsonReport.class, factory.createReport("json", 1L, "Ana", List.of()));
    }
}
