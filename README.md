# Student Performance Predictor (mark-predictor)

Proyecto de **Ingeniería del Software (Universidade de Vigo, 26/27)**. Aplicación web para gestionar
estudiantes, asignaturas, cursos académicos y matrículas, predecir el rendimiento académico y
descargar informes con el historial de cada estudiante.

👉 **Explicación del proyecto paso a paso: [docs/explicacion.md](docs/explicacion.md)**

👉 **Examen: [guía para ampliar el proyecto](docs/guia-examen.md) · [hoja de patrones para integrar código dado](docs/hoja-examen-patrones.md)**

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

## API REST

| Método | Ruta | Para qué sirve |
|--------|------|----------------|
| GET / POST | `/api/subjects` | Listar / crear asignaturas `{"name", "difficulty": "FACIL" \| "MEDIA" \| "DIFICIL"}` |
| PUT / DELETE | `/api/subjects/{id}` | Modificar / eliminar una asignatura (no se puede si se usa en cursos o matrículas) |
| GET / POST | `/api/courses` | Listar / crear cursos `{"name": "2025/2026", "startDate", "endDate", "subjectIds": [1, 2]}` |
| PUT / DELETE | `/api/courses/{id}` | Modificar / eliminar un curso (no se puede si tiene matrículas) |
| GET / POST | `/api/students` | Listar / registrar estudiantes `{"name", "studyHours", "attendance", "previousGrade", "courseId", "subjects": [{"subjectId", "studyHours"}]}` |
| PUT / DELETE | `/api/students/{id}` | Modificar los datos / eliminar un estudiante (y sus matrículas) |
| GET | `/api/students/{id}/enrollments` | Historial académico |
| GET | `/api/students/{id}/prediction?strategy=` | Predicción general |
| GET | `/api/students/{id}/predictions?strategy=` | Predicción de cada matrícula (`basica`, `dificultad` por defecto, o `historial`) |
| POST | `/api/enrollments` | Matricular `{"studentId", "subjectId", "courseId", "studyHours", "grade"}` |
| PUT / DELETE | `/api/enrollments/{id}` | Cambiar horas y nota / eliminar una matrícula |
| GET | `/api/reports/students/{id}?format=csv` | Descargar el informe (`csv` o `json`). Opcional: `&statistics=true&predictions=true&summary=true` |
| GET | `/api/notifications` | Notificaciones académicas, de la más reciente a la más antigua |
| GET | `/api/activity` | Historial de actividad |

## Patrones de diseño

| Patrón | Clase |
|--------|-------|
| Singleton | [`config/AppConfig`](backend/src/main/java/es/uvigo/markpredictor/config/AppConfig.java) |
| Clase abstracta | [`report/AcademicReport`](backend/src/main/java/es/uvigo/markpredictor/report/AcademicReport.java) → `CsvReport`, `JsonReport` |
| Factory | [`report/ReportFactory`](backend/src/main/java/es/uvigo/markpredictor/report/ReportFactory.java) |
| Adapter | [`report/ReportServiceAdapter`](backend/src/main/java/es/uvigo/markpredictor/report/ReportServiceAdapter.java) (implementa `ReportGenerator` y usa `ReportServiceClient`) |
| Facade | [`report/AcademicReportFacade`](backend/src/main/java/es/uvigo/markpredictor/report/AcademicReportFacade.java) |
| **P8** Repository | [`repository/Repository`](backend/src/main/java/es/uvigo/markpredictor/repository/Repository.java) → `JpaRepositoryBase` → `StudentRepository`, `SubjectRepository`, `CourseRepository`, `EnrollmentRepository` |
| **P8** Strategy | [`prediction-service/main.py`](prediction-service/main.py): `EstrategiaPrediccion` → `PrediccionBasica`, `PrediccionPorDificultad`, `PrediccionPorHistorial` |
| **P8** Observer | [`event/`](backend/src/main/java/es/uvigo/markpredictor/event): `AcademicEventPublisher` + `NotificationObserver` y `ActivityLogObserver` |
| **P8** Decorator | [`report/ReportDecorator`](backend/src/main/java/es/uvigo/markpredictor/report/ReportDecorator.java) → `StatisticsDecorator`, `PredictionsDecorator`, `SummaryDecorator` |

## Tests

```bash
cd prediction-service && pip install -r requirements-dev.txt && pytest
cd report-service && pip install -r requirements-dev.txt && pytest
cd backend && mvn test        # también se ejecutan al hacer docker compose up --build
```

## Documentación Scrum

- [Práctica 6: planificación](docs/scrum/practica-6.md)
- [Práctica 7: planificación y diseño](docs/scrum/practica-7.md)
- [Práctica 8: planificación y diseño](docs/scrum/practica-8.md)
