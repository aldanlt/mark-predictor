package edu.example.studentperformance;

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

    public StudentController(StudentService studentService, EnrollmentService enrollmentService,
                             PredictionService predictionService) {
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
        this.predictionService = predictionService;
    }

    @GetMapping
    public List<Student> findAll() {
        return studentService.getAllStudents();
    }

    @GetMapping("/{id}")
    public Student findById(@PathVariable int id) {
        return studentService.getExistingStudent(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@RequestBody StudentRequest request) {
        return enrollmentService.registerStudent(request);
    }

    /** Modifica el nombre y las horas (las matrículas se gestionan en su propia pantalla). */
    @PutMapping("/{id}")
    public Student update(@PathVariable int id, @RequestBody StudentRequest request) {
        studentService.getExistingStudent(id);   // 404 si no existe
        Student updated = studentService.updateStudent(id, new Student(id, request.name(), request.studyHours()));
        if (updated == null) {
            throw new BadRequestException(StudentService.INVALID_STUDENT);
        }
        return updated;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        if (!studentService.deleteStudent(id)) {
            throw new NotFoundException("No existe el estudiante " + id);
        }
    }

    /** Historial académico completo. */
    @GetMapping("/{id}/enrollments")
    public List<Enrollment> history(@PathVariable int id) {
        return enrollmentService.history(id);
    }

    /** Predicción general: solo con las horas de estudio del estudiante. */
    @GetMapping("/{id}/prediction")
    public StudentPrediction prediction(@PathVariable int id) {
        Student student = studentService.getExistingStudent(id);
        return new StudentPrediction(id, student.getName(), student.getStudyHours(),
                studentService.predictGrade(id));
    }

    /** Predicción de cada matrícula. Ejemplo: /api/students/1/predictions?strategy=historial */
    @GetMapping("/{id}/predictions")
    public List<EnrollmentPrediction> predictions(@PathVariable int id,
                                                  @RequestParam(required = false) String strategy) {
        return predictionService.predictEnrollments(id, strategy);
    }
}
