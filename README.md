# Student Performance Predictor (mark-predictor)

Proyecto de **Ingeniería del Software (Universidade de Vigo, 26/27)**. Aplicación web para gestionar
estudiantes, asignaturas, cursos académicos y matrículas, predecir el rendimiento académico y
descargar informes con el historial de cada estudiante.

👉 **Explicación del proyecto paso a paso: [docs/explicacion.md](docs/explicacion.md)**

👉 **Examen: [comodín](simulacros/comodin.md) y [guía para ampliar el proyecto](docs/guia-examen.md)**

## Arquitectura

```
Navegador ──► frontend (Nginx) ──/api──► backend Java (Spring Boot) ──► prediction-service (Python)
                                               │                    └──► report-service (Python)
                                               ▼
                                             MySQL
```

| Servicio | Carpeta | Dirección |
|----------|---------|-----------|
| Frontend | `frontend/` | http://localhost:3000 |
| Backend Java (API REST) | `backend/` | http://localhost:8080/api |
| Microservicio de predicciones | `prediction-service/` | http://localhost:8000/docs |
| Microservicio de informes | `report-service/` | http://localhost:8001/docs |
| MySQL | (imagen oficial) | `localhost:3307` |

## Puesta en marcha

Requisito: Docker Desktop.

```bash
docker compose up --build
```

Abre http://localhost:3000. Para cargar datos de ejemplo (con la tabla de Ana del enunciado):

```bash
python3 scripts/seed_demo.py
```

Los datos se guardan en el volumen `mysql-data`, así que se conservan al reiniciar los contenedores.
Para borrarlos: `docker compose down -v`.

> Si vienes de una versión con asistencia y nota previa, hay que borrar la base de datos una vez: las tablas han cambiado.

## API REST

| Método | Ruta | Para qué sirve |
|--------|------|----------------|
| GET / POST | `/api/subjects` | Listar / crear asignaturas `{"name", "difficulty": "FACIL" \| "MEDIA" \| "DIFICIL"}` |
| PUT / DELETE | `/api/subjects/{id}` | Modificar / eliminar una asignatura (no se puede si se usa en cursos o matrículas) |
| GET / POST | `/api/courses` | Listar / crear cursos `{"name": "2025/2026", "startDate", "endDate", "subjectIds": [1, 2]}` |
| PUT / DELETE | `/api/courses/{id}` | Modificar / eliminar un curso (no se puede si tiene matrículas) |
| GET / POST | `/api/students` | Listar / registrar estudiantes `{"name", "studyHours", "courseId", "subjects": [{"subjectId", "studyHours"}]}` |
| PUT / DELETE | `/api/students/{id}` | Modificar los datos / eliminar un estudiante (y sus matrículas) |
| GET | `/api/students/{id}/enrollments` | Historial académico |
| GET | `/api/students/{id}/prediction` | Predicción general (0-10), solo con las horas de estudio |
| GET | `/api/students/{id}/predictions?strategy=` | Predicción de cada matrícula (`basica`, `dificultad` por defecto, o `historial`) |
| POST | `/api/enrollments` | Matricular `{"studentId", "subjectId", "courseId", "studyHours", "grade"}` |
| PUT / DELETE | `/api/enrollments/{id}` | Cambiar horas y nota / eliminar una matrícula |
| GET | `/api/reports/students/{id}?format=csv` | Descargar el informe (`csv` o `json`). Opcional: `&extras=statistics,predictions,summary` |
| GET | `/api/notifications` | Notificaciones académicas, de la más reciente a la más antigua |
| GET | `/api/activity` | Historial de actividad |

## Dónde está cada cosa

Todo el código Java está en un solo paquete, `edu.example.studentperformance`
([carpeta](backend/src/main/java/edu/example/studentperformance)). El final del nombre dice qué hace cada clase:

| Termina en… | Qué hace |
|---|---|
| `Controller` | Recibe las peticiones de la API |
| `Service` | Comprueba las reglas |
| `Repository` | Lee y guarda en MySQL |
| `Report`, `Decorator` | Informes y sus secciones opcionales |
| `Observer` | Reacciona a los eventos (notificaciones, historial) |
| `Client` | Llama a los microservicios Python |
| `Request`, `Prediction`, `Result` | Datos que entran o salen |

## Patrones de diseño

| Patrón | Clase |
|--------|-------|
| Singleton | [`AppConfig`](backend/src/main/java/edu/example/studentperformance/AppConfig.java) |
| Clase abstracta | [`AcademicReport`](backend/src/main/java/edu/example/studentperformance/AcademicReport.java) → `CsvReport`, `JsonReport` |
| Factory | [`ReportFactory`](backend/src/main/java/edu/example/studentperformance/ReportFactory.java) |
| Adapter | [`ReportServiceAdapter`](backend/src/main/java/edu/example/studentperformance/ReportServiceAdapter.java) (implementa `ReportGenerator` y usa `ReportServiceClient`) |
| Facade | [`AcademicReportFacade`](backend/src/main/java/edu/example/studentperformance/AcademicReportFacade.java) |
| **P8** Repository | [`Repository`](backend/src/main/java/edu/example/studentperformance/Repository.java) → `JpaRepositoryBase` → `SubjectRepository`, `CourseRepository`, `EnrollmentRepository`; y `StudentRepository` (en memoria) → `JpaStudentRepository` (MySQL) |
| **P8** Strategy | [`prediction-service/app/main.py`](prediction-service/app/main.py): `EstrategiaPrediccion` → `PrediccionBasica`, `PrediccionPorDificultad`, `PrediccionPorHistorial` |
| **P8** Observer | [`AcademicEventPublisher`](backend/src/main/java/edu/example/studentperformance/AcademicEventPublisher.java) → `AcademicEventObserver`: `NotificationObserver` y `ActivityLogObserver` |
| **P8** Decorator | [`ReportDecorator`](backend/src/main/java/edu/example/studentperformance/ReportDecorator.java) → `StatisticsDecorator`, `PredictionsDecorator`, `SummaryDecorator` |

## Tests (Práctica 9)

Desde la raíz del proyecto. Cada orden crea un contenedor temporal, ejecuta los tests y lo borra (`--rm`).
No arrancan MySQL ni los demás servicios, y ningún test hace peticiones HTTP reales.

```bash
docker compose run --rm java-test
```

```bash
docker compose --profile tests run --rm python-test
```

```bash
docker compose --profile tests run --rm python-reports-test
```

| Orden | Qué ejecuta | Tests |
|-------|-------------|-------|
| `java-test` | `mvn -B test` en `backend/` (JUnit 5 + Mockito) | 124: los 105 del catálogo (001-105) y los 19 del profesor |
| `python-test` | `pytest -v` en `prediction-service/` | 46: los 25 del catálogo (106-130), los del profesor y los de la API |
| `python-reports-test` | `pytest -v` en `report-service/` | 26: los 20 del catálogo (131-150) y los de la API |

Dónde está cada bloque del catálogo:

| Bloque | Ficheros |
|--------|----------|
| HT-01 Entidades | `StudentTest`, `SubjectTest`, `CourseTest`, `EnrollmentTest` |
| HT-02 Repositorios | `InMemoryStudentRepositoryTest` (en memoria) y `SubjectRepositoryTest`, `CourseRepositoryTest`, `EnrollmentRepositoryTest` (repositorios JPA reales sobre H2 en memoria, sin MySQL) |
| HT-03 Lógica de negocio | `StudentServiceMockTest`, `CourseServiceTest`, `EnrollmentServiceTest`, `PredictionServiceTest` |
| HT-04 Singleton, Factory, Adapter, Facade | `AppConfigTest`, `ReportFactoryTest`, `ReportServiceAdapterTest`, `AcademicReportFacadeTest` |
| HT-05 Observer | `ObserverTest` |
| HT-06 Decorator | `DecoratorTest` |
| HT-07 Predictor Python | `test_basic_prediction.py`, `test_difficulty_prediction.py`, `test_historical_prediction.py`, `test_prediction_strategy.py` |
| HT-08 Informes Python | `test_json_report.py`, `test_csv_report.py` |

Los tests de Java usan un montaje común (`MockedServices`): repositorios, clientes HTTP y observadores simulados
con Mockito, y servicios, fachada y publicador reales. `StudentRepositoryTest`, `StudentServiceTest`,
`StudentPredictionTest` y `test_predictor.py` son los tests del profesor, sin ningún cambio.

## Documentación Scrum

- [Práctica 6: planificación](docs/scrum/practica-6.md)
- [Práctica 7: planificación y diseño](docs/scrum/practica-7.md)
- [Práctica 8: planificación y diseño](docs/scrum/practica-8.md)
- [Práctica 9: historias técnicas de calidad (pruebas unitarias)](docs/scrum/practica-9.md)
