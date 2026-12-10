package edu.example.studentperformance;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * PATRÓN FACADE (P7 · HU-06).
 *
 * Generar un informe requiere varios pasos y varios componentes. La fachada los esconde
 * detrás de un único método. En la P8 además aplica los decoradores elegidos por el usuario.
 */
@Service
public class AcademicReportFacade {

    private final StudentService studentService;
    private final EnrollmentService enrollmentService;
    private final PredictionService predictionService;
    private final ReportFactory reportFactory;
    private final ReportGenerator reportGenerator;

    public AcademicReportFacade(StudentService studentService, EnrollmentService enrollmentService,
                                PredictionService predictionService, ReportFactory reportFactory,
                                ReportGenerator reportGenerator) {
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
        this.predictionService = predictionService;
        this.reportFactory = reportFactory;
        this.reportGenerator = reportGenerator;
    }

    /**
     * @param format "csv" o "json"
     * @param extras información adicional: "statistics", "predictions", "summary" (o vacía)
     */
    public GeneratedReport generateReport(int studentId, String format, List<String> extras) {
        // 1. Estudiante (404 si no existe) y sus matrículas
        Student student = studentService.getExistingStudent(studentId);
        List<EnrollmentRecord> records = new ArrayList<>();
        for (Enrollment e : enrollmentService.history(studentId)) {
            records.add(new EnrollmentRecord(e.getSubject().getName(), e.getCourse().getName(),
                    e.getStudyHours(), e.getGrade()));
        }

        // 2. La factoría crea el informe del formato pedido
        AcademicReport report = reportFactory.createReport(format, studentId, student.getName(), records);

        // 3. Cada extra envuelve el informe con su decorador (se pueden combinar)
        for (String extra : extras) {
            report = decorate(report, extra);
        }

        // 4. El adaptador pide el contenido al microservicio Python
        String content = reportGenerator.generate(report);
        return new GeneratedReport(report.getFileName(), report.getContentType(), content);
    }

    /** Para añadir un decorador nuevo: su clase y un case aquí. */
    private AcademicReport decorate(AcademicReport report, String extra) {
        return switch (extra) {
            case "statistics" -> new StatisticsDecorator(report);
            case "predictions" -> new PredictionsDecorator(report, predictionService);
            case "summary" -> new SummaryDecorator(report);
            default -> throw new BadRequestException("Información adicional '" + extra
                    + "' no admitida. Usa statistics, predictions o summary");
        };
    }
}
