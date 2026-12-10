# Solución · Tendencia del estudiante

Código completo en [solucion.patch](solucion.patch). Pasan los 31 tests de Java del proyecto y los 12 de corrección, y
en `prediction-service`, 18 y 11.

## Patrones

- **Strategy** (`PrediccionPorTendencia`): otra forma de calcular la predicción, registrada en `ESTRATEGIAS`.
- **Adapter**: esa misma clase adapta `AnalizadorTendencia`, que usa notas sobre 100 y lanza un error con menos de dos.
- **Decorator** (`TrendDecorator`): información opcional que se combina con las demás secciones.
- **Facade**: aplica el decorador si se pide.

## Orden para hacerlo

1. Python: importa la clase (`from .analisis_tendencia import AnalizadorTendencia`), crea la estrategia y regístrala en
   `ESTRATEGIAS`.
2. Java: añade `predictTrend` a `PredictionService`.
3. Crea `TrendDecorator`. `PredictionsDecorator` es el mejor modelo, porque también usa `PredictionService`.
4. Un `case "trend"` en `AcademicReportFacade.decorate`.

## Trampas

- **El punto del `import`.** Dentro de `app/`, `from analisis_tendencia import ...` da `ModuleNotFoundError`.
- **El analizador trabaja de 0 a 100** y nuestras notas van de 0 a 10: `* 10` al entrar y `/ 10` al salir.
- **Primero se limita `base` y después se aplica el coeficiente.** Con notas 5 y 9, la recta da 13. Limitada a 10 y
  multiplicada por 0,8 da 8, no 10.
- **«Más de 0,5»** es `>`, no `>=`. Con 0,5 exactos es `ESTABLE`.
- **El orden de las notas importa.** `EnrollmentService.history` ya las devuelve del curso más antiguo al más reciente.

## Tres tests de ejemplo

`backend/src/test/java/edu/example/studentperformance/TrendDecoratorTest.java`. El `PredictionService` es falso:

```java
package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrendDecoratorTest {

    /** En vez de llamar a Python, siempre predice un 8. */
    static class FakePredictionService extends PredictionService {
        FakePredictionService() {
            super(null, null);
        }

        @Override
        public double predictTrend(List<Double> grades) {
            return 8;
        }
    }

    private Object tendencia(EnrollmentRecord... matriculas) {
        AcademicReport informe = new CsvReport(1, "Ana", List.of(matriculas));
        return new TrendDecorator(informe, new FakePredictionService()).getExtraSections().get("trend");
    }

    @Test
    void comparaLaMediaConLaPrediccion() {
        assertEquals(Map.of("current_average", 5.0, "predicted_grade", 8.0, "direction", "SUBE"),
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
    assert respuesta["base"] == 10   # la recta da 13
    assert respuesta["predicted_grade"] == 8
```

## Cómo justificarlo

«La predicción nueva es una estrategia más, así que no se tocan las otras, y a la vez adapta la clase dada a nuestro
contrato. La sección del informe es opcional y se combina con las demás, por eso es un Decorator.»
