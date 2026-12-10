package edu.example.studentperformance;

import java.util.Map;

/**
 * PATRÓN DECORATOR (P8 · HU-04).
 *
 * Un decorador ES un AcademicReport (mismo contrato) y ADEMÁS envuelve a otro AcademicReport.
 * - Lo que no cambia (formato, estudiante, matrículas) se lo pide al informe envuelto.
 * - getExtraSections() devuelve las secciones del informe envuelto MÁS la suya.
 *
 * Como cada decorador envuelve a "un informe", se pueden encadenar:
 *   new SummaryDecorator(new StatisticsDecorator(informeCsv))
 */
public abstract class ReportDecorator extends AcademicReport {

    protected final AcademicReport report;   // el informe decorado

    protected ReportDecorator(AcademicReport report) {
        super(report.getStudentId(), report.getStudentName(), report.getEnrollments());
        this.report = report;
    }

    @Override
    public String getFormat() {
        return report.getFormat();
    }

    @Override
    public String getContentType() {
        return report.getContentType();
    }

    @Override
    public Map<String, Object> getExtraSections() {
        Map<String, Object> sections = report.getExtraSections();   // 1. lo que ya tenía el informe
        sections.put(getSectionName(), buildSection());              // 2. + la sección de este decorador
        return sections;
    }

    /** Nombre de la sección que añade el decorador. */
    protected abstract String getSectionName();

    /** Contenido de la sección. */
    protected abstract Object buildSection();
}
