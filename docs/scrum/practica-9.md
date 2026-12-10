# Práctica 9 – Pruebas unitarias: historias técnicas de calidad

## Roles

| Rol | Integrante |
|-----|------------|
| Scrum Master | Martín |
| Equipo de desarrollo | Martín, Aldán, Paulo (todos implementan pruebas) |

## 1. Product Backlog: historias técnicas de calidad

| ID | Historia técnica | Pruebas | Herramientas | Responsable de producción | Implementa las pruebas |
|----|------------------|---------|--------------|---------------------------|------------------------|
| HT-01 | Validación de entidades | 001-030 (30) | JUnit 5 | `Student`, `Subject`, `Course`, `Enrollment` | Aldán |
| HT-02 | Repositorios | 031-054 (24) | JUnit 5 + H2 | `StudentRepository`, `JpaRepositoryBase` y repositorios JPA | Paulo |
| HT-03 | Lógica de negocio | 055-074 (20) | JUnit 5 + Mockito | `StudentService`, `CourseService`, `EnrollmentService`, `PredictionService` | Martín |
| HT-04 | Singleton, Factory, Adapter y Facade | 075-086 (12) | JUnit 5 + Mockito | `AppConfig`, `ReportFactory`, `ReportServiceAdapter`, `AcademicReportFacade` | Aldán |
| HT-05 | Observer | 087-094 (8) | JUnit 5 + Mockito | `AcademicEventPublisher`, `EnrollmentService` | Paulo |
| HT-06 | Decorator | 095-105 (11) | JUnit 5 + Mockito | `StatisticsDecorator`, `SummaryDecorator`, `PredictionsDecorator` | Martín |
| HT-07 | Predictor Python | 106-130 (25) | Pytest | `prediction-service/app/predictor/` | Paulo |
| HT-08 | Informes Python | 131-150 (20) | Pytest | `report-service/main.py` | Aldán |

> Reparto inicial: quien acabe antes revisa las pruebas de otro bloque o ayuda a corregir los fallos que aparezcan.

## 2. Reglas comunes (definición de "hecho")

- Cada prueba tiene **exactamente** el nombre del catálogo y sigue el esquema Arrange / Act / Assert.
- Son independientes y repetibles: datos creados en cada test, sin MySQL real ni HTTP real.
- Se simulan solo las **dependencias** (repositorios, clientes de microservicios, observadores), nunca la clase probada.
- Si una prueba falla, se analiza y se **corrige la producción**; el resultado esperado no se cambia.

## 3. Errores de producción detectados y corregidos

| Prueba(s) | Problema | Corrección |
|-----------|----------|------------|
| 002-007, 009-011, 016-022, 023-030 | Las entidades aceptaban datos no válidos (nombre vacío, fechas al revés, nota 11...) | Constructores con validación (`IllegalArgumentException`) en `Student`, `Subject`, `Course` y `Enrollment`. Los servicios reutilizan esas reglas en lugar de repetirlas. El constructor `Student(id, name, hours)` del profesor sigue sin validar, como piden sus tests. |
| 033, 039, 045, 051 | `create(null)` fallaba con un `NullPointerException` cualquiera | Los repositorios rechazan `null` con `IllegalArgumentException`. |
| 103 | El decorador de predicciones pedía al microservicio las predicciones de **todas** las matrículas y después filtraba | Nuevo `PredictionService.predictLatestCourse`: solo pide las del curso más reciente. |
| 111, 121 | La fórmula aceptaba horas negativas | `calculate_predicted_grade` lanza `ValueError`. |
| 119, 120, 130 | Las estrategias dependían de FastAPI (`HTTPException`) y aceptaban dificultad `None` | Estrategias en `app/predictor/strategies.py`, sin FastAPI, con `ValueError`. El endpoint lo convierte en un 400. La predicción general usa la estrategia `basica` (mismo resultado). |
| 124 | La estrategia histórica no admitía notas ausentes | Las notas `None` se ignoran. |

## 4. Ejecución

Ver la sección **Tests** del [README](../../README.md): `docker compose run --rm java-test`,
`docker compose --profile tests run --rm python-test` y `docker compose --profile tests run --rm python-reports-test`.
