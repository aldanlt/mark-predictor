# Cuatro ejemplos resueltos con el comodín

Cada uno usa un enganche distinto de [comodin.md](comodin.md). Todos siguen los mismos 4 pasos: proteger, traducir, llamar y
traducir. El código está copiado de un proyecto con todos los tests pasados.

| Ejemplo | Enganche | Lenguaje | Patrones |
|---|---|---|---|
| [1 · Motor de reglas](#1--motor-de-reglas) | A: predicción | Python | Strategy y Adapter |
| [2 · Notas de EE. UU. en el informe](#2--notas-de-ee-uu-en-el-informe) | B: sección del informe | Java | Decorator y Adapter |
| [3 · Informe en Markdown](#3--informe-en-markdown) | C: formato del informe | Java y Python | Factory |
| [4 · Nota necesaria](#4--nota-necesaria) | E: funcionalidad nueva | Java | Adapter |

---

## 1 · Motor de reglas

**Enunciado.** Añade una estrategia de predicción `reglas` que use el motor dado. Las letras valen A = 9, B = 7, C = 5 y
D = 3. Si no hay notas anteriores, se usa un 5. La dificultad no influye.

**Te dan** `prediction-service/app/motor_reglas.py`:

```python
"""Motor de reglas de otra empresa. NO SE PUEDE MODIFICAR."""


class MotorReglas:

    def evaluar(self, ficha):
        """ficha: diccionario con "minutos_dia" y "media" (0-100).
        Devuelve una letra, de la "A" (la mejor) a la "D"."""
        puntos = 0
        if ficha["minutos_dia"] >= 60:
            puntos += 1
        if ficha["media"] >= 70:
            puntos += 2
        elif ficha["media"] >= 50:
            puntos += 1
        return "DCBA"[puntos]
```

**Qué hay que traducir.** Horas a la semana → minutos al día. Lista de notas de 0 a 10 → media de 0 a 100. Letra → nota.

**Tu clase**, en `prediction-service/app/main.py`, antes del selector de estrategias:

```python
class PrediccionPorReglas(EstrategiaPrediccion):
    """Estrategia 4 (PATRÓN ADAPTER): adapta MotorReglas al contrato de las estrategias."""

    NOTA = {"A": 9, "B": 7, "C": 5, "D": 3}

    def __init__(self):
        self.motor = MotorReglas()

    def calcular(self, datos):
        notas = datos.grades or [5]                         # 1. proteger: puede no haber notas
        ficha = {                                           # 2. traducir la entrada
            "minutos_dia": datos.study_hours * 60 / 7,
            "media": sum(notas) / len(notas) * 10,
        }
        letra = self.motor.evaluar(ficha)                   # 3. llamar
        base = self.NOTA[letra]                             # 4. traducir la salida
        return {"base": base, "coefficient": 1.0, "predicted_grade": limitar(base)}
```

**Conexión**, en el mismo fichero:

1. `from .motor_reglas import MotorReglas` arriba.
2. `"reglas": PrediccionPorReglas(),` en `ESTRATEGIAS`.

**Tests**, en `prediction-service/tests/test_main.py`:

```python
def por_reglas(horas, notas):
    datos = {"study_hours": horas, "grades": notas, "strategy": "reglas"}
    return client.post("/predict", json=datos).json()["predicted_grade"]


def test_reglas_caso_normal():
    assert por_reglas(7, [8, 6]) == 9   # 60 minutos al día y media 70: una A


def test_reglas_sin_notas_usa_un_cinco():
    assert por_reglas(7, []) == 7       # 60 minutos al día y media 50: una B


def test_reglas_peor_caso():
    assert por_reglas(0, [2]) == 3
```

**Justificación.** «Es otra forma de calcular la predicción, así que es una Strategy más y las otras no cambian. La misma
clase hace de Adapter, porque el motor usa otras unidades y devuelve letras.»

---

## 2 · Notas de EE. UU. en el informe

**Enunciado.** Si la petición lleva `extras=gpa`, el informe incluye una sección `gpa` con una fila por cada matrícula con
nota: `subject`, `academic_year` y `gpa`. La nota se redondea a un porcentaje entero antes de convertirla.

**Te dan** `GpaConverter.java`:

```java
package edu.example.studentperformance;

/** Conversor al sistema de notas de EE. UU. NO SE PUEDE MODIFICAR. */
public final class GpaConverter {

    /** @param percent nota de 0 a 100, sin decimales */
    public double toGpa(int percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("percent must be between 0 and 100");
        }
        if (percent >= 90) {
            return 4;
        }
        return percent < 60 ? 0 : percent / 10 - 5;
    }
}
```

**Qué hay que traducir.** `Double` de 0 a 10 → `int` de 0 a 100, redondeando. Las notas `null` se saltan.

**Tu clase**, `GpaDecorator.java`:

```java
package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Añade al informe cada nota convertida al sistema de EE. UU. */
public class GpaDecorator extends ReportDecorator {

    private final GpaConverter converter = new GpaConverter();

    public GpaDecorator(AcademicReport report) {
        super(report);
    }

    @Override
    protected String getSectionName() {
        return "gpa";
    }

    @Override
    protected Object buildSection() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (EnrollmentRecord e : getEnrollments()) {
            if (e.grade() == null) {                              // 1. proteger
                continue;
            }
            int percent = (int) Math.round(e.grade() * 10);       // 2. traducir la entrada
            double gpa = converter.toGpa(percent);                // 3. llamar
            Map<String, Object> row = new LinkedHashMap<>();      // 4. traducir la salida
            row.put("subject", e.subject());
            row.put("academic_year", e.course());
            row.put("gpa", gpa);
            rows.add(row);
        }
        return rows;
    }
}
```

**Conexión**, un `case` en `AcademicReportFacade.decorate`:

```java
            case "gpa" -> new GpaDecorator(report);
```

**Tests**, `GpaDecoratorTest.java`:

```java
package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GpaDecoratorTest {

    private Object gpa(Double nota) {
        AcademicReport informe = new CsvReport(1, "Ana", List.of(new EnrollmentRecord("Redes", "2025/2026", 5, nota)));
        return new GpaDecorator(informe).getExtraSections().get("gpa");
    }

    @Test
    void convierteLaNota() {
        assertEquals(List.of(Map.of("subject", "Redes", "academic_year", "2025/2026", "gpa", 2.0)), gpa(7.5));
    }

    @Test
    void redondeaAntesDeConvertir() {
        assertEquals(List.of(Map.of("subject", "Redes", "academic_year", "2025/2026", "gpa", 4.0)), gpa(8.96));
    }

    @Test
    void sinNotaNoHayFila() {
        assertEquals(List.of(), gpa(null));
    }
}
```

**Justificación.** «Es información opcional que se combina con las demás secciones, por eso es un Decorator. `CsvReport` y
`JsonReport` no cambian. También adapta el conversor, que solo admite porcentajes enteros.»

---

## 3 · Informe en Markdown

**Enunciado.** Añade el formato `md`, con tipo de contenido `text/markdown; charset=UTF-8`. Incluye las matrículas ordenadas
por curso y las secciones opcionales.

**Te dan** `report-service/tabla_markdown.py`:

```python
"""Generador de tablas de otra empresa. NO SE PUEDE MODIFICAR."""


def crear_tabla(cabecera, filas):
    """cabecera: lista de textos. filas: lista de listas de textos. Solo admite textos."""
    lineas = ["| " + " | ".join(cabecera) + " |", "|" + " --- |" * len(cabecera)]
    for fila in filas:
        lineas.append("| " + " | ".join(fila) + " |")
    return "\n".join(lineas) + "\n"
```

**Qué hay que traducir.** Números y `None` → textos. Las secciones llegan como diccionario o como lista de diccionarios.

**En Java**, `MarkdownReport.java` y un `case` en `ReportFactory`:

```java
package edu.example.studentperformance;

import java.util.List;

public class MarkdownReport extends AcademicReport {

    public MarkdownReport(int studentId, String studentName, List<EnrollmentRecord> enrollments) {
        super(studentId, studentName, enrollments);
    }

    @Override
    public String getFormat() {
        return "md";
    }

    @Override
    public String getContentType() {
        return "text/markdown; charset=UTF-8";
    }
}
```

```java
            case "md" -> new MarkdownReport(studentId, studentName, enrollments);
```

**En Python**, en `report-service/main.py`, antes de `FORMATOS`:

```python
def texto(valor) -> str:
    """crear_tabla solo admite textos: los números se convierten y None queda vacío."""
    return "" if valor is None else str(valor)


def generar_markdown(datos: DatosInforme) -> str:
    registros = sorted(datos.records, key=lambda r: r.academic_year)
    filas = [[r.name, r.academic_year, texto(r.study_hours), texto(r.score)] for r in registros]
    partes = [f"# Informe de {datos.student.name}\n",
              crear_tabla(["Asignatura", "Curso", "Horas", "Nota"], filas)]

    for nombre, contenido in datos.extras.items():       # secciones de los decoradores
        partes.append(f"## {TITULOS.get(nombre, nombre)}\n")
        if isinstance(contenido, dict):
            partes.append(crear_tabla(["Dato", "Valor"], [[c, texto(v)] for c, v in contenido.items()]))
        elif contenido:
            partes.append(crear_tabla(list(contenido[0]), [[texto(v) for v in f.values()] for f in contenido]))
        else:
            partes.append("Sin datos suficientes\n")
    return "\n".join(partes)
```

**Conexión**, en el mismo fichero:

1. `from tabla_markdown import crear_tabla` arriba.
2. `"md": (generar_markdown, "text/markdown; charset=utf-8"),` en `FORMATOS`.

**Tests**, en `report-service/tests/test_main.py`:

```python
def test_markdown():
    lineas = client.post("/reports/md", json=DATOS).text.splitlines()
    assert lineas[0] == "# Informe de Ana"
    assert "| Algoritmos | 2024/2025 | 3.0 | 3.5 |" in lineas


def test_markdown_sin_nota_deja_el_hueco():
    assert "| Ingeniería del Software | 2025/2026 | 5.0 |  |" in client.post("/reports/md", json=DATOS).text


def test_markdown_con_secciones_extra():
    informe = client.post("/reports/md", json={**DATOS, "extras": {"statistics": {"passed": 1}}}).text
    assert "## Estadísticas académicas" in informe
    assert "| passed | 1 |" in informe
```

Y uno de Java, en `ReportFactoryTest.java`:

```java
    @Test
    void creaUnInformeMarkdown() {
        AcademicReport report = factory.createReport("md", 1, "Ana", enrollments);
        assertInstanceOf(MarkdownReport.class, report);
        assertEquals("informe_estudiante_1.md", report.getFileName());
    }
```

**Justificación.** «Quien pide el informe solo dice `md` y la Factory decide qué objeto crear. La fachada, el adaptador y los
decoradores no cambian.»

---

## 4 · Nota necesaria

**Enunciado.** `GET /api/students/{id}/goal?target=7` devuelve la nota que necesita el estudiante en cada asignatura sin
calificar para llegar a esa media. `status` es `POSIBLE`, `IMPOSIBLE`, `CONSEGUIDO` o `SIN PENDIENTES`. Un objetivo fuera de
0-10 da un error 400.

**Te dan** `TargetCalculator.java`:

```java
package edu.example.studentperformance;

/** Calculadora de objetivos. NO SE PUEDE MODIFICAR. */
public final class TargetCalculator {

    /**
     * Nota que hace falta en cada examen pendiente para llegar a una media. Todo va SOBRE 100.
     *
     * @param remaining exámenes pendientes; como mínimo, 1
     * @return la nota, 0 si ya se ha conseguido o -1 si es imposible
     */
    public double needed(double[] marks, int remaining, double target) {
        if (remaining < 1) {
            throw new IllegalArgumentException("remaining must be at least 1");
        }
        double points = target * (marks.length + remaining);
        for (double mark : marks) {
            points -= mark;
        }
        double needed = points / remaining;
        return needed > 100 ? -1 : Math.max(0, needed);
    }
}
```

**Qué hay que traducir.** Notas y objetivo de 0-10 a 0-100, y la respuesta al revés. El `-1` y el `0` → un texto.

No encaja en ningún enganche, así que se crea una interfaz propia. Son cinco ficheros.

`GoalResult.java`, lo que devolvemos:

```java
package edu.example.studentperformance;

/** needed: nota necesaria (0-10) en cada asignatura pendiente; null si no se puede calcular. */
public record GoalResult(Double needed, String status) {
}
```

`GoalCalculator.java`, la interfaz:

```java
package edu.example.studentperformance;

import java.util.List;

/** Lo que necesita nuestra aplicación, con nuestros datos: notas y objetivo de 0 a 10. */
public interface GoalCalculator {

    GoalResult calculate(List<Double> grades, int pending, double target);
}
```

`TargetCalculatorAdapter.java`, **tu clase con los 4 pasos**:

```java
package edu.example.studentperformance;

import org.springframework.stereotype.Component;

import java.util.List;

/** PATRÓN ADAPTER: convierte TargetCalculator en un GoalCalculator. */
@Component
public class TargetCalculatorAdapter implements GoalCalculator {

    private final TargetCalculator calculator = new TargetCalculator();

    @Override
    public GoalResult calculate(List<Double> grades, int pending, double target) {
        // 1. Proteger
        if (pending == 0) {
            return new GoalResult(null, "SIN PENDIENTES");
        }
        // 2. Traducir la entrada
        double[] marks = new double[grades.size()];
        for (int i = 0; i < marks.length; i++) {
            marks[i] = grades.get(i) * 10;
        }
        // 3. Llamar
        double needed = calculator.needed(marks, pending, target * 10);
        // 4. Traducir la salida
        if (needed == -1) {
            return new GoalResult(null, "IMPOSIBLE");
        }
        return new GoalResult(Math.round(needed * 10) / 100.0, needed == 0 ? "CONSEGUIDO" : "POSIBLE");
    }
}
```

`GoalService.java`, que reúne los datos y comprueba las reglas:

```java
package edu.example.studentperformance;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** Reúne los datos del estudiante y se los pasa al GoalCalculator. */
@Service
public class GoalService {

    private final EnrollmentService enrollmentService;
    private final GoalCalculator calculator;

    public GoalService(EnrollmentService enrollmentService, GoalCalculator calculator) {
        this.enrollmentService = enrollmentService;
        this.calculator = calculator;
    }

    public GoalResult goal(int studentId, double target) {
        if (target < 0 || target > 10) {
            throw new BadRequestException("El objetivo debe estar entre 0 y 10");
        }
        List<Double> grades = new ArrayList<>();
        int pending = 0;
        for (Enrollment e : enrollmentService.history(studentId)) {
            if (e.getGrade() == null) {
                pending++;
            } else {
                grades.add(e.getGrade());
            }
        }
        return calculator.calculate(grades, pending, target);
    }
}
```

`GoalController.java`:

```java
package edu.example.studentperformance;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    /** Ejemplo: GET /api/students/1/goal?target=7 */
    @GetMapping("/{id}/goal")
    public GoalResult goal(@PathVariable int id, @RequestParam double target) {
        return goalService.goal(id, target);
    }
}
```

**Tests**, `GoalServiceTest.java`:

```java
package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GoalServiceTest {

    /** Servicio de matrículas falso: devuelve un historial con las notas indicadas, sin base de datos. */
    private GoalService servicioCon(Double... notas) {
        List<Enrollment> historial = new ArrayList<>();
        for (Double nota : notas) {
            Enrollment matricula = new Enrollment();
            matricula.setGrade(nota);
            historial.add(matricula);
        }
        EnrollmentService falso = new EnrollmentService(null, null, null, null, null) {
            @Override
            public List<Enrollment> history(int studentId) {
                return historial;
            }
        };
        return new GoalService(falso, new TargetCalculatorAdapter());
    }

    @Test
    void calculaLaNotaNecesaria() {
        // media 6 en 4 asignaturas = 24 puntos; lleva 10 y le quedan 2 asignaturas: 7 en cada una
        assertEquals(new GoalResult(7.0, "POSIBLE"), servicioCon(6.0, 4.0, null, null).goal(1, 6));
    }

    @Test
    void casosEspeciales() {
        assertEquals(new GoalResult(null, "IMPOSIBLE"), servicioCon(5.0, null).goal(1, 9));
        assertEquals(new GoalResult(0.0, "CONSEGUIDO"), servicioCon(10.0, 10.0, null).goal(1, 5));
        assertEquals(new GoalResult(null, "SIN PENDIENTES"), servicioCon(5.0).goal(1, 5));
    }

    @Test
    void rechazaUnObjetivoFueraDeRango() {
        assertThrows(BadRequestException.class, () -> servicioCon(5.0, null).goal(1, 11));
    }
}
```

**Justificación.** «El servicio depende de nuestra interfaz `GoalCalculator`, no de la clase dada. El Adapter traduce las
escalas y los códigos. Si mañana cambia la calculadora, solo se cambia el adaptador.»
