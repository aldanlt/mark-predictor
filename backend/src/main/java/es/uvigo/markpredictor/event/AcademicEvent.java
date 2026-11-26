package es.uvigo.markpredictor.event;

import es.uvigo.markpredictor.model.EventType;

import java.time.LocalDateTime;

/**
 * Lo que ha pasado: tipo, estudiante, descripción, fecha y, si corresponde,
 * asignatura, curso y nota.
 */
public record AcademicEvent(EventType type, Long studentId, String studentName, String description,
                            String subject, String course, Double grade, LocalDateTime date) {
}
