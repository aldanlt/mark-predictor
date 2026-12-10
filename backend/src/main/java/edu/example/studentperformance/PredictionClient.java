package edu.example.studentperformance;

import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Llama al microservicio Python de predicciones (POST /predict).
 * Java no calcula nada: solo envía los datos y la estrategia elegida.
 */
@Component
public class PredictionClient {

    private final RestTemplate restTemplate = RestClients.create();
    private final String url = AppConfig.getInstance().getPredictionServiceUrl() + "/predict";

    /** Predicción sencilla: solo con las horas de estudio (estrategia básica). Devuelve la nota prevista (0-10). */
    public double requestPrediction(double studyHours) {
        return predict(studyHours, null, "basica", List.of()).predictedGrade();
    }

    /**
     * Predicción de una matrícula.
     * @param difficulty null -> sin coeficiente de dificultad
     * @param strategy   "basica", "dificultad" o "historial"; null -> la predeterminada (dificultad)
     * @param grades     calificaciones históricas del estudiante (para la estrategia "historial")
     */
    public PredictionResult predict(double studyHours, Difficulty difficulty, String strategy, List<Double> grades) {
        Map<String, Object> body = new HashMap<>();
        body.put("study_hours", studyHours);
        body.put("grades", grades);
        if (difficulty != null) {
            body.put("difficulty", difficulty.name());
        }
        if (strategy != null && !strategy.isBlank()) {
            body.put("strategy", strategy);
        }
        try {
            return restTemplate.postForObject(url, body, PredictionResult.class);
        } catch (HttpClientErrorException e) {
            // El servicio responde 400, por ejemplo con una estrategia que no existe
            throw new BadRequestException("Estrategia de predicción no válida: usa basica, dificultad o historial");
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("El servicio de predicciones no está disponible");
        }
    }
}
