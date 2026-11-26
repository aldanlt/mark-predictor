package es.uvigo.markpredictor.client;

import es.uvigo.markpredictor.config.AppConfig;
import es.uvigo.markpredictor.exception.BadRequestException;
import es.uvigo.markpredictor.exception.ServiceUnavailableException;
import es.uvigo.markpredictor.model.Difficulty;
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

    private final RestTemplate restTemplate = new RestTemplate();
    private final String url = AppConfig.getInstance().getPredictionServiceUrl() + "/predict";

    /**
     * @param difficulty null -> predicción general (sin coeficiente)
     * @param strategy   "basica", "dificultad" o "historial"; null -> la predeterminada (dificultad)
     * @param grades     calificaciones históricas del estudiante (para la estrategia "historial")
     */
    public PredictionResult predict(double studyHours, double attendance, double previousGrade,
                                    Difficulty difficulty, String strategy, List<Double> grades) {
        Map<String, Object> body = new HashMap<>();
        body.put("study_hours", studyHours);
        body.put("attendance", attendance);
        body.put("previous_grade", previousGrade);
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
            throw new BadRequestException("Estrategia de predicción no válida: usa basica, dificultad, historial, asistencia o modelo");
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("El servicio de predicciones no está disponible");
        }
    }
}
