package edu.example.studentperformance;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Matrícula: un estudiante cursa una asignatura en un curso académico.
 * - P6 · HU-04: horas de estudio de esa asignatura.
 * - P7 · HU-02: curso académico y calificación (puede estar vacía).
 *
 * La restricción única impide matricular dos veces al mismo estudiante en la misma
 * asignatura y curso, pero sí permite repetir la asignatura en otro curso.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "subject_id", "course_id"}))
public class Enrollment extends BaseEntity {

    @ManyToOne(optional = false)
    @JsonIgnore // evita un bucle infinito al convertir a JSON (estudiante -> matrícula -> estudiante...)
    private Student student;

    @ManyToOne(optional = false)
    private Subject subject;

    @ManyToOne(optional = false)
    @JsonIgnoreProperties("subjects") // en el JSON de la matrícula basta con el nombre del curso
    private Course course;

    private double studyHours;

    private Double grade; // null = todavía sin calificación

    public Enrollment() {   // lo necesita JPA
    }

    /** Crea una matrícula comprobando las horas y la nota (null = sin nota). */
    public Enrollment(Student student, Subject subject, Course course, double studyHours, Double grade) {
        checkHoursAndGrade(studyHours, grade);
        this.student = student;
        this.subject = subject;
        this.course = course;
        this.studyHours = studyHours;
        this.grade = grade;
    }

    /** Reglas de una matrícula: horas no negativas y nota entre 0 y 10 (o sin nota). */
    public static void checkHoursAndGrade(double studyHours, Double grade) {
        if (studyHours < 0) {
            throw new IllegalArgumentException("Las horas de estudio no pueden ser negativas");
        }
        if (grade != null && (grade < 0 || grade > 10)) {
            throw new IllegalArgumentException("La calificación debe estar entre 0 y 10");
        }
    }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public double getStudyHours() { return studyHours; }
    public void setStudyHours(double studyHours) {
        checkHoursAndGrade(studyHours, grade);
        this.studyHours = studyHours;
    }
    public Double getGrade() { return grade; }
    public void setGrade(Double grade) {
        checkHoursAndGrade(studyHours, grade);
        this.grade = grade;
    }
}
