package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Decorador 2: predicciones de las matrículas del curso académico más reciente.
 * Las calcula el microservicio Python (a través de PredictionService) con la estrategia predeterminada.
 */
public class PredictionsDecorator extends ReportDecorator {

    private final PredictionService predictionService;

    public PredictionsDecorator(AcademicReport report, PredictionService predictionService) {
        super(report);
        this.predictionService = predictionService;
    }

    @Override
    protected String getSectionName() {
        return "predictions";
    }

    @Override
    protected Object buildSection() {
        List<Map<String, Object>> predictions = new ArrayList<>();
        if (getEnrollments().isEmpty()) {
            return predictions;   // sin matrículas no hay nada que predecir
        }

        // Solo se piden al microservicio las predicciones del curso más reciente
        for (EnrollmentPrediction p : predictionService.predictLatestCourse(getStudentId(), null)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("subject", p.subject());
            row.put("academic_year", p.course());
            row.put("strategy", p.strategy());
            row.put("predicted_grade", p.predictedGrade());
            predictions.add(row);
        }
        return predictions;
    }
}
