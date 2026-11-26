package es.uvigo.markpredictor.external;

import java.util.List;

/** Clase que nos dan hecha: calcula el riesgo de abandono de un estudiante. */
public class CalculadoraRiesgo {

    /**
     * @param notas       calificaciones (0-10) del estudiante
     * @param horasMedias horas de estudio medias por asignatura
     * @return "ALTO", "MEDIO", "BAJO" o "SIN DATOS"
     */
    public String calcular(List<Double> notas, double horasMedias) {
        if (notas.isEmpty()) {
            return "SIN DATOS";
        }
        double suma = 0;
        int suspensos = 0;
        for (double nota : notas) {
            suma += nota;
            if (nota < 5) {
                suspensos++;
            }
        }
        double media = suma / notas.size();
        if (media < 5 || suspensos >= 2) {
            return "ALTO";
        }
        if (media < 6.5 || horasMedias < 4) {
            return "MEDIO";
        }
        return "BAJO";
    }
}
