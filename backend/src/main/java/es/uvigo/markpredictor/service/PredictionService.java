package es.uvigo.markpredictor.service;

import es.uvigo.markpredictor.client.PredictionClient;
import es.uvigo.markpredictor.client.PredictionResult;
import es.uvigo.markpredictor.dto.EnrollmentPrediction;
import es.uvigo.markpredictor.model.Enrollment;
import es.uvigo.markpredictor.model.Student;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Prepara los datos para las predicciones. El cálculo lo hace siempre el microservicio Python,
 * con la estrategia que elija el usuario (patrón Strategy, P8 · HU-02).
 */
@Service
public class PredictionService {

    private final StudentService studentService;
    private final EnrollmentService enrollmentService;
    private final PredictionClient predictionClient;

    public PredictionService(StudentService studentService, EnrollmentService enrollmentService,
                             PredictionClient predictionClient) {
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
        this.predictionClient = predictionClient;
    }

    /** Predicción general del estudiante. */
    public PredictionResult predictStudent(Long studentId, String strategy) {
        Student s = studentService.findById(studentId);
        List<Double> grades = gradesExcept(enrollmentService.history(studentId), null);
        return predictionClient.predict(s.getStudyHours(), s.getAttendance(), s.getPreviousGrade(),
                null, strategy, grades);
    }

    /** Una predicción por matrícula, con las horas de esa matrícula y la dificultad de la asignatura. */
    public List<EnrollmentPrediction> predictEnrollments(Long studentId, String strategy) {
        Student s = studentService.findById(studentId);
        List<Enrollment> history = enrollmentService.history(studentId);
        List<EnrollmentPrediction> predictions = new ArrayList<>();
        for (Enrollment e : history) {
            // Las notas "históricas" son las del resto de matrículas del estudiante
            List<Double> grades = gradesExcept(history, e);
            PredictionResult r = predictionClient.predict(e.getStudyHours(), s.getAttendance(),
                    s.getPreviousGrade(), e.getSubject().getDifficulty(), strategy, grades);
            predictions.add(new EnrollmentPrediction(e.getId(), e.getSubject().getName(),
                    e.getSubject().getDifficulty().name(), e.getCourse().getName(), e.getStudyHours(),
                    e.getGrade(), r.strategy(), r.base(), r.coefficient(), r.score()));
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
