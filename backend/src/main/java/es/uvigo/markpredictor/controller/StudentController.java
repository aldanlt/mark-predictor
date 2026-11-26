package es.uvigo.markpredictor.controller;

import es.uvigo.markpredictor.client.PredictionResult;
import es.uvigo.markpredictor.dto.EnrollmentPrediction;
import es.uvigo.markpredictor.dto.StudentRequest;
import es.uvigo.markpredictor.dto.StudentSummary;
import es.uvigo.markpredictor.model.Enrollment;
import es.uvigo.markpredictor.model.Student;
import es.uvigo.markpredictor.service.EnrollmentService;
import es.uvigo.markpredictor.service.PredictionService;
import es.uvigo.markpredictor.service.StudentService;
import es.uvigo.markpredictor.service.StudentSummaryFacade;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final EnrollmentService enrollmentService;
    private final PredictionService predictionService;
    private final StudentSummaryFacade summaryFacade;

    public StudentController(StudentService studentService, EnrollmentService enrollmentService,
                             PredictionService predictionService, StudentSummaryFacade summaryFacade) {
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
        this.predictionService = predictionService;
        this.summaryFacade = summaryFacade;
    }

    /** Resumen del estudiante en una sola llamada (patrón Facade). */
    @GetMapping("/{id}/summary")
    public StudentSummary summary(@PathVariable Long id) {
        return summaryFacade.summary(id);
    }

    @GetMapping
    public List<Student> findAll() {
        return studentService.findAll();
    }

    @GetMapping("/{id}")
    public Student findById(@PathVariable Long id) {
        return studentService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@RequestBody StudentRequest request) {
        return studentService.create(request);
    }

    @PutMapping("/{id}")
    public Student update(@PathVariable Long id, @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        studentService.delete(id);
    }

    /** Historial académico completo. */
    @GetMapping("/{id}/enrollments")
    public List<Enrollment> history(@PathVariable Long id) {
        return enrollmentService.history(id);
    }

    /** Predicción general. Ejemplo: /api/students/1/prediction?strategy=historial */
    @GetMapping("/{id}/prediction")
    public PredictionResult prediction(@PathVariable Long id, @RequestParam(required = false) String strategy) {
        return predictionService.predictStudent(id, strategy);
    }

    /** Predicción de cada matrícula con la estrategia elegida (por defecto, "dificultad"). */
    @GetMapping("/{id}/predictions")
    public List<EnrollmentPrediction> predictions(@PathVariable Long id,
                                                  @RequestParam(required = false) String strategy) {
        return predictionService.predictEnrollments(id, strategy);
    }
}
