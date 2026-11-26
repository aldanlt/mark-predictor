package es.uvigo.markpredictor.report;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * PATRÓN PROXY: implementa la MISMA interfaz que el objeto real (ReportGenerator),
 * hace algo antes/después (aquí, medir el tiempo) y le pasa la llamada al real.
 *
 * @Primary: ahora hay dos ReportGenerator (este y ReportServiceAdapter);
 * así Spring sabe que en la fachada tiene que inyectar este.
 */
@Primary
@Component
public class LoggingReportGenerator implements ReportGenerator {

    private static final Logger log = LoggerFactory.getLogger(LoggingReportGenerator.class);

    private final ReportGenerator real;

    /** Se pide la clase concreta para que Spring no se inyecte el proxy a sí mismo. */
    public LoggingReportGenerator(ReportServiceAdapter real) {
        this.real = real;
    }

    @Override
    public String generate(AcademicReport report) {
        long inicio = System.currentTimeMillis();
        String contenido = real.generate(report);
        log.info("[PROXY] Informe {} de {} generado en {} ms", report.getFormat(), report.getStudentName(),
                System.currentTimeMillis() - inicio);
        return contenido;
    }
}
