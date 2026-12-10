package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** HT-04 · Adapter: Java (studentId, enrollments, subject, course, grade) -> Python (student, records...). */
class ReportServiceAdapterTest {

    private final ReportServiceClient client = mock(ReportServiceClient.class);
    private final ReportServiceAdapter adapter = new ReportServiceAdapter(client);
    private final AcademicReport report = new JsonReport(1, "Ana", List.of(
            new EnrollmentRecord("Algoritmos", "2024/2025", 3, 3.5),
            new EnrollmentRecord("Inglés", "2025/2026", 2, null)));

    @Test
    @SuppressWarnings("unchecked")
    void reportAdapterTransformsStudentDataCorrectly() {
        // Act
        Map<String, Object> python = adapter.toPythonFormat(report);
        // Assert
        Map<String, Object> student = (Map<String, Object>) python.get("student");
        assertEquals(1, student.get("id"));
        assertEquals("Ana", student.get("name"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void reportAdapterTransformsEnrollmentsCorrectly() {
        List<Map<String, Object>> records = (List<Map<String, Object>>) adapter.toPythonFormat(report).get("records");
        assertEquals(2, records.size());
        assertEquals("Algoritmos", records.get(0).get("name"));          // subject -> name
        assertEquals("2024/2025", records.get(0).get("academic_year"));  // course  -> academic_year
        assertEquals(3.0, records.get(0).get("study_hours"));            // studyHours -> study_hours
        assertEquals(3.5, records.get(0).get("score"));                  // grade   -> score
        assertNull(records.get(1).get("score"));                         // sin nota se mantiene sin nota
    }

    @Test
    void reportAdapterCallsClientWithRequestedFormat() {
        when(client.createReport(eq("json"), anyMap())).thenReturn("{\"student\": {}}");
        String content = adapter.generate(report);
        verify(client).createReport(eq("json"), anyMap());
        assertEquals("{\"student\": {}}", content);
    }
}
