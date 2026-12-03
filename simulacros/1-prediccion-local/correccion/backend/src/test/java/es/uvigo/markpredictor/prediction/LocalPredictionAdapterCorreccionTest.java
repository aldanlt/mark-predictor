package es.uvigo.markpredictor.prediction;

import es.uvigo.markpredictor.client.PredictionResult;
import es.uvigo.markpredictor.model.Difficulty;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class LocalPredictionAdapterCorreccionTest {

    private final LocalPredictionAdapter adapter = new LocalPredictionAdapter();

    private PredictionResult predict(double hours, double attendance, double previousGrade, List<Double> grades) {
        return adapter.predict(hours, attendance, previousGrade, null, "local", grades);
    }

    @Test
    void esUnPredictor() {
        assertInstanceOf(Predictor.class, adapter);
    }

    @Test
    void traduceLosDatosYDevuelveLaNotaSobre100() {
        // media 5 -> 3.5 | 300 de 600 minutos -> 1.5 | 20 % de ausencias -> -0.4 | total 4.6 sobre 10
        PredictionResult result = predict(5, 80, 9, List.of(4.0, 6.0));
        assertEquals(46.0, result.score());
        assertEquals(46.0, result.base());
    }

    @Test
    void indicaLaEstrategiaYNoAplicaCoeficiente() {
        PredictionResult result = adapter.predict(5, 80, 9, Difficulty.DIFICIL, "local", List.of(4.0, 6.0));
        assertEquals("local", result.strategy());
        assertEquals(1.0, result.coefficient());
        assertEquals(46.0, result.score());
    }

    @Test
    void admiteHorasConDecimales() {
        assertEquals(42.5, predict(2.5, 100, 0, List.of(5.0)).score());   // 2.5 h = 150 minutos
    }

    @Test
    void sinNotasAnterioresUsaLaNotaPrevia() {
        assertEquals(72.0, predict(10, 100, 6, List.of()).score());
    }

    @Test
    void siLaListaDeNotasEsNullTambienUsaLaNotaPrevia() {
        assertEquals(72.0, predict(10, 100, 6, null).score());
    }

    @Test
    void siHayNotasNoUsaLaNotaPrevia() {
        assertEquals(predict(5, 80, 0, List.of(7.0)), predict(5, 80, 10, List.of(7.0)));
    }

    @Test
    void elResultadoEstaEntre0Y100() {
        assertEquals(100.0, predict(40, 100, 0, List.of(10.0, 10.0)).score());
        assertEquals(0.0, predict(0, 0, 0, List.of(0.0)).score());
    }

    @Test
    void redondeaADosDecimales() {
        // media 6.3333 -> 4.43333 | 180 minutos -> 0.9 | 10 % de ausencias -> -0.2 | total 5.13333
        assertEquals(51.33, predict(3, 90, 0, List.of(5.0, 6.0, 8.0)).score());
    }
}
