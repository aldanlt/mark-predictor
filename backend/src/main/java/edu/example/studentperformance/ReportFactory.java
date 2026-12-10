package edu.example.studentperformance;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * PATRÓN FACTORY (P7 · HU-04).
 *
 * Recibe el formato como texto ("csv" o "json") y devuelve el objeto adecuado.
 * Así, quien pide un informe no necesita saber que existen CsvReport o JsonReport.
 */
@Component
public class ReportFactory {

    public AcademicReport createReport(String format, int studentId, String studentName,
                                       List<EnrollmentRecord> enrollments) {
        if (format == null) {
            throw new BadRequestException("Hay que indicar el formato del informe (csv o json)");
        }
        return switch (format.toLowerCase()) {
            case "csv" -> new CsvReport(studentId, studentName, enrollments);
            case "json" -> new JsonReport(studentId, studentName, enrollments);
            default -> throw new BadRequestException("Formato '" + format + "' no admitido. Usa csv o json");
        };
    }
}
