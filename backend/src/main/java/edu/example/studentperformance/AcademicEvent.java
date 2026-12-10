package edu.example.studentperformance;

import java.time.LocalDateTime;

/**
 * Lo que ha pasado: tipo, estudiante, descripción, fecha y, si corresponde,
 * asignatura, curso y nota.
 */
public record AcademicEvent(EventType type, int studentId, String studentName, String description,
                            String subject, String course, Double grade, LocalDateTime date) {
}
