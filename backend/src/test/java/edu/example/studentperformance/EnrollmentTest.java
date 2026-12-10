package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** HT-01 · Enrollment: horas no negativas y nota entre 0 y 10 (o sin nota). */
class EnrollmentTest {

    private final Student ana = TestData.student(1, "Ana");
    private final Subject algoritmos = TestData.subject(10, "Algoritmos", Difficulty.DIFICIL);
    private final Course course = TestData.course(100, 2025, algoritmos);

    private Enrollment enrollment(double studyHours, Double grade) {
        return new Enrollment(ana, algoritmos, course, studyHours, grade);
    }

    @Test
    void enrollmentCanBeCreatedWithValidData() {
        Enrollment enrollment = enrollment(4.0, 7.5);
        assertSame(ana, enrollment.getStudent());
        assertSame(algoritmos, enrollment.getSubject());
        assertSame(course, enrollment.getCourse());
        assertEquals(4.0, enrollment.getStudyHours());
        assertEquals(7.5, enrollment.getGrade());
    }

    @Test
    void enrollmentAcceptsZeroStudyHours() {
        assertEquals(0.0, enrollment(0.0, null).getStudyHours());
    }

    @Test
    void enrollmentRejectsNegativeStudyHours() {
        assertThrows(IllegalArgumentException.class, () -> enrollment(-1.0, null));
    }

    @Test
    void enrollmentCanBeCreatedWithoutGrade() {
        assertNull(enrollment(4.0, null).getGrade());
    }

    @Test
    void enrollmentAcceptsZeroGrade() {
        assertEquals(0.0, enrollment(4.0, 0.0).getGrade());
    }

    @Test
    void enrollmentAcceptsMaximumGrade() {
        assertEquals(10.0, enrollment(4.0, 10.0).getGrade());
    }

    @Test
    void enrollmentRejectsNegativeGrade() {
        assertThrows(IllegalArgumentException.class, () -> enrollment(4.0, -0.5));
    }

    @Test
    void enrollmentRejectsGradeAboveTen() {
        assertThrows(IllegalArgumentException.class, () -> enrollment(4.0, 10.5));
    }
}
