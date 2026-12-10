package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class LocalPredictionAdapterCorreccionTest {

    private final LocalPredictionAdapter adapter = new LocalPredictionAdapter();

    private PredictionResult predict(double hours, List<Double> grades) {
        return adapter.predict(hours, null, "local", grades);
    }

    @Test
    void esUnPredictor() {
        assertInstanceOf(Predictor.class, adapter);
    }

    @Test
    void traduceLosDatosYDevuelveLaNotaSobre10() {
        // media 50 -> 35 | 300 de 600 minutos -> 15 | total 50 sobre 100
        PredictionResult result = predict(5, List.of(4.0, 6.0));
        assertEquals(5.0, result.predictedGrade());
        assertEquals(5.0, result.base());
    }

    @Test
    void indicaLaEstrategiaYNoAplicaCoeficiente() {
        PredictionResult result = adapter.predict(5, Difficulty.DIFICIL, "local", List.of(4.0, 6.0));
        assertEquals("local", result.strategy());
        assertEquals(1.0, result.coefficient());
        assertEquals(5.0, result.predictedGrade());
    }

    @Test
    void admiteHorasConDecimales() {
        assertEquals(4.25, predict(2.5, List.of(5.0)).predictedGrade());   // 2.5 h = 150 minutos
    }

    @Test
    void sinNotasAnterioresUsaUnCinco() {
        assertEquals(6.5, predict(10, List.of()).predictedGrade());
    }

    @Test
    void siLaListaDeNotasEsNullTambienUsaUnCinco() {
        assertEquals(6.5, predict(10, null).predictedGrade());
    }

    @Test
    void elResultadoEstaEntre0Y10() {
        assertEquals(10.0, predict(40, List.of(10.0, 10.0)).predictedGrade());
        assertEquals(0.0, predict(0, List.of(0.0)).predictedGrade());
    }

    @Test
    void redondeaADosDecimales() {
        // media 63.333 -> 44.333 | 180 minutos -> 9 | total 53.333 sobre 100
        assertEquals(5.33, predict(3, List.of(5.0, 6.0, 8.0)).predictedGrade());
    }
}
