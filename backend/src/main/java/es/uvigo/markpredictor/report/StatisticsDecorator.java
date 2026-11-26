package es.uvigo.markpredictor.report;

import es.uvigo.markpredictor.config.ReglasAcademicas;

import java.util.LinkedHashMap;
import java.util.Map;

/** Decorador 1: estadísticas académicas (matrículas, aprobadas, suspensas y nota media). */
public class StatisticsDecorator extends ReportDecorator {

    public StatisticsDecorator(AcademicReport report) {
        super(report);
    }

    @Override
    protected String getSectionName() {
        return "statistics";
    }

    @Override
    protected Object buildSection() {
        int passed = 0;
        int failed = 0;
        double sum = 0;
        for (EnrollmentRecord e : getEnrollments()) {
            if (e.grade() == null) {
                continue;   // solo cuentan las matrículas con nota
            }
            if (e.grade() >= ReglasAcademicas.getInstance().getNotaAprobado()) {
                passed++;
            } else {
                failed++;
            }
            sum += e.grade();
        }
        int graded = passed + failed;

        Map<String, Object> statistics = new LinkedHashMap<>();
        statistics.put("total_enrollments", getEnrollments().size());
        statistics.put("passed", passed);
        statistics.put("failed", failed);
        statistics.put("average_grade", graded == 0 ? "Sin calificaciones" : round(sum / graded));
        return statistics;
    }

    private static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
