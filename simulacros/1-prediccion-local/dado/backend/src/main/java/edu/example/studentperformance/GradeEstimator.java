package edu.example.studentperformance;

/**
 * Estimador de notas de otra empresa. NO SE PUEDE MODIFICAR.
 * Trabaja con notas de 0 a 100 y MINUTOS de estudio a la semana.
 */
public final class GradeEstimator {

    /** Estimación de 0 a 100: peor caso, nota esperada y mejor caso. */
    public record Estimate(double lower, double expected, double upper) {
    }

    /**
     * @param pastMarks     notas anteriores (0-100); tiene que haber al menos una
     * @param weeklyMinutes minutos de estudio a la semana
     * @throws IllegalArgumentException si no hay notas
     */
    public Estimate estimate(double[] pastMarks, int weeklyMinutes) {
        if (pastMarks == null || pastMarks.length == 0) {
            throw new IllegalArgumentException("pastMarks is empty");
        }
        double sum = 0;
        for (double mark : pastMarks) {
            sum += mark;
        }
        double mean = sum / pastMarks.length;
        double effort = Math.min(weeklyMinutes, 600) / 600.0;
        double expected = mean * 0.7 + effort * 30;
        double margin = pastMarks.length >= 3 ? 5 : 10;
        return new Estimate(clamp(expected - margin), clamp(expected), clamp(expected + margin));
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(100, value));
    }
}
