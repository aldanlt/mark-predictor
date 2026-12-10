package edu.example.studentperformance;

import jakarta.persistence.Entity;

import java.time.LocalDateTime;

/** Una línea del historial de actividad: qué operación se hizo y cuándo (P8 · HU-03). */
@Entity
public class ActivityLog extends BaseEntity {

    private String operation;   // p. ej. "CALIFICACION_MODIFICADA"
    private int studentId;
    private String message;     // p. ej. "Ana: nota de Algoritmos (2025/2026) 5.0 -> 6.2"
    private LocalDateTime createdAt;

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
