# Solución · Simulacro 2 (Recomendación de horas)

## Parte 1 · Integración (4 pts)

| Fichero | Qué se hace |
|---|---|
| `docker-compose.yml` | Servicio `recommendation-service` (8004); variables en `backend` y `java-test` |
| `AppConfig` | `recommendationServiceUrl` |
| `RecommendationServiceClient` | `POST /recomendaciones`; errores → 400 o 503 |
| `RecommendationService` | Comprueba `target` (0-10, si no 400 **sin llamar**), busca el curso más reciente y solo envía sus asignaturas. Sin matrículas → lista vacía |
| `RecommendationController` | `GET /api/students/{id}/recommendations?target=` (por defecto 5) |

## Parte 2 · Patrones (3 pts)

- **Singleton**: `AppConfig.getInstance().getRecommendationServiceUrl()`.
- **Adapter**: `HoursRecommender` (interfaz con `SubjectHours` y `HoursRecommendation`) y `RecommendationServiceAdapter`,
  que traduce a `nota_objetivo`, `asignaturas`, `nombre`, `dificultad`, `horas` y de vuelta. `horas_recomendadas`
  puede ser `null` (no alcanzable): por eso es `Double` y no `double`.
- **Decorator**: `RecommendationsDecorator` (hereda de `ReportDecorator`) añade la sección `recommendations` con las
  horas para aprobar. En `AcademicReportFacade` basta con un `case "recommendations"` más (y pasarle el servicio).
  Como cambia el constructor de la fachada, también hay que actualizar `MockedServices` en los tests.

## Parte 3 · Tests (3 pts)

- **Unitario** · `RecommendationServiceTest.onlySubjectsOfTheLatestCourseAreSent`: con Algoritmos en 2024/2025 y
  Algoritmos + Inglés en 2025/2026, se envían solo las dos de 2025/2026 (6 h y 2 h) y la nota objetivo 7.
- **Integración** · `RecommendationServiceIntegrationTest.javaGetsRecommendationsFromThePythonService`:
  difícil 7 / (1,5 × 0,8) = 5,83 → **6 h**; fácil 7 / (1,5 × 1,2) = 3,89 → **4 h**.

## Ver la solución completa

En una rama aparte, con el servicio dado ya copiado y guardado:

```bash
git switch -c solucion-2 && cp -R simulacros/2-recomendaciones/dado/. . && git add -A && git commit -m dado
```

```bash
git apply simulacros/2-recomendaciones/solucion/solucion.patch
```

Después: `docker compose up --build -d`, `docker compose run --rm java-test` y el `curl` del enunciado.
Para volver: `git stash -u && git switch main`.
