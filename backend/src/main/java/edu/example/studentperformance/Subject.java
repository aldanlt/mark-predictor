package edu.example.studentperformance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/** Asignatura: nombre + dificultad (P6 · HU-01). */
@Entity
public class Subject extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficulty difficulty;

    public Subject() {   // lo necesitan JPA y Spring para leer el JSON
    }

    /** Crea una asignatura comprobando sus datos: nombre y dificultad obligatorios. */
    public Subject(String name, Difficulty difficulty) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre de la asignatura es obligatorio");
        }
        if (difficulty == null) {
            throw new IllegalArgumentException("La dificultad es obligatoria: FACIL, MEDIA o DIFICIL");
        }
        this.name = name.trim();
        this.difficulty = difficulty;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }
}
