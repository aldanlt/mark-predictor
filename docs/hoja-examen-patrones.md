# Hoja de examen: meter código que nos dan usando un patrón

*Ingeniería del Software · mark-predictor*

En el examen nos dan un fichero (`.java` o `.py`) y hay que integrarlo en el proyecto **usando un patrón**
para que funcione. Esta hoja trae 10 ejemplos de lo que pueden darnos, con el código ya adaptado a
**nuestras clases**.

> ✅ Todo el código de esta hoja se ha probado en una copia del proyecto: compila, pasa los tests
> (`mvn test` y `pytest`) y funciona de verdad con `docker compose up --build`.
>
> 📂 **Los 10 ejemplos ya hechos están en la rama `ejemplos-examen`.** Para ver un fichero sin cambiar de rama:
> `git show ejemplos-examen:backend/src/main/java/es/uvigo/markpredictor/report/RiskDecorator.java`.
> Para ver todo lo que cambia cada ejemplo: `git diff main ejemplos-examen`.
> Para ver ficheros de otra rama en GitHub, cambia la rama en el desplegable de arriba a la izquierda.

**Índice**

0. [La receta en 6 pasos](#0-la-receta-en-6-pasos)
1. [¿Qué patrón uso?](#1-qué-patrón-uso)
2. [¿Dónde pongo el fichero que me dan?](#2-dónde-pongo-el-fichero-que-me-dan)
3. Ejemplos
   - [Ej. 1 · Strategy (Python): una forma nueva de predecir](#ej-1--strategy-python-una-forma-nueva-de-predecir)
   - [Ej. 2 · Adapter (Python): un modelo con otra interfaz](#ej-2--adapter-python-un-modelo-con-otra-interfaz)
   - [Ej. 3 · Adapter + Observer (Java): un servicio de correo](#ej-3--adapter--observer-java-un-servicio-de-correo)
   - [Ej. 4 · Observer (Java): un evento nuevo](#ej-4--observer-java-un-evento-nuevo)
   - [Ej. 5 · Decorator (Java): una sección nueva en el informe](#ej-5--decorator-java-una-sección-nueva-en-el-informe)
   - [Ej. 6 · Factory (Java + Python): un formato de informe nuevo](#ej-6--factory-java--python-un-formato-de-informe-nuevo)
   - [Ej. 7 · Repository (Java): una entidad nueva](#ej-7--repository-java-una-entidad-nueva)
   - [Ej. 8 · Singleton (Java y Python): una clase de reglas](#ej-8--singleton-java-y-python-una-clase-de-reglas)
   - [Ej. 9 · Facade (Java): varias operaciones en una](#ej-9--facade-java-varias-operaciones-en-una)
   - [Ej. 10 · Proxy (Java): por si piden un patrón que no tenemos](#ej-10--proxy-java-por-si-piden-un-patrón-que-no-tenemos)
4. [Trampas que hacen que «no funcione»](#4-trampas-que-hacen-que-no-funcione)
5. [De Python a Java (y al revés) en un minuto](#5-de-python-a-java-y-al-revés-en-un-minuto)
6. [Cómo probar](#6-cómo-probar)
7. [Checklist antes de entregar](#7-checklist-antes-de-entregar)

---

## 0. La receta en 6 pasos

1. **Leer el fichero**: ¿qué hace? ¿cómo se llaman sus métodos? ¿qué reciben y qué devuelven?
2. **Elegir el patrón** con la tabla del apartado 1.
3. **Copiar el fichero** al sitio correcto (apartado 2). **La clase que nos dan no se toca**: como mucho,
   se le añade la línea `package` (Java) o anotaciones de JPA (`@Entity`).
4. **Crear la clase «pegamento»** que conecta lo que nos dan con lo que ya existe (el adaptador,
   la estrategia, el decorador, el observador…).
5. **Conectarla** con el proyecto: `@Component`, el diccionario `ESTRATEGIAS`, un `case` en la factoría,
   un `if` en la fachada… y el frontend si hace falta.
6. **Probar**: un test pequeño + `docker compose up --build` + `curl`.

---

## 1. ¿Qué patrón uso?

| Si el código que nos dan… | Patrón | Dónde se engancha | Ejemplo |
|---|---|---|---|
| Es **otra forma de calcular la predicción** | **Strategy** | `prediction-service/main.py` → `ESTRATEGIAS` | Ej. 1 |
| Hace lo que necesitamos pero con **otros nombres, otros parámetros u otra escala** | **Adapter** | Una clase que implementa *nuestra* interfaz y por dentro llama a la suya | Ej. 2 y 3 |
| Tiene que **ejecutarse cuando pasa algo** (nota registrada, matrícula…) | **Observer** | `implements AcademicEventObserver` + `@Component` | Ej. 3 y 4 |
| **Añade información extra al informe** | **Decorator** | `extends ReportDecorator` + `if` en `AcademicReportFacade` | Ej. 5 |
| Es **un formato o tipo nuevo** que se elige por su nombre (`"html"`, `"xml"`…) | **Factory** + clase abstracta | `extends AcademicReport` + `case` en `ReportFactory` | Ej. 6 |
| Es **una entidad nueva** que hay que guardar en MySQL | **Repository** | `extends JpaRepositoryBase<T>` | Ej. 7 |
| Es **configuración o reglas** que deben ser únicas en toda la app | **Singleton** | Constructor privado + `getInstance()` | Ej. 8 |
| Son **varios pasos que se quieren ejecutar con una sola llamada** | **Facade** | Un `@Service` con un único método público | Ej. 9 |
| Hay que **hacer algo antes o después** de llamar a algo que ya existe (medir, registrar, cachear), sin cambiarlo | **Proxy** | Misma interfaz + `@Primary` | Ej. 10 |

> 💡 **Pista:** si el enunciado no dice qué patrón usar y la clase que nos dan tiene una interfaz distinta
> a la nuestra, la respuesta casi siempre es **Adapter**. Es el patrón que sirve justo para
> «meter una clase que ya está hecha y no podemos cambiar».

### Las interfaces del proyecto a las que nos podemos enganchar

| Interfaz / clase base | Método(s) que hay que escribir | Quién la usa |
|---|---|---|
| `EstrategiaPrediccion` (Python) | `calcular(self, datos) -> dict` con `base`, `coefficient`, `score` | `predecir()` en `prediction-service/main.py` |
| `AcademicEventObserver` | `void onEvent(AcademicEvent event)` | `AcademicEventPublisher` |
| `ReportDecorator` | `getSectionName()` y `buildSection()` | `AcademicReportFacade` |
| `AcademicReport` | `getFormat()` y `getContentType()` | `ReportFactory` |
| `ReportGenerator` | `String generate(AcademicReport report)` | `AcademicReportFacade` |
| `Repository<T, ID>` / `JpaRepositoryBase<T>` | Nada: el CRUD se hereda | Los servicios |

---

## 2. ¿Dónde pongo el fichero que me dan?

### Si es Java

- Carpeta: `backend/src/main/java/es/uvigo/markpredictor/<paquete>/`
- Para código «de fuera» que no es nuestro, mejor un paquete nuevo: `external/`.
- **Primera línea del fichero**: el `package` que corresponde a la carpeta. Si no lo trae, se añade:

```java
package es.uvigo.markpredictor.external;
```

- Si usa `List`, `Map`… y no trae los `import`, hay que añadirlos (`import java.util.List;`).
- El nombre del fichero tiene que ser **igual** que el de la clase pública (`ServicioCorreo.java`).

### Si es Python

- Se guarda **junto a `main.py`** del microservicio que toque (`prediction-service/` o `report-service/`).
- En `main.py` se importa: `from modelo_externo import ModeloRegresion`.
- ⚠️ **MUY IMPORTANTE:** los dos `Dockerfile` de Python solo copian `main.py`. Si no se cambia, el
  contenedor no tendrá el fichero nuevo y fallará con `ModuleNotFoundError`:

```dockerfile
# prediction-service/Dockerfile y report-service/Dockerfile
COPY *.py .
```

(sustituye a la línea `COPY main.py .`)

- Si el fichero usa librerías nuevas (`numpy`, `scikit-learn`…), hay que añadirlas a `requirements.txt`.
- El fichero nuevo **no debe importar `main.py`** (sería una importación circular). No le hace falta:
  puede usar `datos.student.name`, `datos.records`… sin importar las clases.

### Si nos dan un `.py` para algo que está en Java (o al revés)

Dos opciones: **traducirlo** (apartado 5; suelen ser 10 o 20 líneas) o meterlo en el microservicio
Python que corresponda. Por ejemplo, un cálculo para el informe en `.py` se puede traducir a Java
dentro de un decorador (Ej. 5).

---

## Ej. 1 · Strategy (Python): una forma nueva de predecir

**Nos dan:**

```python
def prediccion_por_asistencia(asistencia, nota_previa):
    """Nota esperada (0-100): 70 % asistencia y 30 % nota previa."""
    return asistencia * 0.7 + nota_previa * 10 * 0.3
```

**Patrón:** Strategy, porque es otra forma de calcular la predicción. Se añade una estrategia sin tocar las demás.

**1. `prediction-service/main.py`**: se pega la función y se crea la estrategia (justo antes del bloque
«Selector de estrategias»):

```python
def prediccion_por_asistencia(asistencia, nota_previa):
    """Nota esperada (0-100): 70 % asistencia y 30 % nota previa."""
    return asistencia * 0.7 + nota_previa * 10 * 0.3


class PrediccionPorAsistencia(EstrategiaPrediccion):
    """Estrategia 4: usa la función que nos han dado."""

    def calcular(self, datos):
        base = round(prediccion_por_asistencia(datos.attendance, datos.previous_grade), 2)
        return {"base": base, "coefficient": 1.0, "score": limitar(base)}
```

**2. Mismo fichero**: se registra en el selector:

```python
ESTRATEGIAS = {
    "basica": PrediccionBasica(),
    "dificultad": PrediccionPorDificultad(),
    "historial": PrediccionPorHistorial(),
    "asistencia": PrediccionPorAsistencia(),
}
```

**3. `frontend/js/app.js`**: para que salga en el desplegable:

```js
const ESTRATEGIAS = { basica: 'Básica (solo horas)', dificultad: 'Ajustada por dificultad', historial: 'Historial académico',
    asistencia: 'Por asistencia' };
```

**4. (Opcional) `client/PredictionClient.java`**: actualizar el mensaje de error con el nombre nuevo.

**5. Test** en `prediction-service/tests/test_main.py`:

```python
def test_estrategia_por_asistencia():
    datos = {"study_hours": 8, "attendance": 80, "previous_grade": 6, "strategy": "asistencia"}
    assert client.post("/predict", json=datos).json()["score"] == 74   # 80*0.7 + 60*0.3
```

**Qué hay dentro de `datos`** (`DatosPrediccion`):

| Campo | Qué es |
|---|---|
| `datos.study_hours` | Horas de estudio |
| `datos.attendance` | Asistencia (0-100) |
| `datos.previous_grade` | Nota previa (0-10) |
| `datos.difficulty` | `"FACIL"`, `"MEDIA"`, `"DIFICIL"` o `None` |
| `datos.grades` | Lista con las notas anteriores (0-10) |

⚠️ `calcular` **siempre** tiene que devolver un diccionario con `base`, `coefficient` y `score` (escala 0-100):
Java lo lee en `PredictionResult`. Si falta uno, en Java aparece como `0` sin dar error.

🗣️ **Para explicarlo:** «Todas las estrategias cumplen el contrato `EstrategiaPrediccion`. Para añadir una
nueva solo se crea su clase y se registra en `ESTRATEGIAS`; ni las otras estrategias ni Java cambian».

---

## Ej. 2 · Adapter (Python): un modelo con otra interfaz

**Nos dan** el fichero `modelo_externo.py`:

```python
class ModeloRegresion:
    """Modelo de predicción de otra empresa. NO se puede modificar."""

    def __init__(self):
        self.pesos = [0.15, 0.03, 0.4]   # horas, asistencia, nota previa

    def predict(self, x):
        """x = [horas, asistencia, nota_previa]. Devuelve la nota esperada SOBRE 10."""
        nota = 0
        for peso, valor in zip(self.pesos, x):
            nota += peso * valor
        return min(nota, 10.0)
```

**Patrón:** Adapter. Hace lo que queremos, pero no encaja: el método se llama `predict` y no `calcular`,
recibe una lista y no `DatosPrediccion`, y devuelve un número sobre 10 en lugar de un diccionario sobre 100.

**1.** Guardar el fichero **tal cual** en `prediction-service/modelo_externo.py`.

**2. `prediction-service/Dockerfile`**: `COPY main.py .` → `COPY *.py .`

**3. `prediction-service/main.py`**: importar arriba, junto a los otros `import`:

```python
from modelo_externo import ModeloRegresion   # el fichero que nos dan
```

y crear el adaptador:

```python
class AdaptadorModeloRegresion(EstrategiaPrediccion):
    """PATRÓN ADAPTER: ModeloRegresion tiene otra interfaz (predict, lista, nota sobre 10).
    El adaptador la convierte en una estrategia más (calcular, DatosPrediccion, dict sobre 100)."""

    def __init__(self):
        self.modelo = ModeloRegresion()   # la clase adaptada, sin tocarla

    def calcular(self, datos):
        x = [datos.study_hours, datos.attendance, datos.previous_grade]   # 1. traducir la entrada
        nota_sobre_10 = self.modelo.predict(x)                            # 2. llamar a la clase dada
        base = round(nota_sobre_10 * 10, 2)                               # 3. traducir la salida (0-10 -> 0-100)
        return {"base": base, "coefficient": 1.0, "score": limitar(base)}
```

**4.** Registrarlo: `"modelo": AdaptadorModeloRegresion(),` en `ESTRATEGIAS`.

**5. `frontend/js/app.js`**: `modelo: 'Modelo externo'` en `ESTRATEGIAS`.

**6. Test:**

```python
def test_adaptador_modelo_regresion():
    datos = {**DATOS, "strategy": "modelo"}
    respuesta = client.post("/predict", json=datos).json()
    assert respuesta["score"] == 82   # (8*0.15 + 100*0.03 + 10*0.4) = 8.2 sobre 10 -> 82
    assert respuesta["strategy"] == "modelo"
```

**Probar:** `curl "http://localhost:8080/api/students/1/prediction?strategy=modelo"`

🗣️ **Para explicarlo:** «La clase adaptada (`ModeloRegresion`) no se modifica. El adaptador implementa la
interfaz que espera nuestro sistema (`EstrategiaPrediccion`), traduce los datos de entrada, llama a la clase
adaptada y traduce el resultado. Para el resto del sistema es una estrategia más».

---

## Ej. 3 · Adapter + Observer (Java): un servicio de correo

**Nos dan** `ServicioCorreo.java`:

```java
/** Servicio de correo que nos dan hecho. Simula el envío escribiendo en la consola. */
public class ServicioCorreo {

    /** Devuelve true si el correo se ha "enviado". */
    public boolean enviarCorreo(String destinatario, String asunto, String cuerpo) {
        System.out.println("CORREO para " + destinatario + " | " + asunto + " | " + cuerpo);
        return true;
    }
}
```

Enunciado típico: *«Cuando se registre un suspenso, envía un correo a tutoría»*.

**Patrón:** Observer (reacciona a un evento) + Adapter (nuestro publicador llama a `onEvent(evento)`, pero la
clase dada solo sabe `enviarCorreo(destinatario, asunto, cuerpo)`).

**1.** Copiar el fichero a `backend/src/main/java/es/uvigo/markpredictor/external/ServicioCorreo.java` y
añadirle como primera línea `package es.uvigo.markpredictor.external;`

**2. Nuevo `event/CorreoObserver.java`:**

```java
package es.uvigo.markpredictor.event;

import es.uvigo.markpredictor.external.ServicioCorreo;
import es.uvigo.markpredictor.model.EventType;
import org.springframework.stereotype.Component;

/**
 * PATRÓN ADAPTER + OBSERVER.
 * El publicador solo sabe llamar a onEvent(AcademicEvent); ServicioCorreo solo sabe
 * enviarCorreo(destinatario, asunto, cuerpo). Esta clase traduce una cosa a la otra.
 * Con @Component, Spring la añade sola a la lista de observadores de AcademicEventPublisher.
 */
@Component
public class CorreoObserver implements AcademicEventObserver {

    private final ServicioCorreo servicioCorreo;   // la clase adaptada (no se modifica)

    /** El que usa Spring. */
    public CorreoObserver() {
        this(new ServicioCorreo());
    }

    /** El que usan los tests, para pasar un ServicioCorreo falso. */
    CorreoObserver(ServicioCorreo servicioCorreo) {
        this.servicioCorreo = servicioCorreo;
    }

    @Override
    public void onEvent(AcademicEvent event) {
        // Solo interesa avisar cuando se registra un suspenso
        if (event.type() != EventType.CALIFICACION_REGISTRADA || event.grade() == null || event.grade() >= 5) {
            return;
        }
        String asunto = "Suspenso de " + event.studentName();
        String cuerpo = event.subject() + " (" + event.course() + "): " + event.grade();
        servicioCorreo.enviarCorreo("tutoria@uvigo.es", asunto, cuerpo);
    }
}
```

**3. Nada más.** No hay que tocar `AcademicEventPublisher`: su constructor recibe
`List<AcademicEventObserver>` y Spring le pasa **todas** las clases `@Component` que implementan la interfaz.

**4. Test** `src/test/java/es/uvigo/markpredictor/event/CorreoObserverTest.java`:

```java
package es.uvigo.markpredictor.event;

import es.uvigo.markpredictor.external.ServicioCorreo;
import es.uvigo.markpredictor.model.EventType;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CorreoObserverTest {

    /** Servicio de correo falso: en vez de enviar, guarda el asunto. */
    static class FakeCorreo extends ServicioCorreo {
        String asunto;

        @Override
        public boolean enviarCorreo(String destinatario, String asunto, String cuerpo) {
            this.asunto = asunto;
            return true;
        }
    }

    private AcademicEvent nota(double grade) {
        return new AcademicEvent(EventType.CALIFICACION_REGISTRADA, 1L, "Ana", "Nota", "Algoritmos",
                "2025/2026", grade, LocalDateTime.now());
    }

    @Test
    void avisaCuandoHayUnSuspenso() {
        FakeCorreo correo = new FakeCorreo();
        new CorreoObserver(correo).onEvent(nota(3.5));
        assertEquals("Suspenso de Ana", correo.asunto);
    }

    @Test
    void noAvisaSiAprueba() {
        FakeCorreo correo = new FakeCorreo();
        new CorreoObserver(correo).onEvent(nota(7));
        assertNull(correo.asunto);
    }
}
```

**Probar:** poner una nota menor que 5 a una matrícula **que todavía no tenía nota** (si ya tenía, el evento
es `CALIFICACION_MODIFICADA` y este observador lo ignora) y mirar el log:

```bash
curl -X PUT http://localhost:8080/api/enrollments/1 -H "Content-Type: application/json" -d '{"studyHours":6,"grade":3.5}'
```

```bash
docker compose logs backend | grep CORREO
```

**Qué trae cada evento** (`AcademicEvent`): `type()`, `studentId()`, `studentName()`, `description()`,
`subject()`, `course()`, `grade()`, `date()`.

⚠️ **Un observador NO puede inyectar `EnrollmentService`, `StudentService` ni `PredictionService`.**
`EnrollmentService` necesita al publicador, el publicador necesita a los observadores y el observador
necesitaría a `EnrollmentService`: es un ciclo y la aplicación no arranca. Si el observador necesita datos,
puede usar los del evento o inyectar un **repositorio** (`StudentRepository`…), como hace `ActivityLogObserver`.

🗣️ **Para explicarlo:** «El publicador no sabe qué observadores hay. Para añadir uno nuevo solo se crea la
clase con `@Component` y no se toca nada más. Además, el observador hace de adaptador entre nuestra interfaz
`AcademicEventObserver` y la clase `ServicioCorreo`, que no se ha modificado».

---

## Ej. 4 · Observer (Java): un evento nuevo

Enunciado típico: *«Que también se notifique cuando se elimina una matrícula»*.

**1. `model/EventType.java`:**

```java
public enum EventType {
    MATRICULA_REGISTRADA,
    CALIFICACION_REGISTRADA,
    CALIFICACION_MODIFICADA,
    MATRICULA_ELIMINADA
}
```

**2. `service/EnrollmentService.java`**: publicar el evento **después** de que la operación salga bien:

```java
public void delete(Long id) {
    Enrollment enrollment = findById(id);
    enrollment.getStudent().getEnrollments().remove(enrollment);
    enrollmentRepository.deleteById(id);
    publish(EventType.MATRICULA_ELIMINADA, enrollment, "Matrícula eliminada en "
            + enrollment.getSubject().getName() + " (" + enrollment.getCourse().getName() + ")");
}
```

**3. `frontend/js/app.js`**: el texto que sale en la tabla:

```js
const EVENTOS = {
    MATRICULA_REGISTRADA: 'Nueva matrícula',
    CALIFICACION_REGISTRADA: 'Nota registrada',
    CALIFICACION_MODIFICADA: 'Nota modificada',
    MATRICULA_ELIMINADA: 'Matrícula eliminada',
};
```

**4. Borrar la base de datos**: `docker compose down -v` y después `docker compose up --build`.

⚠️ **¿Por qué hay que borrarla?** Hibernate guarda los enum en MySQL como una columna
`enum('CALIFICACION_MODIFICADA','CALIFICACION_REGISTRADA',…)`, y `ddl-auto=update` **no** la modifica
después. Si no se borra, al guardar el valor nuevo MySQL da el error
`Data truncated for column 'type'` y la operación falla. Pasa lo mismo al añadir un valor a `Difficulty`.

✅ `NotificationObserver` y `ActivityLogObserver` registran el evento nuevo sin cambiar nada: es la ventaja del Observer.

---

## Ej. 5 · Decorator (Java): una sección nueva en el informe

**Nos dan** `CalculadoraRiesgo.java`:

```java
package es.uvigo.markpredictor.external;

import java.util.List;

/** Clase que nos dan hecha: calcula el riesgo de abandono de un estudiante. */
public class CalculadoraRiesgo {

    /**
     * @param notas       calificaciones (0-10) del estudiante
     * @param horasMedias horas de estudio medias por asignatura
     * @return "ALTO", "MEDIO", "BAJO" o "SIN DATOS"
     */
    public String calcular(List<Double> notas, double horasMedias) {
        if (notas.isEmpty()) {
            return "SIN DATOS";
        }
        double suma = 0;
        int suspensos = 0;
        for (double nota : notas) {
            suma += nota;
            if (nota < 5) {
                suspensos++;
            }
        }
        double media = suma / notas.size();
        if (media < 5 || suspensos >= 2) {
            return "ALTO";
        }
        if (media < 6.5 || horasMedias < 4) {
            return "MEDIO";
        }
        return "BAJO";
    }
}
```

Enunciado típico: *«Añade al informe el riesgo de abandono, de forma opcional»*.

**Patrón:** Decorator, porque añade información **opcional** al informe y se puede combinar con
estadísticas, predicciones y resumen.

**1.** Guardarlo en `external/CalculadoraRiesgo.java` (con su `package`).

**2. Nuevo `report/RiskDecorator.java`:**

```java
package es.uvigo.markpredictor.report;

import es.uvigo.markpredictor.external.CalculadoraRiesgo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Decorador 4: riesgo de abandono, calculado con la clase CalculadoraRiesgo que nos dan. */
public class RiskDecorator extends ReportDecorator {

    private final CalculadoraRiesgo calculadora = new CalculadoraRiesgo();

    public RiskDecorator(AcademicReport report) {
        super(report);
    }

    @Override
    protected String getSectionName() {
        return "risk";
    }

    @Override
    protected Object buildSection() {
        // 1. Preparar los datos como los pide la clase dada
        List<Double> notas = new ArrayList<>();
        double horas = 0;
        for (EnrollmentRecord e : getEnrollments()) {
            horas += e.studyHours();
            if (e.grade() != null) {
                notas.add(e.grade());
            }
        }
        double horasMedias = getEnrollments().isEmpty() ? 0 : horas / getEnrollments().size();

        // 2. Llamar a la clase dada y 3. devolver la sección
        Map<String, Object> riesgo = new LinkedHashMap<>();
        riesgo.put("risk_level", calculadora.calcular(notas, horasMedias));
        riesgo.put("graded_enrollments", notas.size());
        riesgo.put("average_study_hours", Math.round(horasMedias * 100) / 100.0);
        return riesgo;
    }
}
```

`buildSection()` puede devolver un `Map` (sale como pares clave-valor) o una `List<Map>` (sale como tabla).
Con eso, el microservicio de informes ya sabe pintarlo en CSV y en JSON.

**3. `report/AcademicReportFacade.java`**: parámetro nuevo + un `if` más:

```java
public GeneratedReport generateReport(Long studentId, String format) {
    return generateReport(studentId, format, false, false, false, false);   // ← un false más
}

public GeneratedReport generateReport(Long studentId, String format,
                                      boolean statistics, boolean predictions, boolean summary,
                                      boolean risk) {
    // ... igual que antes ...
    if (summary) {
        report = new SummaryDecorator(report);
    }
    if (risk) {
        report = new RiskDecorator(report);
    }
    // ... igual que antes ...
}
```

**4. `controller/ReportController.java`:**

```java
public ResponseEntity<String> download(@PathVariable Long studentId,
                                       @RequestParam(required = false) String format,
                                       @RequestParam(defaultValue = "false") boolean statistics,
                                       @RequestParam(defaultValue = "false") boolean predictions,
                                       @RequestParam(defaultValue = "false") boolean summary,
                                       @RequestParam(defaultValue = "false") boolean risk) {
    GeneratedReport report = reportFacade.generateReport(studentId, format, statistics, predictions,
            summary, risk);
```

**5. `frontend/index.html`**: una casilla más en «Información adicional»:

```html
<label class="inline"><input type="checkbox" name="risk"> Riesgo de abandono</label>
```

**6. `frontend/js/app.js`**: enviarla en el formulario de informes:

```js
const opciones = `&statistics=${form.elements.statistics.checked}`
    + `&predictions=${form.elements.predictions.checked}`
    + `&summary=${form.elements.summary.checked}`
    + `&risk=${form.elements.risk.checked}`;
```

**7. (Opcional) `report-service/main.py`**: título bonito para el CSV (si no, sale «risk»):

```python
TITULOS = {
    "statistics": "Estadísticas académicas",
    "predictions": "Predicciones (curso más reciente)",
    "summary": "Resumen de rendimiento",
    "risk": "Riesgo de abandono",
}
```

**8. Test** `src/test/java/es/uvigo/markpredictor/report/RiskDecoratorTest.java`:

```java
package es.uvigo.markpredictor.report;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RiskDecoratorTest {

    @Test
    @SuppressWarnings("unchecked")
    void calculaElRiesgoConLaClaseDada() {
        AcademicReport basico = new CsvReport(1L, "Ana", List.of(
                new EnrollmentRecord("Algoritmos", "2024/2025", 3, 3.5),
                new EnrollmentRecord("Algoritmos", "2025/2026", 6, 6.2),
                new EnrollmentRecord("Ingeniería del Software", "2025/2026", 5, null)));

        AcademicReport informe = new RiskDecorator(new StatisticsDecorator(basico));
        Map<String, Object> riesgo = (Map<String, Object>) informe.getExtraSections().get("risk");

        assertEquals("ALTO", riesgo.get("risk_level"));          // media 4.85 < 5
        assertEquals(2, riesgo.get("graded_enrollments"));
        assertEquals(4.67, riesgo.get("average_study_hours"));   // (3 + 6 + 5) / 3
        assertEquals(List.of("statistics", "risk"), List.copyOf(informe.getExtraSections().keySet()));
    }
}
```

**Probar:** `curl "http://localhost:8080/api/reports/students/1?format=json&statistics=true&risk=true"`

🗣️ **Para explicarlo:** «Un decorador **es** un `AcademicReport` y además **envuelve** a otro. Devuelve las
secciones del informe envuelto más la suya, así que se pueden encadenar:
`new RiskDecorator(new StatisticsDecorator(informe))`. Se añade funcionalidad sin modificar `CsvReport` ni `JsonReport`».

---

## Ej. 6 · Factory (Java + Python): un formato de informe nuevo

**Nos dan** `informe_html.py`:

```python
from html import escape


def generar_html(datos):
    """Devuelve el informe como una página HTML con una tabla."""
    filas = ""
    for r in sorted(datos.records, key=lambda r: r.academic_year):
        nota = "-" if r.score is None else r.score
        filas += (f"<tr><td>{escape(r.academic_year)}</td><td>{escape(r.name)}</td>"
                  f"<td>{r.study_hours}</td><td>{nota}</td></tr>\n")
    nombre = escape(datos.student.name)
    return f"""<!DOCTYPE html>
<html><head><meta charset="utf-8"><title>Informe de {nombre}</title></head>
<body>
<h1>Informe de {nombre}</h1>
<table border="1">
<tr><th>Curso</th><th>Asignatura</th><th>Horas</th><th>Nota</th></tr>
{filas}</table>
</body></html>
"""
```

**Patrón:** Factory + clase abstracta, porque es un formato nuevo que se elige por su nombre (`"html"`).

**Python**

**1.** Guardarlo en `report-service/informe_html.py` y cambiar `report-service/Dockerfile` a `COPY *.py .`

**2. `report-service/main.py`**: importarlo y añadir el `if`:

```python
from informe_html import generar_html   # el fichero que nos dan
```

```python
@app.post("/reports/{formato}")
def generar_informe(formato: str, datos: DatosInforme):
    if formato == "csv":
        return Response(generar_csv(datos), media_type="text/csv; charset=utf-8")
    if formato == "json":
        return Response(generar_json(datos), media_type="application/json; charset=utf-8")
    if formato == "html":
        return Response(generar_html(datos), media_type="text/html; charset=utf-8")
    raise HTTPException(status_code=400, detail="Formato no admitido: usa csv, json o html")
```

> Si la función que nos dan recibe otros parámetros (por ejemplo `generar_html(nombre, filas)`), se adapta
> **en la llamada**, sin tocar la función: `generar_html(datos.student.name, datos.records)`.

**Java**

**3. Nuevo `report/HtmlReport.java`:**

```java
package es.uvigo.markpredictor.report;

import java.util.List;

public class HtmlReport extends AcademicReport {

    public HtmlReport(Long studentId, String studentName, List<EnrollmentRecord> enrollments) {
        super(studentId, studentName, enrollments);
    }

    @Override
    public String getFormat() {
        return "html";
    }

    @Override
    public String getContentType() {
        return "text/html; charset=UTF-8";
    }
}
```

**4. `report/ReportFactory.java`**: un `case` más:

```java
case "html":
    return new HtmlReport(studentId, studentName, enrollments);
default:
    throw new BadRequestException("Formato '" + format + "' no admitido. Usa csv, json o html");
```

**5. `frontend/index.html`**: en «Formato»:

```html
<label class="inline"><input type="radio" name="format" value="html"> HTML</label>
```

**6. Tests:**

```java
// ReportFactoryTest.java
@Test
void creaUnInformeHtml() {
    AcademicReport report = factory.createReport("html", 1L, "Ana", enrollments);
    assertInstanceOf(HtmlReport.class, report);
    assertEquals("informe_estudiante_1.html", report.getFileName());
}
```

```python
# report-service/tests/test_main.py
def test_html():
    respuesta = client.post("/reports/html", json=DATOS)
    assert respuesta.status_code == 200
    assert "text/html" in respuesta.headers["content-type"]
    assert "<h1>Informe de Ana</h1>" in respuesta.text
```

✅ La fachada, el adaptador, el controlador y los decoradores **no cambian**.

🗣️ **Para explicarlo:** «Quien pide un informe solo pasa el texto `"html"`; la factoría decide qué subclase
crear. Para un formato nuevo basta con una subclase de `AcademicReport` y un `case`».

---

## Ej. 7 · Repository (Java): una entidad nueva

**Nos dan** `Profesor.java` (una clase normal con atributos, *getters* y *setters*). Enunciado típico:
*«Guarda profesores en la base de datos usando el patrón Repository»*.

**1. `model/Profesor.java`**: se le añaden **solo** las anotaciones de JPA:

```java
package es.uvigo.markpredictor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Clase que nos dan; solo se le añaden las anotaciones de JPA. */
@Entity
public class Profesor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @Column(unique = true)
    private String email;

    private String departamento;

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
}
```

⚠️ Si la clase que nos dan tiene un constructor con parámetros, hay que añadirle también uno vacío
(`public Profesor() { }`): JPA lo necesita para leer de la base de datos.

**2. Nuevo `repository/ProfesorRepository.java`**: el CRUD se hereda, solo se añaden las consultas propias:

```java
package es.uvigo.markpredictor.repository;

import es.uvigo.markpredictor.model.Profesor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Repositorio de profesores: el CRUD lo hereda de JpaRepositoryBase. */
@Component
public class ProfesorRepository extends JpaRepositoryBase<Profesor> {

    public ProfesorRepository() {
        super(Profesor.class);
    }

    /** En JPQL se usa el nombre de la CLASE (Profesor) y de sus ATRIBUTOS (email), no los de la tabla. */
    public Optional<Profesor> findByEmail(String email) {
        return entityManager.createQuery("SELECT p FROM Profesor p WHERE p.email = :email", Profesor.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst();
    }
}
```

⚠️ En este proyecto **Spring no crea las consultas a partir del nombre del método** (no usamos
`JpaRepository` de Spring Data, sino nuestro `JpaRepositoryBase`). Cada consulta nueva se escribe con su JPQL.

**3. Nuevo `service/ProfesorService.java`:**

```java
package es.uvigo.markpredictor.service;

import es.uvigo.markpredictor.exception.BadRequestException;
import es.uvigo.markpredictor.exception.ConflictException;
import es.uvigo.markpredictor.exception.NotFoundException;
import es.uvigo.markpredictor.model.Profesor;
import es.uvigo.markpredictor.repository.ProfesorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfesorService {

    private final ProfesorRepository profesorRepository;

    public ProfesorService(ProfesorRepository profesorRepository) {
        this.profesorRepository = profesorRepository;
    }

    public List<Profesor> findAll() {
        return profesorRepository.findAll();
    }

    public Profesor findById(Long id) {
        return profesorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe el profesor " + id));
    }

    public Profesor create(Profesor profesor) {
        if (profesor.getNombre() == null || profesor.getNombre().isBlank()) {
            throw new BadRequestException("El nombre del profesor es obligatorio");
        }
        if (profesor.getEmail() == null || !profesor.getEmail().contains("@")) {
            throw new BadRequestException("El email no es válido");
        }
        if (profesorRepository.findByEmail(profesor.getEmail()).isPresent()) {
            throw new ConflictException("Ya existe un profesor con el email " + profesor.getEmail());
        }
        return profesorRepository.save(profesor);
    }

    public void delete(Long id) {
        findById(id);   // 404 si no existe
        profesorRepository.deleteById(id);
    }
}
```

**4. Nuevo `controller/ProfesorController.java`:**

```java
package es.uvigo.markpredictor.controller;

import es.uvigo.markpredictor.model.Profesor;
import es.uvigo.markpredictor.service.ProfesorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/profesores")
public class ProfesorController {

    private final ProfesorService profesorService;

    public ProfesorController(ProfesorService profesorService) {
        this.profesorService = profesorService;
    }

    @GetMapping
    public List<Profesor> findAll() {
        return profesorService.findAll();
    }

    @GetMapping("/{id}")
    public Profesor findById(@PathVariable Long id) {
        return profesorService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Profesor create(@RequestBody Profesor profesor) {
        return profesorService.create(profesor);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        profesorService.delete(id);
    }
}
```

**Probar** (la tabla la crea Hibernate solo al arrancar, no hace falta `down -v` para una entidad nueva):

```bash
curl -X POST http://localhost:8080/api/profesores -H "Content-Type: application/json" -d '{"nombre":"Marta","email":"marta@uvigo.es","departamento":"Informática"}'
```

```bash
curl http://localhost:8080/api/profesores
```

🗣️ **Para explicarlo:** «El servicio solo usa los métodos del contrato `Repository` (`save`, `findById`,
`findAll`, `update`, `deleteById`) y no sabe nada de SQL. `JpaRepositoryBase` tiene el CRUD una sola vez y
cada repositorio concreto solo indica su entidad».

---

## Ej. 8 · Singleton (Java y Python): una clase de reglas

**Nos dan** `ReglasAcademicas.java`, que todavía **no** es Singleton:

```java
public class ReglasAcademicas {

    private final double notaAprobado = 5.0;
    private final int maxAsignaturasPorCurso = 6;

    public ReglasAcademicas() {
    }

    public double getNotaAprobado() { return notaAprobado; }
    public int getMaxAsignaturasPorCurso() { return maxAsignaturasPorCurso; }
}
```

Enunciado típico: *«Conviértela en Singleton y úsala para aprobar y para limitar las asignaturas por curso»*.

**1. `config/ReglasAcademicas.java`**: los 3 cambios del Singleton (igual que `AppConfig`):

```java
package es.uvigo.markpredictor.config;

/**
 * PATRÓN SINGLETON: las reglas académicas son únicas para toda la aplicación.
 * - Atributo static con la única instancia.
 * - Constructor PRIVADO: nadie puede hacer "new ReglasAcademicas()".
 * - getInstance(): la crea la primera vez y después devuelve siempre la misma.
 */
public class ReglasAcademicas {

    private static ReglasAcademicas instance;            // ← 1. la única instancia

    private final double notaAprobado = 5.0;
    private final int maxAsignaturasPorCurso = 6;

    private ReglasAcademicas() {                         // ← 2. constructor privado
    }

    public static synchronized ReglasAcademicas getInstance() {   // ← 3. punto de acceso
        if (instance == null) {
            instance = new ReglasAcademicas();
        }
        return instance;
    }

    public double getNotaAprobado() {
        return notaAprobado;
    }

    public int getMaxAsignaturasPorCurso() {
        return maxAsignaturasPorCurso;
    }
}
```

**2. Usarla en `report/StatisticsDecorator.java`** (añadir `import es.uvigo.markpredictor.config.ReglasAcademicas;`):

```java
if (e.grade() >= ReglasAcademicas.getInstance().getNotaAprobado()) {
```

**3. Usarla en `EnrollmentService.enroll()`**: primero la consulta en `repository/EnrollmentRepository.java`:

```java
/** ¿Cuántas asignaturas tiene el estudiante en ese curso? */
public long countByStudentAndCourse(Long studentId, Long courseId) {
    return count("SELECT COUNT(e) FROM Enrollment e WHERE e.student.id = :a AND e.course.id = :b",
            studentId, courseId);
}
```

y en `service/EnrollmentService.java`, después de la comprobación de matrícula repetida:

```java
int maximo = ReglasAcademicas.getInstance().getMaxAsignaturasPorCurso();
if (enrollmentRepository.countByStudentAndCourse(student.getId(), courseId) >= maximo) {
    throw new BadRequestException("No se puede tener más de " + maximo + " asignaturas en un curso");
}
```

**4. Test** (igual que `AppConfigTest`):

```java
package es.uvigo.markpredictor.config;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReglasAcademicasTest {

    @Test
    void siempreDevuelveLaMismaInstancia() {
        assertSame(ReglasAcademicas.getInstance(), ReglasAcademicas.getInstance());
    }

    @Test
    void elConstructorEsPrivado() throws NoSuchMethodException {
        int modifiers = ReglasAcademicas.class.getDeclaredConstructor().getModifiers();
        assertTrue(Modifier.isPrivate(modifiers));
    }

    @Test
    void tieneLasReglas() {
        assertEquals(5.0, ReglasAcademicas.getInstance().getNotaAprobado());
        assertEquals(6, ReglasAcademicas.getInstance().getMaxAsignaturasPorCurso());
    }
}
```

**Si la clase es de Python**, el Singleton se hace con `__new__`:

```python
class ReglasAcademicas:
    _instancia = None

    def __new__(cls):
        if cls._instancia is None:
            cls._instancia = super().__new__(cls)
            cls._instancia.nota_aprobado = 5.0
        return cls._instancia


a = ReglasAcademicas()
b = ReglasAcademicas()
print(a is b)   # True: es el mismo objeto
```

🗣️ **Para explicarlo:** «Con el constructor privado nadie puede crear otra instancia; `getInstance()` la crea
la primera vez y luego devuelve siempre la misma. Así las reglas están en un único sitio».

---

## Ej. 9 · Facade (Java): varias operaciones en una

Enunciado típico: *«Crea un endpoint que devuelva un resumen del estudiante (datos + nota media +
predicción) con una sola llamada»*.

**1. Nuevo `dto/StudentSummary.java`:**

```java
package es.uvigo.markpredictor.dto;

/** Lo que devuelve la fachada: todo lo importante de un estudiante en un solo objeto. */
public record StudentSummary(String name, int enrollments, Double averageGrade,
                             String strategy, double predictedScore) {
}
```

**2. Nuevo `service/StudentSummaryFacade.java`:**

```java
package es.uvigo.markpredictor.service;

import es.uvigo.markpredictor.client.PredictionResult;
import es.uvigo.markpredictor.dto.StudentSummary;
import es.uvigo.markpredictor.model.Enrollment;
import es.uvigo.markpredictor.model.Student;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PATRÓN FACADE: para el resumen hacen falta tres servicios; el controlador
 * solo llama a summary(id) y no sabe qué pasos hay detrás.
 */
@Service
public class StudentSummaryFacade {

    private final StudentService studentService;
    private final EnrollmentService enrollmentService;
    private final PredictionService predictionService;

    public StudentSummaryFacade(StudentService studentService, EnrollmentService enrollmentService,
                                PredictionService predictionService) {
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
        this.predictionService = predictionService;
    }

    public StudentSummary summary(Long studentId) {
        Student student = studentService.findById(studentId);                         // 1. datos
        List<Enrollment> history = enrollmentService.history(studentId);              // 2. historial
        PredictionResult prediction = predictionService.predictStudent(studentId, null); // 3. predicción

        double sum = 0;
        int graded = 0;
        for (Enrollment e : history) {
            if (e.getGrade() != null) {
                sum += e.getGrade();
                graded++;
            }
        }
        Double average = graded == 0 ? null : Math.round(sum / graded * 100) / 100.0;
        return new StudentSummary(student.getName(), history.size(), average,
                prediction.strategy(), prediction.score());
    }
}
```

**3. `controller/StudentController.java`**: se inyecta la fachada (atributo + parámetro del constructor) y:

```java
/** Resumen del estudiante en una sola llamada (patrón Facade). */
@GetMapping("/{id}/summary")
public StudentSummary summary(@PathVariable Long id) {
    return summaryFacade.summary(id);
}
```

**Probar:** `curl http://localhost:8080/api/students/1/summary`

🗣️ **Para explicarlo:** «La fachada da una interfaz sencilla (un método) a un subsistema complejo (tres
servicios y el microservicio). El controlador no conoce los pasos».

---

## Ej. 10 · Proxy (Java): por si piden un patrón que no tenemos

Enunciado típico: *«Registra cuánto tarda en generarse cada informe sin modificar el adaptador»*.

**Nuevo `report/LoggingReportGenerator.java`:**

```java
package es.uvigo.markpredictor.report;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * PATRÓN PROXY: implementa la MISMA interfaz que el objeto real (ReportGenerator),
 * hace algo antes/después (aquí, medir el tiempo) y le pasa la llamada al real.
 *
 * @Primary: ahora hay dos ReportGenerator (este y ReportServiceAdapter);
 * así Spring sabe que en la fachada tiene que inyectar este.
 */
@Primary
@Component
public class LoggingReportGenerator implements ReportGenerator {

    private static final Logger log = LoggerFactory.getLogger(LoggingReportGenerator.class);

    private final ReportGenerator real;

    /** Se pide la clase concreta para que Spring no se inyecte el proxy a sí mismo. */
    public LoggingReportGenerator(ReportServiceAdapter real) {
        this.real = real;
    }

    @Override
    public String generate(AcademicReport report) {
        long inicio = System.currentTimeMillis();
        String contenido = real.generate(report);
        log.info("[PROXY] Informe {} de {} generado en {} ms", report.getFormat(), report.getStudentName(),
                System.currentTimeMillis() - inicio);
        return contenido;
    }
}
```

No se toca nada más. **Probar:** descargar un informe y `docker compose logs backend | grep PROXY`.

> **Proxy vs. Decorator vs. Adapter** (pregunta típica):
> - **Adapter**: cambia la interfaz (la clase dada tiene otra).
> - **Decorator**: misma interfaz, **añade** funcionalidad y se pueden encadenar varios.
> - **Proxy**: misma interfaz, **controla el acceso** al objeto real (registrar, medir, cachear, comprobar permisos).

---

## 4. Trampas que hacen que «no funcione»

| Síntoma | Causa | Solución |
|---|---|---|
| `ModuleNotFoundError: No module named 'modelo_externo'` en `docker compose logs prediction-service` | El Dockerfile solo copia `main.py` | `COPY *.py .` en el Dockerfile |
| `cannot find symbol` al compilar | Falta el `import` o el `package` del fichero dado | Añadir `package es.uvigo.markpredictor.external;` y los `import` |
| `required a single bean, but 2 were found` | Dos clases `@Component` implementan la misma interfaz | `@Primary` en la que se quiere usar (Ej. 10) |
| `The dependencies of some of the beans in the application context form a cycle` | Un observador inyecta `EnrollmentService` (u otro servicio que lo use) | Inyectar un repositorio o usar los datos del evento (Ej. 3) |
| `Data truncated for column 'type'` / `'difficulty'` | Valor nuevo en un `enum` con la base de datos vieja | `docker compose down -v` (Ej. 4) |
| `No default constructor for entity` | La entidad dada no tiene constructor vacío | Añadir `public Clase() { }` |
| El observador no hace nada | Falta `@Component` | Añadirlo |
| `required a bean of type ... that could not be found` | La clase que se inyecta no tiene `@Component` / `@Service` | Añadirlo, o crearla con `new` dentro del adaptador |
| `method generateReport ... cannot be applied to given types` | Se añadió un parámetro y no se actualizaron todas las llamadas | Actualizar la sobrecarga de 2 parámetros y el controlador |
| Estrategia nueva → `400 Estrategia no válida` | El nombre no coincide en `ESTRATEGIAS`, `app.js` y la URL | Escribir **el mismo** nombre en los tres sitios |
| La predicción sale `0` | `calcular` no devuelve `base`, `coefficient` y `score` | Devolver las tres claves |
| Se ve el código viejo | Arrancado sin `--build` | `docker compose up --build` |

---

## 5. De Python a Java (y al revés) en un minuto

| Python | Java |
|---|---|
| `def media(notas):` | `public double media(List<Double> notas) {` |
| `x = 5` | `double x = 5;` |
| `None` | `null` |
| `True` / `False`, `and` / `or` / `not` | `true` / `false`, `&&` / `\|\|` / `!` |
| `lista = []` / `lista.append(x)` | `List<Double> lista = new ArrayList<>();` / `lista.add(x);` |
| `len(lista)` | `lista.size()` |
| `for n in notas:` | `for (double n : notas) {` |
| `for i in range(len(l)):` | `for (int i = 0; i < l.size(); i++) {` |
| `d = {"a": 1}` / `d["a"]` | `Map<String, Object> d = new LinkedHashMap<>(); d.put("a", 1);` / `d.get("a")` |
| `if x is None:` | `if (x == null) {` |
| `elif` | `else if` |
| `min(a, b)` / `max(a, b)` / `round(x, 2)` | `Math.min(a, b)` / `Math.max(a, b)` / `Math.round(x * 100) / 100.0` |
| `sum(l) / len(l)` | bucle sumando, o `l.stream().mapToDouble(Double::doubleValue).average().orElse(0)` |
| `f"Nota: {n}"` | `"Nota: " + n` |
| `class A(B):` | `class A extends B {` (o `implements` si B es interfaz) |
| `self.x` | `this.x` |
| `raise ValueError("…")` | `throw new BadRequestException("…");` |

---

## 6. Cómo probar

```bash
docker compose up --build
```

```bash
docker compose down -v
```

```bash
python3 scripts/seed_demo.py
```

Tests de Java **sin tener Maven instalado** (desde la raíz del proyecto):

```bash
docker run --rm -v "$PWD/backend":/build -w /build maven:3.9-eclipse-temurin-21 mvn -q test
```

Tests de Python:

```bash
cd prediction-service && pytest
```

```bash
cd report-service && pytest
```

Ver lo que escribe el backend (observadores, proxy, errores):

```bash
docker compose logs backend
```

> 💡 `docker compose up --build` también pasa los tests de Java (el Dockerfile hace `mvn package`).
> Si un test falla, **el backend no arranca**: busca el error en la salida de la compilación.

---

## 7. Checklist antes de entregar

- [ ] La clase que nos dieron está **sin modificar** (salvo `package` o anotaciones JPA).
- [ ] Sé decir **qué patrón** he usado y **por qué** (una frase de los 🗣️).
- [ ] Java: el fichero está en la carpeta de su `package` y lleva `@Component` / `@Service` si Spring lo tiene que usar.
- [ ] Python: el fichero está junto a `main.py` y el Dockerfile tiene `COPY *.py .`.
- [ ] Los nombres coinciden en Java, Python y JavaScript (`"asistencia"`, `"risk"`, `"html"`…).
- [ ] Si he tocado un `enum`: `docker compose down -v`.
- [ ] He añadido un test (copiando uno de los que ya hay).
- [ ] `docker compose up --build` arranca y lo he probado con `curl` o en http://localhost:3000.
