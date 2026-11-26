# Guía para el examen: cómo ampliar mark-predictor

*Ingeniería del Software · 2.º curso del Grado en Inteligencia Artificial*

👉 **Si el examen es «te damos un fichero y lo integras con un patrón»: [hoja-examen-patrones.md](hoja-examen-patrones.md)**

---

## 1. El proyecto en un minuto

**Student Performance Predictor** es una aplicación web para gestionar estudiantes, asignaturas,
cursos y matrículas, y predecir qué nota sacará cada estudiante.

Está dividida en **5 piezas** que se arrancan juntas con `docker compose up --build`:

| Pieza | Qué hace | Dónde está |
|-------|----------|------------|
| Frontend | Las pantallas (HTML, CSS y JavaScript) | `frontend/` |
| Backend Java | La API REST: recibe peticiones, comprueba los datos y los guarda | `backend/` |
| Servicio de predicciones | Calcula la predicción (Python) | `prediction-service/main.py` |
| Servicio de informes | Genera el informe CSV o JSON (Python) | `report-service/main.py` |
| MySQL | La base de datos | `docker-compose.yml` |

### Las capas del backend

Cada petición pasa siempre por las mismas carpetas, en este orden:

```
controller  →  service  →  repository  →  model
(recibe la     (comprueba    (lee y guarda   (las clases que
 petición)      las reglas)    en MySQL)       son tablas)
```

| Carpeta | Para qué sirve | Ejemplo |
|---------|----------------|---------|
| `model` | Clases que se guardan como tablas | `Student`, `Subject` |
| `repository` | Leer y guardar en la base de datos | `SubjectRepository` |
| `service` | Las reglas: «las horas no pueden ser negativas» | `SubjectService` |
| `controller` | Las direcciones de la API (`/api/subjects`) | `SubjectController` |
| `exception` | Los errores que se devuelven (400, 404, 409) | `BadRequestException` |

### Patrones de diseño (Práctica 7)

| Patrón | Clase | Idea en una frase |
|--------|-------|-------------------|
| Singleton | `AppConfig` | Solo existe un objeto de configuración: constructor privado + `getInstance()` |
| Clase abstracta | `AcademicReport` | Lo común a todos los informes; `CsvReport` y `JsonReport` heredan de ella |
| Factory | `ReportFactory` | Le das `"csv"` o `"json"` y te devuelve el objeto adecuado |
| Adapter | `ReportServiceAdapter` | Traduce los nombres de Java a los que entiende Python |
| Facade | `AcademicReportFacade` | Un solo método que hace todos los pasos para generar un informe |

---

## 2. La receta: cómo añadir cualquier cosa

Casi todos los ejercicios se resuelven repitiendo estos pasos:

1. **model**: añadir el atributo (con su *getter* y su *setter*).
2. **repository**: si necesitas una consulta nueva, añadir un método (`countBy...`, `existsBy...`).
3. **service**: añadir la comprobación. Si algo está mal → `throw new BadRequestException("mensaje");`
4. **controller**: si hace falta una dirección nueva, añadir un método con `@GetMapping`, `@PostMapping`…
5. **Python**: solo si cambia un cálculo o un informe.
6. **frontend**: añadir el campo en `index.html` y enviarlo desde `app.js`.
7. **Probar**: `docker compose up --build` y abrir http://localhost:3000.

> 💡 **Truco:** busca algo parecido que ya exista y cópialo. Por ejemplo, para crear una entidad nueva,
> fíjate en cómo está hecha `Subject` (modelo, repositorio, servicio y controlador).

---

## 3. Ejercicios típicos resueltos

### Ejercicio 1: añadir los créditos de cada asignatura

**`model/Subject.java`**: atributo nuevo con su *getter* y su *setter*:

```java
private int credits;

public int getCredits() { return credits; }
public void setCredits(int credits) { this.credits = credits; }
```

**`service/SubjectService.java`**: comprobación dentro del método `create`:

```java
if (subject.getCredits() <= 0) {
    throw new BadRequestException("Los créditos deben ser mayores que 0");
}
```

**`frontend/index.html`**: campo nuevo en el formulario de asignaturas:

```html
<label>Créditos
    <input name="credits" type="number" min="1" required>
</label>
```

**`frontend/js/app.js`**: enviar el campo al registrar la asignatura:

```js
const asignatura = {
    name: form.elements.name.value,
    difficulty: form.elements.difficulty.value,
    credits: Number(form.elements.credits.value),
};
```

✅ El controlador no se toca: ya recibe la asignatura completa.
⚠️ Si al arrancar MySQL da error, borra la base de datos: `docker compose down -v`.

---

### Ejercicio 2: un estudiante no puede tener más de 6 asignaturas en un curso

**`repository/EnrollmentRepository.java`**: método nuevo con su consulta JPQL (en este proyecto Spring
**no** crea la consulta a partir del nombre del método, porque usamos nuestro `JpaRepositoryBase` y no
`JpaRepository` de Spring Data). Reutiliza el método privado `count` que ya existe en la clase:

```java
public long countByStudentAndCourse(Long studentId, Long courseId) {
    return count("SELECT COUNT(e) FROM Enrollment e WHERE e.student.id = :a AND e.course.id = :b",
            studentId, courseId);
}
```

**`service/EnrollmentService.java`**: dentro de `enroll()`, antes de guardar:

```java
long total = enrollmentRepository.countByStudentAndCourse(student.getId(), courseId);
if (total >= 6) {
    throw new BadRequestException("Un estudiante no puede tener más de 6 asignaturas en un curso");
}
```

✅ Las reglas siempre van en el **servicio**, nunca en el controlador.

---

### Ejercicio 3: mostrar la nota media de un estudiante

**`service/EnrollmentService.java`**: recorre el historial y suma solo las notas que existen:

```java
public double average(Long studentId) {
    double suma = 0;
    int cuantas = 0;
    for (Enrollment e : history(studentId)) {
        if (e.getGrade() != null) {
            suma = suma + e.getGrade();
            cuantas++;
        }
    }
    if (cuantas == 0) {
        return 0;
    }
    return suma / cuantas;
}
```

**`controller/StudentController.java`**: dirección nueva `GET /api/students/{id}/average`:

```java
@GetMapping("/{id}/average")
public double average(@PathVariable Long id) {
    return enrollmentService.average(id);
}
```

Para probarlo, abre en el navegador http://localhost:8080/api/students/1/average

---

### Ejercicio 4: añadir la dificultad «Muy difícil» (coeficiente 0,6)

Hay que escribir el **mismo nombre** (`MUY_DIFICIL`) en los cuatro sitios:

**`model/Difficulty.java`**

```java
public enum Difficulty {
    FACIL,
    MEDIA,
    DIFICIL,
    MUY_DIFICIL
}
```

**`prediction-service/main.py`**

```python
COEFICIENTES = {"FACIL": 1.2, "MEDIA": 1.0, "DIFICIL": 0.8, "MUY_DIFICIL": 0.6}
```

**`frontend/js/app.js`**

```js
const DIFICULTADES = { FACIL: 'Fácil', MEDIA: 'Media', DIFICIL: 'Difícil', MUY_DIFICIL: 'Muy difícil' };
```

**`frontend/index.html`**: en el `<select>` de dificultad:

```html
<option value="MUY_DIFICIL">Muy difícil</option>
```

⚠️ Después hay que borrar la base de datos (`docker compose down -v`): MySQL guarda la dificultad como una
columna `enum('DIFICIL','FACIL','MEDIA')` que Hibernate no actualiza, y al guardar `MUY_DIFICIL` daría el
error `Data truncated for column 'difficulty'`.

---

### Ejercicio 5: cambiar la fórmula de predicción

Solo hay que tocar **Python** (`prediction-service/main.py`). Por ejemplo, si ahora la asistencia
cuenta un 30 % y la nota previa un 20 %:

```python
def formula_base(horas, asistencia, nota_previa):
    return min(horas, 20) / 20 * 50 + asistencia / 100 * 30 + nota_previa / 10 * 20
```

✅ Java no cambia: es la ventaja de tener el cálculo en un microservicio aparte.

---

### Ejercicio 6: permitir eliminar estudiantes

**`service/StudentService.java`**

```java
public void delete(Long id) {
    findById(id);                    // lanza 404 si no existe
    studentRepository.deleteById(id); // también se borran sus matrículas
}
```

**`controller/StudentController.java`**

```java
@DeleteMapping("/{id}")
public void delete(@PathVariable Long id) {
    studentService.delete(id);
}
```

**`frontend/js/app.js`**: un botón en la tabla que llame a esta función:

```js
function eliminarEstudiante(id) {
    if (!confirm('¿Eliminar este estudiante?')) return;
    intentar(async () => {
        await api('/students/' + id, 'DELETE');
        aviso('Estudiante eliminado');
        await cargarTodo();
    });
}
```

---

### Ejercicio 7: añadir un informe en formato TXT (Factory + clase abstracta)

**1. Nueva clase `report/TxtReport.java`** que hereda de la clase abstracta:

```java
public class TxtReport extends AcademicReport {

    public TxtReport(Long studentId, String studentName, List<EnrollmentRecord> enrollments) {
        super(studentId, studentName, enrollments);
    }

    @Override
    public String getFormat() {
        return "txt";
    }

    @Override
    public String getContentType() {
        return "text/plain; charset=UTF-8";
    }
}
```

**2. `report/ReportFactory.java`**: un `case` más en el `switch`:

```java
case "txt":
    return new TxtReport(studentId, studentName, enrollments);
```

**3. `report-service/main.py`**: cómo se escribe el TXT:

```python
def generar_txt(datos):
    texto = "Informe de " + datos.student.name + "\n"
    for r in datos.records:
        texto += r.academic_year + " - " + r.name + ": " + str(r.score) + "\n"
    return texto

# dentro de generar_informe(), junto a los otros if:
if formato == "txt":
    return Response(generar_txt(datos), media_type="text/plain; charset=utf-8")
```

**4. `index.html`**: la opción en el formulario de informes:

```html
<label class="inline"><input type="radio" name="format" value="txt"> TXT</label>
```

✅ **Cómo explicarlo en el examen:** gracias a la Factory, para añadir un formato solo se crea una
subclase y se añade un `case`. La fachada, el adaptador y el controlador **no cambian**.

---

## 4. Chuleta de anotaciones

| Necesito… | Escribo… |
|-----------|----------|
| Que una clase sea una tabla | `@Entity` |
| La clave primaria autonumérica | `@Id` + `@GeneratedValue(strategy = GenerationType.IDENTITY)` |
| Que un campo no se repita | `@Column(unique = true)` |
| Relación «muchos a uno» (muchas matrículas → un estudiante) | `@ManyToOne` |
| Relación «uno a muchos» (un estudiante → muchas matrículas) | `@OneToMany(mappedBy = "student")` |
| Que un campo no salga en el JSON | `@JsonIgnore` |
| Una clase controlador | `@RestController` + `@RequestMapping("/api/...")` |
| Leer datos de la URL `/students/5` | `@PathVariable Long id` |
| Leer el JSON que envía el formulario | `@RequestBody Subject subject` |
| Leer `?format=csv` | `@RequestParam String format` |

### Errores que devuelve la API

| Excepción | Código | Cuándo usarla |
|-----------|--------|---------------|
| `BadRequestException` | 400 | Datos incorrectos (horas negativas, nota de 11…) |
| `NotFoundException` | 404 | No existe lo que se busca |
| `ConflictException` | 409 | Ya existe (nombre repetido, matrícula duplicada…) |

---

## 5. Errores típicos

- ❌ Arrancar sin `--build` → se ejecuta el código viejo. ✅ `docker compose up --build`
- ❌ Cambiar una entidad y no borrar los datos → error de MySQL. ✅ `docker compose down -v`
- ❌ Escribir `DIFICIL` en Java y `Dificil` en Python → la predicción falla.
- ❌ Poner las comprobaciones en el controlador. ✅ Van en el **servicio**.
- ❌ Olvidar el *getter* de un atributo nuevo → no aparece en el JSON.

## 6. Comandos útiles

```bash
docker compose up --build      # arrancar todo
docker compose down            # parar (los datos se guardan)
docker compose down -v         # parar y borrar los datos
python3 scripts/seed_demo.py   # cargar datos de ejemplo
```

Probar la API sin la web:

```bash
curl http://localhost:8080/api/subjects
```

```bash
curl -X POST http://localhost:8080/api/subjects -H "Content-Type: application/json" -d '{"name":"Física","difficulty":"MEDIA"}'
```
