package es.uvigo.markpredictor.service;

import es.uvigo.markpredictor.client.PredictionResult;
import es.uvigo.markpredictor.dto.StudentSummary;
import es.uvigo.markpredictor.model.Enrollment;
import es.uvigo.markpredictor.model.Student;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PATRÓN FACADE: para el resumen hacen falta tres servicios; el controlador
 * solo llama a summary(id) y no sabe qué pasos hay detrás.
 */
@Service
public class StudentSummaryFacade {

    private final StudentService studentService;
    private final EnrollmentService enrollmentService;
    private final PredictionService predictionService;

    public StudentSummaryFacade(StudentService studentService, EnrollmentService enrollmentService,
                                PredictionService predictionService) {
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
        this.predictionService = predictionService;
    }

    public StudentSummary summary(Long studentId) {
        Student student = studentService.findById(studentId);                         // 1. datos
        List<Enrollment> history = enrollmentService.history(studentId);              // 2. historial
        PredictionResult prediction = predictionService.predictStudent(studentId, null); // 3. predicción

        double sum = 0;
        int graded = 0;
        for (Enrollment e : history) {
            if (e.getGrade() != null) {
                sum += e.getGrade();
                graded++;
            }
        }
        Double average = graded == 0 ? null : Math.round(sum / graded * 100) / 100.0;
        return new StudentSummary(student.getName(), history.size(), average,
                prediction.strategy(), prediction.score());
    }
}
