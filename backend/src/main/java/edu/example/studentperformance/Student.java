package edu.example.studentperformance;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

/** Estudiante: nombre, horas de estudio y sus matrículas. */
@Entity
public class Student extends BaseEntity {

    private String name;
    private double studyHours;   // horas de estudio generales; cada matrícula tiene además las suyas

    /** Matrículas del estudiante (su historial académico). */
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Enrollment> enrollments = new ArrayList<>();

    public Student() {   // lo necesita JPA
    }

    /** Crea un estudiante comprobando sus datos (P9): nombre obligatorio y horas no negativas. */
    public Student(String name, double studyHours) {
        setName(name);
        if (studyHours < 0) {
            throw new IllegalArgumentException("Las horas de estudio no pueden ser negativas");
        }
        this.studyHours = studyHours;
    }

    /** Constructor del profesor: no valida, de eso se encarga StudentService. */
    public Student(int id, String name, double studyHours) {
        setId(id);
        this.name = name;
        this.studyHours = studyHours;
    }

    public String getName() { return name; }
    /** El nombre no puede ser null, vacío ni solo espacios. */
    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del estudiante es obligatorio");
        }
        this.name = name;
    }
    public double getStudyHours() { return studyHours; }
    public void setStudyHours(double studyHours) { this.studyHours = studyHours; }
    public List<Enrollment> getEnrollments() { return enrollments; }
}
