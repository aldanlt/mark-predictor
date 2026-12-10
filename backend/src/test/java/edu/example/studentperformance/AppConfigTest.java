package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/** HT-04 · Singleton. */
class AppConfigTest {

    @Test
    void appConfigInstanceIsNotNull() {
        assertNotNull(AppConfig.getInstance());
    }

    @Test
    void appConfigReturnsSameInstance() {
        // Act
        AppConfig first = AppConfig.getInstance();
        AppConfig second = AppConfig.getInstance();
        // Assert
        assertSame(first, second);
    }
}
