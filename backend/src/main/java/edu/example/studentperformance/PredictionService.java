package edu.example.studentperformance;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Prepara los datos para las predicciones de las matrículas. El cálculo lo hace siempre el microservicio Python,
 * con la estrategia que elija el usuario (patrón Strategy, P8 · HU-02).
 */
@Service
public class PredictionService {

    private final EnrollmentService enrollmentService;
    private final PredictionClient predictionClient;

    public PredictionService(EnrollmentService enrollmentService, PredictionClient predictionClient) {
        this.enrollmentService = enrollmentService;
        this.predictionClient = predictionClient;
    }

    /** Una predicción por matrícula, con las horas de esa matrícula y la dificultad de la asignatura. */
    public List<EnrollmentPrediction> predictEnrollments(int studentId, String strategy) {
        List<Enrollment> history = enrollmentService.history(studentId);
        return predict(history, history, strategy);
    }

    /**
     * Predicciones solo de las matrículas del curso académico más reciente del estudiante
     * (el de fecha de inicio más tardía). Las del resto de cursos no se piden al microservicio.
     */
    public List<EnrollmentPrediction> predictLatestCourse(int studentId, String strategy) {
        List<Enrollment> history = enrollmentService.history(studentId);
        Course latest = null;
        for (Enrollment e : history) {
            if (latest == null || e.getCourse().getStartDate().isAfter(latest.getStartDate())) {
                latest = e.getCourse();
            }
        }
        List<Enrollment> latestEnrollments = new ArrayList<>();
        for (Enrollment e : history) {
            if (e.getCourse().getId() == latest.getId()) {
                latestEnrollments.add(e);
            }
        }
        return predict(latestEnrollments, history, strategy);
    }

    /** Pide al microservicio la predicción de cada matrícula de la lista. */
    private List<EnrollmentPrediction> predict(List<Enrollment> enrollments, List<Enrollment> history,
                                               String strategy) {
        List<EnrollmentPrediction> predictions = new ArrayList<>();
        for (Enrollment e : enrollments) {
            // Las notas "históricas" son las del resto de matrículas del estudiante
            List<Double> grades = gradesExcept(history, e);
            PredictionResult r = predictionClient.predict(e.getStudyHours(), e.getSubject().getDifficulty(),
                    strategy, grades);
            predictions.add(new EnrollmentPrediction(e.getId(), e.getSubject().getName(),
                    e.getSubject().getDifficulty().name(), e.getCourse().getName(), e.getStudyHours(),
                    e.getGrade(), r.strategy(), r.base(), r.coefficient(), r.predictedGrade()));
        }
        return predictions;
    }

    /** Notas registradas en el historial, sin contar la matrícula indicada. */
    private List<Double> gradesExcept(List<Enrollment> history, Enrollment excluded) {
        List<Double> grades = new ArrayList<>();
        for (Enrollment e : history) {
            if (e != excluded && e.getGrade() != null) {
                grades.add(e.getGrade());
            }
        }
        return grades;
    }
}
