package es.uvigo.markpredictor.config;

/**
 * PATRÓN SINGLETON: las reglas académicas son únicas para toda la aplicación.
 * - Atributo static con la única instancia.
 * - Constructor PRIVADO: nadie puede hacer "new ReglasAcademicas()".
 * - getInstance(): la crea la primera vez y después devuelve siempre la misma.
 */
public class ReglasAcademicas {

    private static ReglasAcademicas instance;

    private final double notaAprobado = 5.0;
    private final int maxAsignaturasPorCurso = 6;

    private ReglasAcademicas() {
    }

    public static synchronized ReglasAcademicas getInstance() {
        if (instance == null) {
            instance = new ReglasAcademicas();
        }
        return instance;
    }

    public double getNotaAprobado() {
        return notaAprobado;
    }

    public int getMaxAsignaturasPorCurso() {
        return maxAsignaturasPorCurso;
    }
}
