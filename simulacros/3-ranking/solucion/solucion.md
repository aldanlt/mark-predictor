# Solución · Simulacro 3 (Ranking de estudiantes)

## Parte 1 · Integración (4 pts)

| Fichero | Qué se hace |
|---|---|
| `docker-compose.yml` | Servicio `ranking-service` (8005); variables en `backend` y `java-test` |
| `AppConfig` | `rankingServiceUrl` |
| `RankingServiceClient` | `POST /ranking/{criterio}`; errores → 400 o 503 |
| `RankingController` | `GET /api/ranking?criterion=`: solo llama a la fachada |
| `RankingResponse`, `RankingEntry` | El JSON que devuelve la API (`value` es `Double`: puede ser `null`) |

## Parte 2 · Patrones (3 pts)

- **Singleton**: `AppConfig.getInstance().getRankingServiceUrl()`.
- **Clase abstracta**: `RankingCriterion` con `getCode()`, `getPythonName()` y `getLabel()`;
  subclases `AverageCriterion` (average/media), `PassedCriterion` (passed/aprobadas) y `HoursCriterion` (hours/horas).
- **Factory**: `RankingCriterionFactory.create(code)`: sin criterio → media; desconocido → 400.
- **Adapter**: `RankingGenerator` (interfaz) y `RankingServiceAdapter`: `studentId/studentName/grades/studyHours →
  id/nombre/notas/horas` y `posicion/id/nombre/valor → position/studentId/studentName/value`.
- **Facade**: `RankingFacade.ranking(code)`: criterio (antes de nada, así un 400 no llama al servicio), datos de todos
  los estudiantes con sus notas existentes y llamada al adaptador.

## Parte 3 · Tests (3 pts)

- **Unitario** · `RankingFacadeTest.rankingByPassedSubjectsSendsEveryStudentWithTheirGrades`: `passed` llama al
  criterio `aprobadas` de Python con `[3.5, 6.2]` y la respuesta llega traducida.
- **Integración** · `RankingServiceIntegrationTest.javaGetsTheRankingFromThePythonService`: por media,
  **Bruno 7,5 → Ana 6,03 → Carla (sin notas, `null`)**.

## Ver la solución completa

En una rama aparte, con el servicio dado ya copiado y guardado:

```bash
git switch -c solucion-3 && cp -R simulacros/3-ranking/dado/. . && git add -A && git commit -m dado
```

```bash
git apply simulacros/3-ranking/solucion/solucion.patch
```

Después: `docker compose up --build -d`, `docker compose run --rm java-test` y el `curl` del enunciado.
Para volver: `git stash -u && git switch main`.
