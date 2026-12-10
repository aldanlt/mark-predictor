package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** HT-04 · Factory. */
class ReportFactoryTest {

    private final ReportFactory factory = new ReportFactory();
    private final List<EnrollmentRecord> records = List.of(new EnrollmentRecord("Algoritmos", "2025/2026", 6, 6.2));

    @Test
    void reportFactoryCreatesCsvReport() {
        AcademicReport report = factory.createReport("csv", 1, "Ana", records);
        assertInstanceOf(CsvReport.class, report);
        assertEquals("Ana", report.getStudentName());
        assertEquals(records, report.getEnrollments());
    }

    @Test
    void reportFactoryCreatesJsonReport() {
        AcademicReport report = factory.createReport("json", 1, "Ana", records);
        assertInstanceOf(JsonReport.class, report);
        assertEquals("informe_estudiante_1.json", report.getFileName());
    }

    @Test
    void reportFactoryRejectsNullFormat() {
        assertThrows(BadRequestException.class, () -> factory.createReport(null, 1, "Ana", records));
    }

    @Test
    void reportFactoryRejectsUnsupportedFormat() {
        assertThrows(BadRequestException.class, () -> factory.createReport("pdf", 1, "Ana", records));
    }
}
