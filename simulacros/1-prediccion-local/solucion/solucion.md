# Solución · Predicción local

Código completo en [solucion.patch](solucion.patch). Pasan los 12 tests del proyecto y los 22 de corrección.

## Patrones

- **Adapter** (`LocalPredictionAdapter`): la aplicación necesita un `Predictor` y lo que hay es un `GradeEstimator`
  con otro método, otros tipos y otras unidades.
- **Factory** (`PredictorFactory`): recibe un nombre y devuelve el objeto que hace el trabajo.
- **Strategy**: `PredictionService` solo conoce la interfaz `Predictor`, así que le da igual quién calcule.

## Orden para hacerlo

1. Apunta del enunciado los nombres de clases, constructores y métodos. Es el contrato que usarán los tests.
2. Crea `Predictor` copiando la firma de `PredictionClient.predict` y añade `implements Predictor` a ese cliente.
3. Escribe el adaptador en tres pasos: traducir la entrada, llamar y traducir la salida.
4. Escribe la factoría.
5. En `PredictionService`, cambia `predictionClient.predict(...)` por
   `predictorFactory.getPredictor(strategy).predict(...)` en **los dos** métodos.

## Lo que traduce el adaptador

| Nuestro proyecto | `GradeEstimator` | Conversión |
|---|---|---|
| `studyHours` (horas) | `weeklyMinutes` (`int`) | `(int) Math.round(studyHours * 60)` |
| `attendance` (0-100, asistencia) | `absenceRate` (0-1, **ausencias**) | `(100 - attendance) / 100` |
| `List<Double>` | `double[]` | Un bucle |
| `score` (0-100) | `expected` (0-10) | `Math.round(expected * 10 * 100) / 100.0` |

## Trampas

- **La asistencia está al revés**: 80 % de asistencia es un 0,2 de ausencias.
- **Minutos, no horas**: `(int) studyHours * 60` es un error, porque convierte 2,5 en 2 antes de multiplicar.
- **Sin notas**, `GradeEstimator` lanza una excepción. Hay que pasarle la nota previa.
- **`strategy` puede ser `null`**: `strategy.equalsIgnoreCase("local")` fallaría. Se escribe al revés:
  `"local".equalsIgnoreCase(strategy)`.
- **Falta `@Component`**: los tests con `new` pasan, pero Spring no puede crear los objetos y la aplicación no
  arranca.

## Tres tests de ejemplo

`backend/src/test/java/es/uvigo/markpredictor/prediction/LocalPredictionAdapterTest.java`:

```java
package es.uvigo.markpredictor.prediction;

import es.uvigo.markpredictor.client.PredictionClient;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LocalPredictionAdapterTest {

    private final LocalPredictionAdapter adapter = new LocalPredictionAdapter();

    @Test
    void traduceLosDatosYDevuelveLaNotaSobre100() {
        // media 5 * 0.7 = 3.5 | 300 de 600 minutos = 1.5 | 20 % de ausencias = -0.4 | total 4.6 sobre 10
        assertEquals(46.0, adapter.predict(5, 80, 9, null, "local", List.of(4.0, 6.0)).score());
    }

    @Test
    void sinNotasUsaLaNotaPrevia() {
        assertEquals(72.0, adapter.predict(10, 100, 6, null, "local", List.of()).score());
    }

    @Test
    void lasEstrategiasDeSiempreSiguenYendoAPython() {
        PredictionClient python = new PredictionClient();
        PredictorFactory factory = new PredictorFactory(python, adapter);
        assertSame(adapter, factory.getPredictor("local"));
        assertSame(python, factory.getPredictor("historial"));
        assertSame(python, factory.getPredictor(null));
    }
}
```

## Cómo justificarlo

«He usado Adapter porque la clase dada no se puede modificar y su interfaz no coincide con la nuestra. La factoría
decide quién calcula según el nombre de la estrategia, y el servicio solo depende de la interfaz `Predictor`. Para
añadir otro estimador bastaría con otra clase y una línea en la factoría.»
