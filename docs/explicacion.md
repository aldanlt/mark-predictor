# Cómo funciona mark-predictor

Una explicación sencilla, pieza a pieza, de la aplicación *Student Performance Predictor*.

---

## 1. ¿Qué hace la aplicación?

- Registra **asignaturas** (con dificultad Fácil, Media o Difícil).
- Registra **cursos académicos** (2024/2025, 2025/2026…) y qué asignaturas se imparten en cada uno.
- Registra **estudiantes** y los **matricula** en asignaturas de un curso, con sus horas de estudio.
- Guarda la **nota** de cada matrícula, así que se conserva el historial aunque el alumno repita.
- **Predice** el rendimiento de cada estudiante en cada asignatura.
- Genera un **informe** del historial en CSV o JSON.

---

## 2. Las cinco piezas

```
Navegador ──► frontend (Nginx) ──/api──► backend Java ──► prediction-service (Python)
                                              │       └──► report-service (Python)
                                              ▼
                                            MySQL
```

| Pieza | Qué hace | Tecnología |
|-------|----------|------------|
| **frontend** | Las pantallas que ve el usuario | HTML + CSS + JavaScript, servido con Nginx |
| **backend** | Recibe las peticiones, aplica las reglas y guarda los datos | Java + Spring Boot |
| **prediction-service** | Hace los cálculos de predicción | Python + FastAPI |
| **report-service** | Construye los ficheros CSV y JSON | Python + FastAPI |
| **MySQL** | Base de datos donde se guarda todo | MySQL 8 |

Cada pieza tiene **una sola responsabilidad**: el frontend no sabe calcular, el backend no sabe construir un
CSV y los servicios Python no saben qué es una base de datos. Por eso, si cambia la fórmula de predicción,
solo hay que tocar `prediction-service`.

---

## 3. Ejemplo: ¿qué pasa al pulsar «Predicción»?

1. El **frontend** (`app.js`) hace `GET /api/students/1/predictions`.
2. **Nginx** reenvía la petición al backend (`nginx.conf`).
3. `StudentController` recibe la petición y llama a `PredictionService`.
4. `PredictionService` pide a la base de datos las matrículas del estudiante.
5. Para cada matrícula, `PredictionClient` envía al servicio Python:
   `{"study_hours": 6, "difficulty": "DIFICIL", "grades": [3.5, 8.4]}`
6. El **servicio Python** calcula y responde:
   `{"strategy": "dificultad", "base": 9.0, "coefficient": 0.8, "predicted_grade": 7.2}`.
7. El backend junta todos los resultados y los devuelve como JSON.
8. El frontend pinta la tabla.

---

## 4. El backend Java por capas

Todo está en una sola carpeta y un solo paquete, `backend/src/main/java/edu/example/studentperformance/`. Así no hacen falta `import` entre
nuestras clases. El final del nombre dice qué hace cada una:

| Termina en… | Qué hace | Ejemplo |
|---------|--------------|---------|
| (nada) | **Entidades**: clases que se guardan como tablas (`@Entity`) | `Student`, `Subject`, `Course`, `Enrollment` |
| `Repository` | Lee y guarda en MySQL (patrón Repository, P8) | `EnrollmentRepository.findByStudentId` |
| `Service` | Las **reglas de negocio** | «no se puede borrar un curso con matrículas» |
| `Controller` | Las **rutas de la API REST** (`@GetMapping`, `@PostMapping`…) | `GET /api/students` |
| `Request` | Datos que llegan de un formulario | `StudentRequest` |
| `Client` | Llama a los microservicios Python | `PredictionClient` |
| `Report`, `Decorator`, `Factory` | Los informes (patrones de la P7 y la P8) | `ReportFactory` |
| `Observer` | Reacciona a los eventos (patrón Observer, P8) | `NotificationObserver` |
| `Exception` | Errores propios; `ErrorHandler` los convierte en respuestas HTTP | `NotFoundException` → 404 |
| `Config` | Configuración (`AppConfig`, conexión a MySQL) | |

**Regla de oro:** el controlador solo recibe y responde; las decisiones se toman en el servicio, y el
repositorio solo habla con la base de datos.

### Las entidades y sus relaciones

```
Student 1 ──── * Enrollment * ──── 1 Subject
                    │
                    * ──── 1 Course * ──── * Subject   (asignaturas que se imparten en el curso)
```

- **Enrollment** (matrícula) es la pieza central: une estudiante + asignatura + curso, y guarda las
  horas de estudio y la nota (`grade`, que puede estar vacía).
- La restricción única `(student, subject, course)` impide matricular dos veces en la misma asignatura
  y curso, pero **sí** permite repetir la asignatura en otro curso. Así se conserva el historial:

| Estudiante | Asignatura | Curso | Nota |
|------------|------------|-------|------|
| Ana | Algoritmos | 2024/2025 | 3,5 |
| Ana | Algoritmos | 2025/2026 | 6,2 |
| Ana | Ingeniería del Software | 2025/2026 | 8,4 |

Todas las entidades heredan de `BaseEntity`, que tiene el `id` (un `int` que pone MySQL).

### Base de datos

No escribimos SQL: con `spring.jpa.hibernate.ddl-auto=update`, **Hibernate crea las tablas** a partir de
las entidades al arrancar (`student`, `subject`, `course`, `course_subjects`, `enrollment`). Los datos
se guardan en un volumen de Docker, por eso no se pierden al reiniciar.

### Errores

Cuando algo falla, el servicio lanza una excepción, por ejemplo
`throw new ConflictException("Ya existe el curso 2025/2026")`. `ErrorHandler` la captura y responde
con el código adecuado y `{"error": "..."}`, que el frontend muestra en rojo.

| Excepción | Código HTTP | Cuándo |
|-----------|-------------|--------|
| `BadRequestException` | 400 | Datos no válidos (horas negativas, nota 11, fechas al revés…) |
| `NotFoundException` | 404 | El estudiante, curso… no existe |
| `ConflictException` | 409 | Duplicados, o borrar un curso con matrículas |
| `ServiceUnavailableException` | 503 | Un microservicio Python no responde |

---

## 5. Los microservicios Python

**prediction-service** (`POST /predict`). La fórmula base es la del profesor y está en `app/predictor/predictor_subject.py`:

```
base = 1,5 × horas de estudio        (como máximo, 10)
predicción = base × coeficiente      Fácil 1,2 · Media 1,0 · Difícil 0,8   (como máximo, 10)
```

Con 4 horas, la base es 6 y la predicción, 7,2 (fácil), 6 (media) o 4,8 (difícil). Si no se envía dificultad, el coeficiente
es 1: es la predicción general del estudiante.

**report-service** (`POST /reports/csv` o `/reports/json`): recibe el estudiante y sus matrículas y
devuelve el texto del fichero. Usa sus propios nombres de campos (`student`, `records`, `name`,
`academic_year`, `score`), distintos a los de Java. Por eso hace falta el patrón Adapter.

---

## 6. El frontend

- `index.html`: las seis pestañas (Estudiantes, Asignaturas, Cursos, Matrículas, Informes y Notifications). Solo se
  ve la que tiene la clase `active`.
- `js/app.js`: un único fichero, organizado por secciones. Todo funciona igual:
  1. La función `api()` llama al backend con `fetch`.
  2. `cargarTodo()` descarga asignaturas, cursos y estudiantes y vuelve a pintar las tablas.
  3. Cada formulario tiene un `submit` que envía los datos y, si todo va bien, llama a `cargarTodo()`.
- Los campos `required`, `min` y `max` del HTML impiden enviar un formulario incompleto, y el backend
  vuelve a comprobarlo todo por seguridad.

---

## 7. Los patrones de diseño (Práctica 7)

### Singleton: `AppConfig`

**Problema:** muchas clases necesitan la dirección de MySQL o de los servicios Python. Si cada una la
escribe a mano, habrá copias distintas.

**Solución:** una única clase de configuración, con una única instancia.

```java
private static AppConfig instance;
private AppConfig() { ... }                      // nadie puede hacer new AppConfig()

public static synchronized AppConfig getInstance() {
    if (instance == null) instance = new AppConfig();   // se crea la primera vez
    return instance;                                    // después, siempre la misma
}
```

La usan `DatabaseConfig`, `PredictionClient` y `ReportServiceClient`. Lee las variables de entorno de
`docker-compose.yml`.

### Clase abstracta: `AcademicReport`

Todo informe tiene un estudiante, sus matrículas y un nombre de fichero: eso va en la clase abstracta.
Lo que cambia según el formato (`getFormat()`, `getContentType()`) son métodos abstractos que
implementan `CsvReport` y `JsonReport`.

### Factory: `ReportFactory`

Quien pide un informe solo dice el formato como texto. La factoría decide qué clase crear:

```java
return switch (format.toLowerCase()) {
    case "csv" -> new CsvReport(...);
    case "json" -> new JsonReport(...);
    default -> throw new BadRequestException("Formato no admitido");
};
```

Si mañana hay un informe PDF, en Java basta con su clase y un `case`.

### Adapter: `ReportServiceAdapter`

Es como un adaptador de enchufe. La aplicación espera un `ReportGenerator` (la interfaz), pero lo que
tenemos es `ReportServiceClient`, que habla «en Python». El adaptador implementa la interfaz y traduce
los datos por dentro:

| Java | Python |
|------|--------|
| `studentId`, `studentName` | `student: {id, name}` |
| `enrollments` | `records` |
| `subject` | `name` |
| `course` | `academic_year` |
| `grade` | `score` |

### Facade: `AcademicReportFacade`

Generar un informe requiere: buscar el estudiante, buscar sus matrículas, preparar los datos, pedir el
objeto a la factoría y llamar al adaptador. La fachada esconde todo eso tras **un solo método**:

```java
GeneratedReport informe = reportFacade.generateReport(studentId, "csv", List.of("statistics"));
```

Gracias a ella, `ReportController` tiene dos líneas y no conoce ningún detalle interno.

```
ReportController ──► AcademicReportFacade ──► StudentService / EnrollmentService
                                          ├──► ReportFactory ──► CsvReport / JsonReport
                                          └──► ReportGenerator (ReportServiceAdapter) ──► ReportServiceClient ──► Python
```

---

## 8. Los patrones de diseño (Práctica 8)

### Repository: `Repository<T, ID>`

**Problema:** los servicios deben poder leer y guardar datos sin saber cómo se hace en MySQL.

**Solución:** una interfaz genérica con las cinco operaciones CRUD y una implementación por entidad.

```java
public interface Repository<T, ID> {
    List<T> findAll();             // consultar todas
    T findById(ID id);             // consultar por id (null si no existe)
    T create(T entity);            // registrar
    T update(ID id, T entity);     // actualizar
    boolean delete(ID id);         // eliminar (false si no existía)
}
```

- `JpaRepositoryBase<T>` implementa esas operaciones una sola vez con JPA (`EntityManager`). `SubjectRepository`,
  `CourseRepository` y `EnrollmentRepository` heredan de ella y añaden sus consultas propias.
- Los estudiantes tienen **dos** repositorios con los mismos métodos: `StudentRepository` guarda en memoria y lo usan los tests;
  `JpaStudentRepository` hereda de él, guarda en MySQL y lo usa la aplicación. `StudentService` no nota la diferencia: esa es la
  ventaja del patrón.
- Los **servicios** usan los repositorios; los **controladores** nunca tocan la base de datos.

Además, ahora la web permite **editar y eliminar** estudiantes y asignaturas (antes solo cursos y matrículas).

### Strategy: algoritmos de predicción (Python)

**Problema:** queremos calcular la predicción de varias formas y poder elegir cuál.

**Solución:** cada algoritmo es una clase con el mismo método `calcular(datos)`, y un diccionario las elige por nombre.

| Estrategia | Qué usa | Fórmula |
|------------|---------|---------|
| `basica` | Solo las horas | `1,5 × horas` (máximo 10) |
| `dificultad` (predeterminada) | Lo anterior + dificultad | `base × coeficiente` (la de la P6) |
| `historial` | Lo anterior + notas previas | `0,6 × predicción por dificultad + 0,4 × media de notas` |

Si el estudiante no tiene notas, `historial` devuelve lo mismo que `dificultad`, sin errores.

```python
ESTRATEGIAS = {"basica": PrediccionBasica(), "dificultad": PrediccionPorDificultad(), "historial": PrediccionPorHistorial()}

def elegir_estrategia(nombre):          # el selector está separado de los algoritmos
    if not nombre: nombre = "dificultad"
    if nombre not in ESTRATEGIAS: raise HTTPException(400, ...)
    return ESTRATEGIAS[nombre]
```

Para añadir una estrategia nueva solo se crea su clase y se añade al diccionario. Java envía
`strategy` y las notas del estudiante (`grades`), y la respuesta indica qué estrategia se usó.

### Observer: notificaciones

**Problema:** cuando se matricula a alguien o cambia una nota, varias partes quieren enterarse, pero
`EnrollmentService` no debería depender de todas ellas.

**Solución:**

```
EnrollmentService ──publish(evento)──► AcademicEventPublisher ──► NotificationObserver  (tabla notification)
                                                              └──► ActivityLogObserver   (tabla activity_log + log)
```

- `AcademicEventObserver` es la interfaz común: `void onEvent(AcademicEvent event)`.
- `AcademicEventPublisher` guarda la lista de observadores y avisa a todos. Spring le pasa automáticamente
  todas las clases que implementan la interfaz, así que un observador nuevo no obliga a cambiar nada más.
- Eventos: `MATRICULA_REGISTRADA`, `CALIFICACION_REGISTRADA` y `CALIFICACION_MODIFICADA`.
- El evento se publica **después** de guardar. Si la operación falla (por ejemplo, una matrícula duplicada),
  se lanza una excepción antes y no se notifica nada.
- La pestaña **Notifications** muestra las notificaciones (de la más reciente a la más antigua) y el historial de actividad.

### Decorator: informes personalizados

**Problema:** el usuario quiere añadir al informe estadísticas, predicciones o un resumen, en cualquier
combinación, sin crear una clase por cada combinación.

**Solución:** un decorador *es* un `AcademicReport` y *envuelve* a otro `AcademicReport`:

```java
AcademicReport informe = reportFactory.createReport("csv", ...);   // informe básico
informe = new StatisticsDecorator(informe);                        // + estadísticas
informe = new SummaryDecorator(informe);                           // + resumen
```

El usuario los elige en la dirección: `&extras=statistics,summary`. La fachada recorre esa lista y envuelve el informe con el
decorador de cada nombre. Para añadir uno nuevo: su clase y un `case` en `AcademicReportFacade.decorate`.

Cada decorador pide al informe que envuelve sus secciones y **añade la suya**:

| Decorador | Sección | Contenido |
|-----------|---------|-----------|
| `StatisticsDecorator` | `statistics` | Matrículas, aprobadas, suspensas y nota media (solo matrículas con nota) |
| `PredictionsDecorator` | `predictions` | Predicciones del curso más reciente (estrategia predeterminada) |
| `SummaryDecorator` | `summary` | Mejor y peor asignatura y número de cursos |

El adaptador envía esas secciones a Python en el campo `extras`, y el servicio de informes las escribe
en el CSV o el JSON. Factory, Adapter y Facade siguen funcionando igual.

---

## 9. ¿Dónde está cada historia de usuario?

### Práctica 6

| Historia | Dónde |
|----------|-------|
| HU-01 Asignaturas | `Subject`, `Difficulty`, `SubjectService`, `SubjectController` |
| HU-02 Predicción por dificultad | `prediction-service/app/main.py`, `PredictionClient`, `PredictionService` |
| HU-03 Interfaz de asignaturas | Pestaña «Asignaturas» (`index.html`, `app.js`) |
| HU-04 Matrícula con horas | `StudentRequest`, `EnrollmentService.registerStudent`, casillas del formulario de estudiantes |
| HU-05 MySQL | `docker-compose.yml` (servicio `mysql` y volumen), entidades JPA, `DatabaseConfig` |

### Práctica 7

| Historia | Dónde |
|----------|-------|
| HU-01 Cursos académicos | `Course`, `CourseService`, `CourseController`, pestaña «Cursos» |
| HU-02 Matrículas y notas históricas | `Enrollment` (curso + nota), `EnrollmentService`, pestaña «Matrículas» |
| HU-03 Singleton | `AppConfig` |
| HU-04 Clase abstracta + Factory | `AcademicReport`, `CsvReport`, `JsonReport`, `ReportFactory` |
| HU-05 Microservicio + Adapter | `report-service/main.py`, `ReportGenerator`, `ReportServiceAdapter`, `ReportServiceClient` |
| HU-06 Facade | `AcademicReportFacade`, `ReportController`, pestaña «Informes» |

---

### Práctica 8

| Historia | Dónde |
|----------|-------|
| HU-01 Repository + CRUD | `Repository`, `JpaRepositoryBase` y los repositorios; botones Editar/Eliminar en Estudiantes y Asignaturas |
| HU-02 Strategy | `prediction-service/app/main.py`, `PredictionClient` (envía `strategy`), selector en el panel de predicción |
| HU-03 Observer | `AcademicEventPublisher`, `AcademicEventObserver` y sus 2 observadores, `Notification`, `ActivityLog`, `NotificationController`, pestaña «Notifications» |
| HU-04 Decorator | `ReportDecorator` y sus 3 subclases, `AcademicReportFacade`, `report-service/main.py` (`extras`), casillas en «Informes» |

---

## 10. Docker Compose

`docker-compose.yml` describe los cinco contenedores, sus puertos y cómo se conectan. Dentro de Docker,
cada servicio se llama por su nombre (`mysql`, `prediction-service`…), y esos nombres se pasan al
backend como variables de entorno que lee `AppConfig`.

```bash
docker compose up --build      # construir y arrancar todo
docker compose down            # parar (los datos se conservan)
docker compose down -v         # parar y borrar los datos
python3 scripts/seed_demo.py   # cargar datos de ejemplo
```
