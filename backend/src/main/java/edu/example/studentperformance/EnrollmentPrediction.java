package edu.example.studentperformance;

/** Predicción de una matrícula, tal y como se envía a la web. */
public record EnrollmentPrediction(int enrollmentId, String subject, String difficulty, String course,
                                   double studyHours, Double grade, String strategy,
                                   double base, double coefficient, double predictedGrade) {
}
