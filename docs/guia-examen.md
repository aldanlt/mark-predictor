# Guía para el examen: cómo ampliar mark-predictor

*Ingeniería del Software · 2.º curso del Grado en Inteligencia Artificial*

---

## 1. El proyecto en un minuto

**Student Performance Predictor** es una aplicación web para gestionar estudiantes, asignaturas,
cursos y matrículas, y predecir qué nota sacará cada estudiante.

Está dividida en **5 piezas** que se arrancan juntas con `docker compose up --build`:

| Pieza | Qué hace | Dónde está |
|-------|----------|------------|
| Frontend | Las pantallas (HTML, CSS y JavaScript) | `frontend/` |
| Backend Java | La API REST: recibe peticiones, comprueba los datos y los guarda | `backend/` |
| Servicio de predicciones | Calcula la predicción (Python) | `prediction-service/app/main.py` |
| Servicio de informes | Genera el informe CSV o JSON (Python) | `report-service/main.py` |
| MySQL | La base de datos | `docker-compose.yml` |

### Las capas del backend

Cada petición pasa siempre por las mismas clases, en este orden:

```
Controller  →  Service  →  Repository  →  entidad
(recibe la     (comprueba    (lee y guarda   (la clase que
 petición)      las reglas)    en MySQL)       es una tabla)
```

Todas están en la misma carpeta, `backend/src/main/java/edu/example/studentperformance/`, y en el mismo paquete, así que no
hay que escribir `import` para usar nuestras clases.

| Clase | Para qué sirve | Ejemplo |
|---------|----------------|---------|
| Entidad | Se guarda como tabla | `Student`, `Subject` |
| `...Repository` | Leer y guardar en la base de datos | `SubjectRepository` |
| `...Service` | Las reglas: «las horas no pueden ser negativas» | `SubjectService` |
| `...Controller` | Las direcciones de la API (`/api/subjects`) | `SubjectController` |
| `...Exception` | Los errores que se devuelven (400, 404, 409) | `BadRequestException` |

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

Si te dan un microservicio para integrar, usa el [comodín](../simulacros/comodin.md). Para el resto, repite estos pasos:

1. **Entidad**: añadir el atributo (con su *getter* y su *setter*).
2. **Repository**: si necesitas una consulta nueva, añadir un método (`countBy...`, `existsBy...`).
3. **Service**: añadir la comprobación. Si algo está mal → `throw new BadRequestException("mensaje");`
4. **Controller**: si hace falta una dirección nueva, añadir un método con `@GetMapping`, `@PostMapping`…
5. **Python**: solo si cambia un cálculo o un informe.
6. **frontend**: añadir el campo en `index.html` y enviarlo desde `app.js`.
7. **Probar**: `docker compose up --build` y abrir http://localhost:3000.

> 💡 **Truco:** busca algo parecido que ya exista y cópialo. Por ejemplo, para crear una entidad nueva,
> fíjate en cómo está hecha `Subject` (entidad, repositorio, servicio y controlador).

---

## 3. Ejercicios típicos resueltos

### Ejercicio 1: añadir los créditos de cada asignatura

**`Subject.java`**: atributo nuevo con su *getter* y su *setter*:

```java
private int credits;

public int getCredits() { return credits; }
public void setCredits(int credits) { this.credits = credits; }
```

**`SubjectService.java`**: dentro de `copyValidated`, que se usa al crear y al modificar:

```java
if (data.getCredits() <= 0) {
    throw new BadRequestException("Los créditos deben ser mayores que 0");
}
subject.setCredits(data.getCredits());   // junto a los otros set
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

**`EnrollmentRepository.java`**: método nuevo con su consulta JPQL (en este proyecto Spring
**no** crea la consulta a partir del nombre del método, porque usamos nuestro `JpaRepositoryBase` y no
`JpaRepository` de Spring Data). Reutiliza el método privado `count` que ya existe en la clase:

```java
public long countByStudentAndCourse(int studentId, int courseId) {
    return count("SELECT COUNT(e) FROM Enrollment e WHERE e.student.id = :a AND e.course.id = :b",
            studentId, courseId);
}
```

**`EnrollmentService.java`**: dentro de `enroll()`, antes de guardar:

```java
long total = enrollmentRepository.countByStudentAndCourse(student.getId(), courseId);
if (total >= 6) {
    throw new BadRequestException("Un estudiante no puede tener más de 6 asignaturas en un curso");
}
```

✅ Las reglas siempre van en el **servicio**, nunca en el controlador.

---

### Ejercicio 3: mostrar la nota media de un estudiante

**`EnrollmentService.java`**: recorre el historial y suma solo las notas que existen:

```java
public double average(int studentId) {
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

**`StudentController.java`**: dirección nueva `GET /api/students/{id}/average`:

```java
@GetMapping("/{id}/average")
public double average(@PathVariable int id) {
    return enrollmentService.average(id);
}
```

Para probarlo, abre en el navegador http://localhost:8080/api/students/1/average

---

### Ejercicio 4: añadir la dificultad «Muy difícil» (coeficiente 0,6)

Hay que escribir el **mismo nombre** (`MUY_DIFICIL`) en los cuatro sitios:

**`Difficulty.java`**

```java
public enum Difficulty {
    FACIL,
    MEDIA,
    DIFICIL,
    MUY_DIFICIL
}
```

**`prediction-service/app/main.py`**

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

### Ejercicio 5: cambiar cómo cuentan las notas anteriores

Solo hay que tocar **Python** (`prediction-service/app/main.py`). Por ejemplo, si en la estrategia `historial` las notas pasan
a contar un 50 %:

```python
resultado["predicted_grade"] = limitar(0.5 * resultado["predicted_grade"] + 0.5 * media)
```

✅ Java no cambia: es la ventaja de tener el cálculo en un microservicio aparte.
⚠️ Cambia también el valor esperado en `test_historial_tiene_en_cuenta_las_notas`.

---

### Ejercicio 6: buscar estudiantes por nombre

**`StudentService.java`**

```java
public List<Student> search(String text) {
    List<Student> found = new ArrayList<>();
    for (Student student : repository.findAll()) {
        if (student.getName().toLowerCase().contains(text.toLowerCase())) {
            found.add(student);
        }
    }
    return found;
}
```

**`StudentController.java`**: dirección nueva `GET /api/students/search?name=ana`:

```java
@GetMapping("/search")
public List<Student> search(@RequestParam String name) {
    return studentService.search(name);
}
```

✅ Se puede probar sin MySQL, con `new StudentService(new StudentRepository(), null)`, como en `StudentServiceTest`.

---

### Ejercicio 7: añadir un informe en formato TXT (Factory + clase abstracta)

**1. Nueva clase `TxtReport.java`** que hereda de la clase abstracta:

```java
public class TxtReport extends AcademicReport {

    public TxtReport(int studentId, String studentName, List<EnrollmentRecord> enrollments) {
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

**2. `ReportFactory.java`**: un `case` más en el `switch`:

```java
case "txt" -> new TxtReport(studentId, studentName, enrollments);
```

**3. `report-service/main.py`**: cómo se escribe el TXT:

```python
def generar_txt(datos):
    texto = "Informe de " + datos.student.name + "\n"
    for r in datos.records:
        texto += r.academic_year + " - " + r.name + ": " + str(r.score) + "\n"
    return texto

# una línea más en FORMATOS:
    "txt": (generar_txt, "text/plain; charset=utf-8"),
```

**4. `index.html`**: la opción en el formulario de informes:

```html
<label class="inline"><input type="radio" name="format" value="txt"> TXT</label>
```

✅ **Cómo explicarlo en el examen:** gracias a la Factory, para añadir un formato solo se crea una
subclase, se añade un `case` y, en Python, una función y una línea en `FORMATOS`. La fachada, el adaptador y el controlador **no cambian**.

---

## 4. Chuleta de anotaciones

| Necesito… | Escribo… |
|-----------|----------|
| Que una clase sea una tabla | `@Entity` |
| La clave primaria autonumérica | `extends BaseEntity` |
| Que un campo no se repita | `@Column(unique = true)` |
| Relación «muchos a uno» (muchas matrículas → un estudiante) | `@ManyToOne` |
| Relación «uno a muchos» (un estudiante → muchas matrículas) | `@OneToMany(mappedBy = "student")` |
| Que un campo no salga en el JSON | `@JsonIgnore` |
| Una clase controlador | `@RestController` + `@RequestMapping("/api/...")` |
| Leer datos de la URL `/students/5` | `@PathVariable int id` |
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
