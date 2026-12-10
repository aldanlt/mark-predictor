package edu.example.studentperformance;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Decorador 3: resumen de rendimiento (mejor y peor asignatura, número de cursos). */
public class SummaryDecorator extends ReportDecorator {

    private static final String NO_DATA = "Sin calificaciones";

    public SummaryDecorator(AcademicReport report) {
        super(report);
    }

    @Override
    protected String getSectionName() {
        return "summary";
    }

    @Override
    protected Object buildSection() {
        EnrollmentRecord best = null;
        EnrollmentRecord worst = null;
        Set<String> courses = new HashSet<>();

        for (EnrollmentRecord e : getEnrollments()) {
            courses.add(e.course());
            if (e.grade() == null) {
                continue;
            }
            if (best == null || e.grade() > best.grade()) {
                best = e;
            }
            if (worst == null || e.grade() < worst.grade()) {
                worst = e;
            }
        }

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("best_subject", best == null ? NO_DATA : best.subject() + " (" + best.course() + "): " + best.grade());
        summary.put("worst_subject", worst == null ? NO_DATA : worst.subject() + " (" + worst.course() + "): " + worst.grade());
        summary.put("academic_years", courses.size());
        return summary;
    }
}
