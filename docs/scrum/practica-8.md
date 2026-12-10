# Práctica 8 – Planificación Scrum y diseño

> Documento de trabajo del equipo. Rellenad los nombres y mantened el tablero actualizado.

## Roles

| Rol | Integrante |
|-----|------------|
| Scrum Master | Martín |
| Equipo de desarrollo | Martín, Aldán, Paulo |

## 1. Product Backlog

| ID | Historia | Componentes | Prioridad | SP |
|----|----------|-------------|-----------|----|
| HU-01 | Acceso a datos con Repository + CRUD completo en la web | Backend, frontend | Alta | 5 |
| HU-02 | Algoritmos de predicción con Strategy | Python (predicciones), backend, frontend | Alta | 5 |
| HU-03 | Notificaciones con Observer | Backend, MySQL, frontend | Media | 5 |
| HU-04 | Informes personalizados con Decorator | Backend, Python (informes), frontend | Media | 5 |

### Dependencias

```
HU-01 (Repository) ──► HU-03 (las notificaciones se guardan con un repositorio)
HU-02 (Strategy)   ──► HU-04 (el decorador de predicciones usa la estrategia predeterminada)
```

- HU-01 conviene hacerla primero: cambia cómo acceden a los datos todos los servicios.
- HU-02 (Python) puede empezar en paralelo desde el primer día.
- HU-04 depende de HU-02 solo en el decorador de predicciones; estadísticas y resumen pueden hacerse antes.

## 2. Tareas técnicas

### HU-01 · Repository
- T-01 Interfaz genérica `Repository<T, ID>` con `findAll`, `findById`, `create`, `update` y `delete`.
- T-02 Clase base `JpaRepositoryBase<T>` que implementa el CRUD con JPA (`EntityManager`).
- T-03 Repositorios `StudentRepository`, `SubjectRepository`, `CourseRepository` y `EnrollmentRepository`
  con sus consultas propias.
- T-04 Cambiar los servicios para que usen los nuevos repositorios.
- T-05 Endpoints `PUT/DELETE /api/students/{id}` y `PUT/DELETE /api/subjects/{id}`.
- T-06 Botones «Editar» y «Eliminar» en las tablas de estudiantes y asignaturas.

### HU-02 · Strategy
- T-07 (Python) Clase abstracta `EstrategiaPrediccion` con el método `calcular(datos)`.
- T-08 (Python) `PrediccionBasica`, `PrediccionPorDificultad` y `PrediccionPorHistorial`.
- T-09 (Python) Selector `elegir_estrategia(nombre)`: por defecto `dificultad`; si no existe, error 400.
- T-10 (Java) `PredictionClient` envía `strategy` y las notas del estudiante (`grades`).
- T-11 (Java) Parámetro `?strategy=` en los endpoints de predicción; estrategia no válida → 400.
- T-12 (Web) Selector de estrategia en el panel de predicción; se muestra la estrategia usada.

### HU-03 · Observer
- T-13 `AcademicEvent` (tipo, estudiante, descripción, fecha, asignatura, curso, nota) y enum `EventType`.
- T-14 Interfaz `AcademicEventObserver` y `AcademicEventPublisher` (lista de observadores + `publish`).
- T-15 `NotificationObserver`: guarda la notificación en MySQL.
- T-16 `ActivityLogObserver`: guarda el historial de actividad y lo escribe en el log.
- T-17 Publicar eventos en `EnrollmentService` solo cuando la operación termina bien.
- T-18 `GET /api/notifications` y `GET /api/activity`, ordenados del más reciente al más antiguo.
- T-19 (Web) Pestaña «Notifications».

### HU-04 · Decorator
- T-20 Método `getExtraSections()` en `AcademicReport` (vacío en el informe básico).
- T-21 Clase abstracta `ReportDecorator` que envuelve un `AcademicReport` y delega en él.
- T-22 `StatisticsDecorator`, `PredictionsDecorator` y `SummaryDecorator`.
- T-23 La fachada aplica los decoradores elegidos; el adaptador envía las secciones en `extras`.
- T-24 (Python) El servicio de informes escribe las secciones extra en el CSV y el JSON.
- T-25 (Web) Casillas de «Información adicional» en la pestaña «Informes».

## 3. Historias técnicas añadidas por el equipo

| ID | Historia técnica | Justificación |
|----|------------------|---------------|
| HT-08 | Clase base `JpaRepositoryBase` | Evita escribir cuatro veces el mismo CRUD. |
| HT-09 | Servicio `NotificationService` | El controlador de notificaciones no debe usar repositorios directamente. |
| HT-10 | Tests de Strategy, Observer y Decorator | Comprobar los patrones sin levantar la base de datos. |

## 4. Diseño: patrones aplicados

```mermaid
classDiagram
    class Repository~T, ID~ {
        <<interface>>
        +findAll() List~T~
        +findById(ID) T
        +create(T) T
        +update(ID, T) T
        +delete(ID) boolean
    }
    class JpaRepositoryBase~T~ {
        <<abstract>>
        #EntityManager entityManager
    }
    Repository <|.. JpaRepositoryBase
    Repository <|.. StudentRepository
    StudentRepository <|-- JpaStudentRepository
    JpaRepositoryBase <|-- SubjectRepository
    JpaRepositoryBase <|-- CourseRepository
    JpaRepositoryBase <|-- EnrollmentRepository

    class AcademicEventObserver {
        <<interface>>
        +onEvent(AcademicEvent)
    }
    class AcademicEventPublisher {
        -List~AcademicEventObserver~ observers
        +subscribe(observer)
        +publish(event)
    }
    AcademicEventPublisher --> AcademicEventObserver
    AcademicEventObserver <|.. NotificationObserver
    AcademicEventObserver <|.. ActivityLogObserver
    EnrollmentService --> AcademicEventPublisher

    class AcademicReport {
        <<abstract>>
        +getExtraSections() Map
    }
    class ReportDecorator {
        <<abstract>>
        #AcademicReport report
    }
    AcademicReport <|-- CsvReport
    AcademicReport <|-- JsonReport
    AcademicReport <|-- ReportDecorator
    ReportDecorator o-- AcademicReport : envuelve
    ReportDecorator <|-- StatisticsDecorator
    ReportDecorator <|-- PredictionsDecorator
    ReportDecorator <|-- SummaryDecorator
```

```mermaid
classDiagram
    class EstrategiaPrediccion {
        <<abstract>>
        +calcular(datos) dict
    }
    EstrategiaPrediccion <|-- PrediccionBasica
    EstrategiaPrediccion <|-- PrediccionPorDificultad
    EstrategiaPrediccion <|-- PrediccionPorHistorial
    class elegir_estrategia {
        <<función selectora>>
    }
    elegir_estrategia ..> EstrategiaPrediccion : devuelve
```

| Patrón | Dónde | Problema que resuelve |
|--------|-------|-----------------------|
| Repository | `Repository` y sus implementaciones | Los servicios acceden a los datos sin saber nada de SQL ni de MySQL. |
| Strategy | `prediction-service/app/main.py` | Varias fórmulas de predicción intercambiables, elegidas por nombre. |
| Observer | `AcademicEventPublisher` y sus observadores | Quien registra una nota no depende de quién quiere enterarse. |
| Decorator | `ReportDecorator` y subclases | Añadir secciones al informe en cualquier combinación sin una clase por combinación. |

## 5. Revisión al final de la sesión (plantilla)

- **Completado:**
- **En desarrollo:**
- **Dificultades técnicas encontradas:**
- **Dependencias pendientes entre componentes:**
- **Tareas para continuar fuera del aula:**
