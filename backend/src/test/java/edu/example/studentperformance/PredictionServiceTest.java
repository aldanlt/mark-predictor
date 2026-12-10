package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** HT-03 · PredictionService real; el cliente del microservicio está simulado (sin HTTP). */
class PredictionServiceTest {

    private final MockedServices app = new MockedServices();

    @Test
    void predictionClientReceivesCorrectStudyHours() {
        // Arrange
        app.history(app.enrollment(1, app.algoritmos, app.course2025, 3.5, null));
        // Act
        app.predictionService.predictEnrollments(1, null);
        // Assert
        verify(app.predictionClient).predict(eq(3.5), any(), any(), anyList());
    }

    @Test
    void predictionClientReceivesCorrectDifficulty() {
        app.history(app.enrollment(1, app.ingles, app.course2025, 2.0, null));
        app.predictionService.predictEnrollments(1, null);
        verify(app.predictionClient).predict(anyDouble(), eq(Difficulty.FACIL), any(), anyList());
    }

    @Test
    void predictionClientReceivesSelectedStrategy() {
        app.history(app.enrollment(1, app.algoritmos, app.course2025, 3.5, null));
        app.predictionService.predictEnrollments(1, "historial");
        verify(app.predictionClient).predict(anyDouble(), any(), eq("historial"), anyList());
    }

    @Test
    void predictionServiceHandlesClientFailure() {
        // Arrange: el microservicio no responde
        app.history(app.enrollment(1, app.algoritmos, app.course2025, 3.5, null));
        when(app.predictionClient.predict(anyDouble(), any(), any(), anyList()))
                .thenThrow(new ServiceUnavailableException("El servicio de predicciones no está disponible"));
        // Act + Assert: el fallo llega a quien llama, sin un resultado inventado
        assertThrows(ServiceUnavailableException.class, () -> app.predictionService.predictEnrollments(1, null));
    }
}
