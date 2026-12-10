package edu.example.studentperformance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Curso académico, p. ej. "2025/2026" (P7 · HU-01).
 * Un curso tiene varias asignaturas y una asignatura puede estar en varios cursos (@ManyToMany).
 */
@Entity
public class Course extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @ManyToMany
    private List<Subject> subjects = new ArrayList<>();

    public Course() {   // lo necesita JPA
    }

    /** Crea un curso comprobando sus datos. */
    public Course(String name, LocalDate startDate, LocalDate endDate) {
        checkData(name, startDate, endDate);
        this.name = name.trim();
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /** Reglas de un curso: nombre obligatorio, las dos fechas y la de fin posterior a la de inicio. */
    public static void checkData(String name, LocalDate startDate, LocalDate endDate) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del curso es obligatorio (p. ej. 2025/2026)");
        }
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Las fechas de inicio y finalización son obligatorias");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("La fecha de finalización debe ser posterior a la de inicio");
        }
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public List<Subject> getSubjects() { return subjects; }
    public void setSubjects(List<Subject> subjects) { this.subjects = subjects; }
}
