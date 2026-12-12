# Solución · Simulacro 1 (Riesgo de abandono)

## Parte 1 · Integración (4 pts)

| Fichero | Qué se hace |
|---|---|
| `docker-compose.yml` | Servicio `risk-service` (puerto 8003); en `backend` y en `java-test`, `RISK_SERVICE_HOST` y `RISK_SERVICE_PORT` |
| `AppConfig` | Campo `riskServiceUrl` y `getRiskServiceUrl()`, igual que `reportServiceUrl` |
| `RiskServiceClient` | `POST /riesgo` con `RestTemplate`. 400 de Python → `BadRequestException`; no responde → `ServiceUnavailableException` (503) |
| `RiskController` | `GET /api/students/{id}/risk`: solo llama a la fachada |
| `StudentRisk` | El JSON que devuelve la API |

## Parte 2 · Patrones (3 pts)

- **Singleton**: `AppConfig.getInstance().getRiskServiceUrl()` en el cliente.
- **Adapter**: `RiskEvaluator` (interfaz, con `RiskRequest` y `RiskResult` en nombres de Java) y
  `RiskServiceAdapter`, que traduce `studentName → alumno`, `grades → notas`, `studyHours → horas_semanales`
  y, de vuelta, `nivel → level`, `puntuacion → score`, `motivos → reasons`.
- **Facade**: `RiskFacade.evaluateStudent(id)` busca el estudiante (404), recoge solo las notas que existen y llama al adaptador.

## Parte 3 · Tests (3 pts)

- **Unitario** · `RiskFacadeTest.riskIsCalculatedOnlyWithExistingGrades`: fachada y adaptador reales, cliente
  simulado con Mockito. Comprueba que se envían `[3.5, 6.2]` (la matrícula sin nota no cuenta) y las 5 h del
  estudiante, y que la respuesta llega traducida.
- **Integración** · `RiskServiceIntegrationTest.javaGetsTheRiskFromThePythonService`: adaptador y cliente reales
  contra el contenedor. 100 − 7 × 6,033 − 1,5 × 10 = **42,8 → MEDIO**.

> ⚠️ El test de integración necesita `docker compose up -d risk-service` antes de `docker compose run --rm java-test`,
> y `RISK_SERVICE_HOST: risk-service` en `java-test`: dentro de Docker, `localhost` es el propio contenedor.

## Ver la solución completa

En una rama aparte, con el servicio dado ya copiado y guardado:

```bash
git switch -c solucion-1 && cp -R simulacros/1-riesgo/dado/. . && git add -A && git commit -m dado
```

```bash
git apply simulacros/1-riesgo/solucion/solucion.patch
```

Después: `docker compose up --build -d`, `docker compose run --rm java-test` y el `curl` del enunciado.
Para volver: `git stash -u && git switch main`.
