# Solución · Predicción local

Código completo en [solucion.patch](solucion.patch). Pasan los 31 tests de Java del proyecto y los 20 de corrección.

## Patrones

- **Adapter** (`LocalPredictionAdapter`): la aplicación necesita un `Predictor` y lo que hay es un `GradeEstimator`
  con otro método, otros tipos y otras unidades.
- **Factory** (`PredictorFactory`): recibe un nombre y devuelve el objeto que hace el trabajo.
- **Strategy**: `PredictionService` solo conoce la interfaz `Predictor`, así que le da igual quién calcule.

## Orden para hacerlo

1. Apunta del enunciado los nombres de clases, constructores y métodos. Es el contrato que usarán los tests.
2. Crea `Predictor` copiando la firma de `PredictionClient.predict` y añade `implements Predictor` a ese cliente.
3. Escribe el adaptador en cuatro pasos: proteger, traducir la entrada, llamar y traducir la salida.
4. Escribe la factoría.
5. En `PredictionService`, cambia `predictionClient.predict(...)` por
   `predictorFactory.getPredictor(strategy).predict(...)`.

## Lo que traduce el adaptador

| Nuestro proyecto | `GradeEstimator` | Conversión |
|---|---|---|
| `studyHours` (horas) | `weeklyMinutes` (`int`) | `(int) Math.round(studyHours * 60)` |
| `List<Double>` (0-10) | `double[]` (0-100) | Un bucle con `* 10` |
| `predictedGrade` (0-10) | `expected` (0-100) | `Math.round(expected * 10) / 100.0` |

## Trampas

- **Las notas van sobre 100**: hay que multiplicar al entrar y dividir al salir.
- **Minutos, no horas**: `(int) studyHours * 60` es un error, porque convierte 2,5 en 2 antes de multiplicar.
- **Sin notas**, `GradeEstimator` lanza una excepción. Hay que pasarle un 5.
- **`strategy` puede ser `null`**: `strategy.equalsIgnoreCase("local")` fallaría. Se escribe al revés:
  `"local".equalsIgnoreCase(strategy)`.
- **Falta `@Component`**: los tests con `new` pasan, pero Spring no puede crear los objetos y la aplicación no
  arranca.

## Tres tests de ejemplo

`backend/src/test/java/edu/example/studentperformance/LocalPredictionAdapterTest.java`:

```java
package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LocalPredictionAdapterTest {

    private final LocalPredictionAdapter adapter = new LocalPredictionAdapter();

    @Test
    void traduceLosDatosYDevuelveLaNotaSobre10() {
        // media 50 * 0.7 = 35 | 300 de 600 minutos = 15 | total 50 sobre 100
        assertEquals(5.0, adapter.predict(5, null, "local", List.of(4.0, 6.0)).predictedGrade());
    }

    @Test
    void sinNotasUsaUnCinco() {
        assertEquals(6.5, adapter.predict(10, null, "local", List.of()).predictedGrade());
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
