package edu.example.studentperformance;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Respuesta del microservicio de predicciones:
 * {"strategy": "dificultad", "base": 7.5, "coefficient": 1.2, "predicted_grade": 9.0}
 */
public record PredictionResult(String strategy, double base, double coefficient,
                               @JsonProperty("predicted_grade") double predictedGrade) {
}
