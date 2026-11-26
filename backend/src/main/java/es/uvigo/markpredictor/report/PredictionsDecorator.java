package es.uvigo.markpredictor.report;

import es.uvigo.markpredictor.dto.EnrollmentPrediction;
import es.uvigo.markpredictor.service.PredictionService;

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
        // Vienen ordenadas del curso más antiguo al más reciente
        List<EnrollmentPrediction> all = predictionService.predictEnrollments(getStudentId(), null);
        List<Map<String, Object>> predictions = new ArrayList<>();
        if (all.isEmpty()) {
            return predictions;   // sin matrículas no hay nada que predecir
        }

        String latestCourse = all.get(all.size() - 1).course();
        for (EnrollmentPrediction p : all) {
            if (p.course().equals(latestCourse)) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("subject", p.subject());
                row.put("academic_year", p.course());
                row.put("strategy", p.strategy());
                row.put("predicted_score", p.score());
                predictions.add(row);
            }
        }
        return predictions;
    }
}
