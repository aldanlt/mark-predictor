# Simulacro 1 · Riesgo de abandono

**Dificultad:** baja · **Tiempo orientativo:** 1 h 30 min · Sin internet ni IA.

Os damos un microservicio Python ya terminado, `risk-service`, que calcula el riesgo de que un estudiante abandone
a partir de sus notas y sus horas de estudio. **No se puede modificar.** Está en
[`dado/risk-service`](dado/risk-service) y su contrato está escrito al principio de `main.py`:

```
POST http://localhost:8003/riesgo
Petición:  {"alumno": "Ana", "notas": [3.5, 6.2, 8.4], "horas_semanales": 10}
Respuesta: {"alumno": "Ana", "nivel": "MEDIO", "puntuacion": 42.8, "motivos": []}
```

## Parte 1 · Integración con Java (4 puntos)

1. Añade `risk-service` a `docker-compose.yml` (puerto 8003), levántalo y pruébalo en http://localhost:8003/docs.
2. Crea en el backend Java el endpoint **`GET /api/students/{id}/risk`**, que devuelva:

```json
{"studentId": 1, "studentName": "Ana Martínez", "level": "MEDIO", "score": 42.8, "reasons": []}
```

   - Las notas que se envían son las de **todas las matrículas del estudiante que tienen nota** (las que no tienen nota no cuentan).
   - Las horas son las horas de estudio del estudiante (`studyHours`).
   - Estudiante inexistente → **404**. Microservicio caído → **503**.

## Parte 2 · Patrones (3 puntos)

- **Singleton**: la dirección del servicio se obtiene de `AppConfig`, como las de los otros microservicios.
- **Adapter**: el resto de Java no trabaja con los nombres de Python (`alumno`, `notas`, `horas_semanales`, `nivel`...).
  Define una interfaz con lo que necesita la aplicación y una clase adaptadora que traduzca y use el cliente HTTP.
- **Facade**: una clase con un único método que haga todos los pasos (estudiante, notas, llamada); el controlador solo la llama.

## Parte 3 · Tests (3 puntos)

Dos tests de **la funcionalidad** (no de los patrones):

1. **Unitario**: comprueba la lógica Java con el microservicio **simulado** con Mockito. Por ejemplo, que solo se
   envían las notas que existen y que la respuesta llega bien traducida.
2. **De integración**: Java llamando al microservicio **real** levantado en Docker, comprobando un resultado calculado a mano.

Pásalos con `docker compose run --rm java-test` (con el servicio levantado).

## Comprobación

Con los datos de ejemplo (`python3 scripts/seed_demo.py`):

```bash
curl localhost:8080/api/students/1/risk
```
→ `"level":"MEDIO","score":42.8` (Ana: notas 3,5, 6,2 y 8,4, y 10 horas).
