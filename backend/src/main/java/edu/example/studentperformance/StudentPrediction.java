package edu.example.studentperformance;

/** Predicción general de un estudiante, tal y como se envía a la web. */
public record StudentPrediction(int id, String name, double studyHours, double predictedGrade) {
}
