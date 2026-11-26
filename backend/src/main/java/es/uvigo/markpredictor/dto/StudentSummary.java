package es.uvigo.markpredictor.dto;

/** Lo que devuelve la fachada: todo lo importante de un estudiante en un solo objeto. */
public record StudentSummary(String name, int enrollments, Double averageGrade,
                             String strategy, double predictedScore) {
}
