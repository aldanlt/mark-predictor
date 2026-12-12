# Simulacro 2 · Recomendación de horas de estudio

**Dificultad:** media · **Tiempo orientativo:** 2 h · Sin internet ni IA.

Os damos un microservicio Python ya terminado, `recommendation-service`, que calcula cuántas horas de estudio hacen
falta en cada asignatura para llegar a una nota. **No se puede modificar.** Está en
[`dado/recommendation-service`](dado/recommendation-service) y su contrato está al principio de `main.py`:

```
POST http://localhost:8004/recomendaciones
Petición:  {"nota_objetivo": 7, "asignaturas": [{"nombre": "Algoritmos", "dificultad": "DIFICIL", "horas": 3}]}
Respuesta: {"nota_objetivo": 7, "recomendaciones": [{"nombre": "Algoritmos", "horas_actuales": 3,
            "horas_recomendadas": 6.0, "alcanzable": true}]}
```

## Parte 1 · Integración con Java (4 puntos)

1. Añade `recommendation-service` a `docker-compose.yml` (puerto 8004), levántalo y pruébalo en http://localhost:8004/docs.
2. Crea el endpoint **`GET /api/students/{id}/recommendations?target=7`** (por defecto `target=5`), que devuelva una
   lista con `subject`, `currentHours`, `recommendedHours` y `reachable`.
   - Solo se piden las asignaturas del **curso académico más reciente** del estudiante (el de fecha de inicio más tardía).
   - `target` fuera de 0-10 → **400**, sin llamar al microservicio. Estudiante inexistente → **404**. Servicio caído → **503**.
   - Sin matrículas → lista vacía, sin llamar al microservicio.

## Parte 2 · Patrones (3 puntos)

- **Singleton**: la dirección del servicio, en `AppConfig`.
- **Adapter**: interfaz con lo que necesita Java y adaptador que traduce a `nota_objetivo`, `asignaturas`, `nombre`...
- **Decorator**: una nueva sección opcional del informe académico, `recommendations`, con las horas para **aprobar**
  (nota 5) cada asignatura del curso más reciente. Tiene que poder combinarse con las demás:
  `GET /api/reports/students/1?format=csv&extras=statistics,recommendations`.

## Parte 3 · Tests (3 puntos)

1. **Unitario** (microservicio simulado con Mockito): por ejemplo, que solo se envían las asignaturas del curso más reciente.
2. **De integración** (microservicio real en Docker): por ejemplo, que para un 7 una asignatura difícil necesita 6 h.

## Comprobación

```bash
curl "localhost:8080/api/students/1/recommendations?target=7"
```
→ Algoritmos 6,0 h e Ingeniería del Software 5,0 h (curso 2025/2026 de Ana, con los datos de ejemplo).
