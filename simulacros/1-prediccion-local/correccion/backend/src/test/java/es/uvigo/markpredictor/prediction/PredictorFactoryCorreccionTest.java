package es.uvigo.markpredictor.prediction;

import es.uvigo.markpredictor.client.PredictionClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PredictorFactoryCorreccionTest {

    private final PredictionClient python = new PredictionClient();
    private final LocalPredictionAdapter local = new LocalPredictionAdapter();
    private final PredictorFactory factory = new PredictorFactory(python, local);

    @ParameterizedTest
    @ValueSource(strings = {"local", "LOCAL", "Local"})
    void laEstrategiaLocalSeCalculaEnJava(String strategy) {
        assertSame(local, factory.getPredictor(strategy));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"basica", "dificultad", "historial", "inventada"})
    void todasLasDemasSiguenYendoAPython(String strategy) {
        assertSame(python, factory.getPredictor(strategy));
    }

    @Test
    void springPuedeCrearLosObjetos() {
        try (var context = new AnnotationConfigApplicationContext(
                PredictionClient.class, LocalPredictionAdapter.class, PredictorFactory.class)) {
            assertNotNull(context.getBean(PredictorFactory.class));
        }
    }
}
