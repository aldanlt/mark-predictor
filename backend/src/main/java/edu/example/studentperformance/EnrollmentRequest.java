package edu.example.studentperformance;

/** Datos para crear una matrícula o modificar sus horas y su nota (grade puede ser null). */
public record EnrollmentRequest(int studentId, int subjectId, int courseId, double studyHours, Double grade) {
}
