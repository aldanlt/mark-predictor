package edu.example.studentperformance;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Datos de prueba controlados, con id puesto a mano (sin base de datos). */
final class TestData {

    private TestData() {
    }

    static Student student(int id, String name) {
        return new Student(id, name, 5.0);
    }

    static Subject subject(int id, String name, Difficulty difficulty) {
        Subject subject = new Subject(name, difficulty);
        subject.setId(id);
        return subject;
    }

    /** Curso que empieza el 1 de septiembre de startYear y en el que se imparten las asignaturas dadas. */
    static Course course(int id, int startYear, Subject... subjects) {
        Course course = new Course(startYear + "/" + (startYear + 1),
                LocalDate.of(startYear, 9, 1), LocalDate.of(startYear + 1, 7, 31));
        course.setId(id);
        course.setSubjects(new ArrayList<>(List.of(subjects)));
        return course;
    }

    static Enrollment enrollment(int id, Student student, Subject subject, Course course,
                                 double studyHours, Double grade) {
        Enrollment enrollment = new Enrollment(student, subject, course, studyHours, grade);
        enrollment.setId(id);
        return enrollment;
    }
}
