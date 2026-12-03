package es.uvigo.markpredictor.external;

/**
 * Estimador de notas de otra empresa. NO SE PUEDE MODIFICAR.
 * Trabaja con notas de 0 a 10, MINUTOS de estudio a la semana y tasa de AUSENCIAS de 0 a 1.
 */
public final class GradeEstimator {

    /** Estimación sobre 10: peor caso, nota esperada y mejor caso. */
    public record Estimate(double lower, double expected, double upper) {
    }

    /**
     * @param pastGrades    notas anteriores (0-10); tiene que haber al menos una
     * @param weeklyMinutes minutos de estudio a la semana
     * @param absenceRate   0 = no falta nunca, 1 = falta siempre
     * @throws IllegalArgumentException si no hay notas o la tasa no está entre 0 y 1
     */
    public Estimate estimate(double[] pastGrades, int weeklyMinutes, double absenceRate) {
        if (pastGrades == null || pastGrades.length == 0) {
            throw new IllegalArgumentException("pastGrades is empty");
        }
        if (absenceRate < 0 || absenceRate > 1) {
            throw new IllegalArgumentException("absenceRate must be between 0 and 1");
        }
        double sum = 0;
        for (double grade : pastGrades) {
            sum += grade;
        }
        double mean = sum / pastGrades.length;
        double effort = Math.min(weeklyMinutes, 600) / 600.0;
        double expected = mean * 0.7 + effort * 3 - absenceRate * 2;
        double margin = pastGrades.length >= 3 ? 0.5 : 1;
        return new Estimate(clamp(expected - margin), clamp(expected), clamp(expected + margin));
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(10, value));
    }
}
