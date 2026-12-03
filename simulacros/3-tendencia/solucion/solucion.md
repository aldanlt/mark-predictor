# Solución · Tendencia del estudiante

Código completo en [solucion.patch](solucion.patch). Pasan los 12 tests de Java del proyecto y los 11 de corrección, y
en `prediction-service`, 11 y 11.

## Patrones

- **Strategy** (`PrediccionPorTendencia`): otra forma de calcular la predicción, registrada en `ESTRATEGIAS`.
- **Adapter**: esa misma clase adapta `AnalizadorTendencia`, que usa notas sobre 100 y lanza un error con menos de dos.
- **Decorator** (`TrendDecorator`): información opcional que se combina con las demás secciones.
- **Facade**: aplica el decorador si se pide.

## Orden para hacerlo

1. Python: importa la clase, crea la estrategia y regístrala en `ESTRATEGIAS`.
2. `prediction-service/Dockerfile`: cambia `COPY main.py .` por `COPY *.py .`
3. Java: crea `TrendDecorator`. `PredictionsDecorator` es el mejor modelo, porque también usa `PredictionService`.
4. Fachada: el método de 5 parámetros pasa a llamar al nuevo de 6 con `trend = false`.
5. Controlador: un `@RequestParam` más.

## Trampas

- **El Dockerfile solo copia `main.py`.** Los tests pasan en tu ordenador, pero el contenedor falla con
  `ModuleNotFoundError`. **Ningún test lo detecta.**
- **Tres escalas distintas**: las notas van de 0 a 10, y el analizador y las predicciones, de 0 a 100. En Java, la media
  se multiplica por 10 antes de comparar.
- **Primero se limita `base` y después se aplica el coeficiente.** Con notas 5 y 9, la recta da 130. Limitada a 100 y
  multiplicada por 0,8 da 80, no 100.
- **«Más de 5»** es `>`, no `>=`. Con 5 exactos es `ESTABLE`.
- **El orden de las notas importa.** `EnrollmentService.history` ya las devuelve del curso más antiguo al más reciente.
- **Si cambias el método de la fachada sin dejar el de 5 parámetros**, dejan de compilar las llamadas que ya había.

## Tres tests de ejemplo

`backend/src/test/java/es/uvigo/markpredictor/report/TrendDecoratorTest.java`. El `PredictionService` es falso:

```java
package es.uvigo.markpredictor.report;

import es.uvigo.markpredictor.client.PredictionResult;
import es.uvigo.markpredictor.service.PredictionService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrendDecoratorTest {

    /** En vez de llamar a Python, siempre predice un 80. */
    static class FakePredictionService extends PredictionService {
        FakePredictionService() {
            super(null, null, null);
        }

        @Override
        public PredictionResult predictStudent(Long studentId, String strategy) {
            return new PredictionResult(strategy, 80, 1, 80);
        }
    }

    private Object tendencia(EnrollmentRecord... matriculas) {
        AcademicReport informe = new CsvReport(1L, "Ana", List.of(matriculas));
        return new TrendDecorator(informe, new FakePredictionService()).getExtraSections().get("trend");
    }

    @Test
    void comparaLaMediaConLaPrediccion() {
        assertEquals(Map.of("current_average", 50.0, "predicted_score", 80.0, "direction", "SUBE"),
                tendencia(new EnrollmentRecord("Algoritmos", "2024/2025", 5, 4.0),
                        new EnrollmentRecord("Redes", "2025/2026", 5, 6.0)));
    }

    @Test
    void conUnaSolaNotaNoHayDatos() {
        assertEquals(Map.of("direction", "SIN DATOS"),
                tendencia(new EnrollmentRecord("Algoritmos", "2024/2025", 5, 4.0)));
    }
}
```

Al final de `prediction-service/tests/test_main.py`:

```python
def test_tendencia_limita_la_base_antes_del_coeficiente():
    datos = {**DATOS, "strategy": "tendencia", "difficulty": "DIFICIL", "grades": [5, 9]}
    respuesta = client.post("/predict", json=datos).json()
    assert respuesta["base"] == 100   # la recta da 130
    assert respuesta["score"] == 80
```

## Cómo justificarlo

«La predicción nueva es una estrategia más, así que no se tocan las otras, y a la vez adapta la clase dada a nuestro
contrato. La sección del informe es opcional y se combina con las demás, por eso es un Decorator.»
