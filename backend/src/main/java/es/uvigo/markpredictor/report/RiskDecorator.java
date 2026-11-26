package es.uvigo.markpredictor.report;

import es.uvigo.markpredictor.external.CalculadoraRiesgo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Decorador 4: riesgo de abandono, calculado con la clase CalculadoraRiesgo que nos dan. */
public class RiskDecorator extends ReportDecorator {

    private final CalculadoraRiesgo calculadora = new CalculadoraRiesgo();

    public RiskDecorator(AcademicReport report) {
        super(report);
    }

    @Override
    protected String getSectionName() {
        return "risk";
    }

    @Override
    protected Object buildSection() {
        // 1. Preparar los datos como los pide la clase dada
        List<Double> notas = new ArrayList<>();
        double horas = 0;
        for (EnrollmentRecord e : getEnrollments()) {
            horas += e.studyHours();
            if (e.grade() != null) {
                notas.add(e.grade());
            }
        }
        double horasMedias = getEnrollments().isEmpty() ? 0 : horas / getEnrollments().size();

        // 2. Llamar a la clase dada y 3. devolver la sección
        Map<String, Object> riesgo = new LinkedHashMap<>();
        riesgo.put("risk_level", calculadora.calcular(notas, horasMedias));
        riesgo.put("graded_enrollments", notas.size());
        riesgo.put("average_study_hours", Math.round(horasMedias * 100) / 100.0);
        return riesgo;
    }
}
