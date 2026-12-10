package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** HT-01 · Course: nombre, fechas y fin posterior al inicio. */
class CourseTest {

    private static final LocalDate START = LocalDate.of(2025, 9, 1);
    private static final LocalDate END = LocalDate.of(2026, 7, 31);

    @Test
    void courseCanBeCreatedWithValidData() {
        Course course = new Course("2025/2026", START, END);
        assertEquals("2025/2026", course.getName());
        assertEquals(START, course.getStartDate());
        assertEquals(END, course.getEndDate());
    }

    @Test
    void courseCannotBeCreatedWithNullName() {
        assertThrows(IllegalArgumentException.class, () -> new Course(null, START, END));
    }

    @Test
    void courseCannotBeCreatedWithEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Course("", START, END));
    }

    @Test
    void courseCannotBeCreatedWithNullStartDate() {
        assertThrows(IllegalArgumentException.class, () -> new Course("2025/2026", null, END));
    }

    @Test
    void courseCannotBeCreatedWithNullEndDate() {
        assertThrows(IllegalArgumentException.class, () -> new Course("2025/2026", START, null));
    }

    @Test
    void courseEndDateCannotBeBeforeStartDate() {
        assertThrows(IllegalArgumentException.class, () -> new Course("2025/2026", END, START));
    }

    @Test
    void courseEndDateCannotEqualStartDate() {
        assertThrows(IllegalArgumentException.class, () -> new Course("2025/2026", START, START));
    }
}
