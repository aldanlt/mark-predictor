package edu.example.studentperformance;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** HT-04 · Facade real (con Factory y Adapter reales); solo está simulado el cliente del microservicio. */
class AcademicReportFacadeTest {

    private final MockedServices app = new MockedServices();

    @Test
    @SuppressWarnings("unchecked")
    void reportFacadeGeneratesReportForExistingStudent() {
        // Arrange
        app.history(app.enrollment(1, app.algoritmos, app.course2025, 6.0, 6.2));
        when(app.reportServiceClient.createReport(eq("csv"), anyMap())).thenReturn("contenido csv");
        // Act
        GeneratedReport report = app.reportFacade.generateReport(1, "csv", List.of());
        // Assert
        assertEquals("contenido csv", report.content());
        assertEquals("informe_estudiante_1.csv", report.fileName());
        ArgumentCaptor<Map<String, Object>> sent = ArgumentCaptor.forClass(Map.class);
        verify(app.reportServiceClient).createReport(eq("csv"), sent.capture());
        assertEquals("Ana", ((Map<String, Object>) sent.getValue().get("student")).get("name"));
        assertEquals(1, ((List<?>) sent.getValue().get("records")).size());
    }

    @Test
    void reportFacadeRejectsNonExistingStudent() {
        assertThrows(NotFoundException.class, () -> app.reportFacade.generateReport(99, "csv", List.of()));
        verify(app.reportServiceClient, never()).createReport(any(), any());
    }

    @Test
    void reportFacadeHandlesReportClientFailure() {
        app.history(app.enrollment(1, app.algoritmos, app.course2025, 6.0, 6.2));
        when(app.reportServiceClient.createReport(any(), any()))
                .thenThrow(new ServiceUnavailableException("El servicio de informes no está disponible"));
        assertThrows(ServiceUnavailableException.class, () -> app.reportFacade.generateReport(1, "json", List.of()));
    }
}
