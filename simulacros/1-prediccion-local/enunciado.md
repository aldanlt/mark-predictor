# Simulacro 1 · Predicción local

El departamento ha comprado un estimador de notas escrito en Java (`external/GradeEstimator.java`).
Se quiere usar como una estrategia de predicción más, llamada `local`, **sin llamar al microservicio Python**.

## Se entrega

`external/GradeEstimator.java`. **No se puede modificar.**

## Se pide

1. Una interfaz `prediction.Predictor` con el mismo método `predict(...)` que ya tiene `PredictionClient`.
   `PredictionClient` tiene que implementarla.
2. Una clase `prediction.LocalPredictionAdapter` que sea un `Predictor` y use `GradeEstimator`:
   - Devuelve la nota esperada **sobre 100** y con dos decimales, tanto en `base` como en `score`.
   - `strategy` es `"local"` y `coefficient` es `1.0`. La dificultad no influye.
   - Si el estudiante no tiene notas (lista vacía o `null`), se usa su nota previa como única nota.
3. Una clase `prediction.PredictorFactory`, con constructor `(PredictionClient, LocalPredictionAdapter)` y un método
   `getPredictor(String strategy)`. Devuelve el estimador local si la estrategia es `local`, sin importar las
   mayúsculas. En cualquier otro caso, incluido `null`, devuelve el cliente de Python.
4. `PredictionService` pasa a recibir `(StudentService, EnrollmentService, PredictorFactory)` y sirve tanto para la
   predicción general como para la de cada matrícula.

## Condiciones

- Todos los tests que ya existían tienen que seguir pasando.
- Escribe **2 o 3 tests propios** para la funcionalidad nueva, sin base de datos y sin llamar a Python.
- La aplicación tiene que seguir arrancando.
- Explica en dos o tres frases qué patrones has usado y por qué.
