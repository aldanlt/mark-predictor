package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** HT-01 · Student valida su nombre al crearse y al cambiarlo. */
class StudentTest {

    @Test
    void studentCanBeCreatedWithValidData() {
        // Arrange + Act
        Student student = new Student("Ana", 5.0);
        // Assert
        assertEquals("Ana", student.getName());
        assertEquals(5.0, student.getStudyHours());
    }

    @Test
    void studentCannotBeCreatedWithNullName() {
        assertThrows(IllegalArgumentException.class, () -> new Student(null, 5.0));
    }

    @Test
    void studentCannotBeCreatedWithEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Student("", 5.0));
    }

    @Test
    void studentCannotBeCreatedWithBlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Student("   ", 5.0));
    }

    @Test
    void studentNameCanBeUpdated() {
        // Arrange
        Student student = new Student("Ana", 5.0);
        // Act
        student.setName("Ana María");
        // Assert
        assertEquals("Ana María", student.getName());
    }

    @Test
    void studentNameCannotBeUpdatedToNull() {
        Student student = new Student("Ana", 5.0);
        assertThrows(IllegalArgumentException.class, () -> student.setName(null));
        assertEquals("Ana", student.getName());   // el nombre anterior se conserva
    }

    @Test
    void studentNameCannotBeUpdatedToEmpty() {
        Student student = new Student("Ana", 5.0);
        assertThrows(IllegalArgumentException.class, () -> student.setName(""));
        assertEquals("Ana", student.getName());
    }
}
