# Simulacro 3 · Tendencia del estudiante

Se quiere saber si un estudiante va a mejor o a peor. Se dispone de un analizador escrito en Python
(`prediction-service/app/analisis_tendencia.py`).

## Se entrega

`prediction-service/app/analisis_tendencia.py`. **No se puede modificar.**

## Se pide

**En Python**, una estrategia de predicción `tendencia`:

1. `base` es la proyección de las notas del estudiante, limitada a 0-10.
2. `predicted_grade` es `base` por el coeficiente de dificultad, también limitado a 0-10.
3. Con menos de dos notas, da los mismos valores que la estrategia `dificultad`.

**En Java**, una sección opcional `trend` en el informe:

4. `PredictionService.predictTrend(List<Double> grades)` pide a Python la predicción con la estrategia `tendencia`, con 0
   horas y sin dificultad, y devuelve la nota prevista.
5. Una clase `TrendDecorator(AcademicReport, PredictionService)` añade la sección con estos datos:
   - `current_average`: la media de las notas, con dos decimales. Las matrículas sin nota no cuentan.
   - `predicted_grade`: lo que devuelve `predictTrend` con esas notas.
   - `direction`: `SUBE` si la predicción supera a la media en **más de** 0,5 puntos, `BAJA` si está más de 0,5 puntos por
     debajo y `ESTABLE` en el resto de casos.
6. Con menos de dos notas, la sección solo contiene `direction: "SIN DATOS"` y no se llama al microservicio.
7. La sección se activa con `extras=trend`.

## Condiciones

- Todos los tests de Java y de Python que ya existían tienen que seguir pasando.
- Escribe **2 o 3 tests propios**, al menos uno en cada lenguaje, sin base de datos.
- Explica en dos o tres frases qué patrones has usado y por qué.
