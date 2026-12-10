package edu.example.studentperformance;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StudentPredictionTest {
    private StudentRepository repository;
    private PredictionClient predictionClient;
    private StudentService service;

    @BeforeEach
    void setUp() {
        repository = new StudentRepository();
        predictionClient = mock(PredictionClient.class);
        service = new StudentService(repository, predictionClient);
    }

    @Test
    void existingStudentReceivesMockedPrediction() throws Exception {
        // Preparación (Arrange)
        Student student = repository.create(new Student(0, "Ana", 5.0));
        // El resultado está predefinido: no se ejecuta Python ni una petición HTTP.
        when(predictionClient.requestPrediction(5.0)).thenReturn(7.5);

        // Ejecución (Act)
        double predictedGrade = service.predictGrade(student.getId());

        // Verificación (Assert)
        assertEquals(7.5, predictedGrade);
    }

    @Test
    void predictionClientReceivesStudentStudyHours() throws Exception {
        // Preparación (Arrange)
        Student student = repository.create(new Student(0, "Ana", 6.5));
        when(predictionClient.requestPrediction(6.5)).thenReturn(9.75);

        // Ejecución (Act)
        service.predictGrade(student.getId());

        // Verificación (Assert)
        verify(predictionClient).requestPrediction(6.5);
    }

    @Test
    void nonexistentStudentReturnsMinusOne() throws Exception {
        // Preparación (Arrange): el repositorio está vacío.

        // Ejecución (Act)
        double predictedGrade = service.predictGrade(99);

        // Verificación (Assert)
        assertEquals(-1.0, predictedGrade);
    }

}
