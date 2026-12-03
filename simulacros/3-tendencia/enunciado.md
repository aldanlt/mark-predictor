# Simulacro 3 · Tendencia del estudiante

Se quiere saber si un estudiante va a mejor o a peor. Se dispone de un analizador escrito en Python
(`prediction-service/analisis_tendencia.py`).

## Se entrega

`prediction-service/analisis_tendencia.py`. **No se puede modificar.**

## Se pide

**En Python**, una estrategia de predicción `tendencia`:

1. `base` es la proyección de las notas del estudiante, sobre 100 y limitada a 0-100.
2. `score` es `base` por el coeficiente de dificultad, también limitado a 0-100.
3. Con menos de dos notas, da los mismos valores que la estrategia `dificultad`.

**En Java**, una sección opcional `trend` en el informe, con una clase
`TrendDecorator(AcademicReport, PredictionService)`:

4. `current_average`: la media de las notas, sobre 100 y con dos decimales. Las matrículas sin nota no cuentan.
5. `predicted_score`: la predicción general del estudiante con la estrategia `tendencia`.
6. `direction`: `SUBE` si la predicción supera a la media en **más de** 5 puntos, `BAJA` si está más de 5 puntos por
   debajo y `ESTABLE` en el resto de casos.
7. Con menos de dos notas, la sección solo contiene `direction: "SIN DATOS"` y no se llama al microservicio.
8. `AcademicReportFacade.generateReport` admite un sexto parámetro `boolean trend`, y la API, `&trend=true`.
   Quien no lo use no nota ningún cambio.

## Condiciones

- Todos los tests de Java y de Python que ya existían tienen que seguir pasando.
- Escribe **2 o 3 tests propios**, al menos uno en cada lenguaje, sin base de datos.
- El microservicio tiene que funcionar también **dentro de Docker**.
- Explica en dos o tres frases qué patrones has usado y por qué.
