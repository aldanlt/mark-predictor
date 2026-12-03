# Ejemplo resuelto · Becas en el informe

Un ejemplo corto de principio a fin, para ver cómo se trabaja antes de hacer los simulacros.

## Enunciado

El informe de un estudiante tiene que poder indicar si le corresponde una beca. Se entrega la clase
`external/ScholarshipCalculator.java`, que **no se puede modificar**.

1. Crea `ScholarshipDecorator`, que añade al informe una sección `scholarship` con un dato, `result`: `SIN BECA`, `PARCIAL`
   o `COMPLETA`. Si el estudiante no tiene ninguna nota, `SIN DATOS`.
2. La sección es opcional: solo aparece si la petición lleva `scholarship=true`.
3. Los tests que ya existían tienen que seguir pasando. Escribe 2 o 3 tests propios.

### Fichero que se entrega

```java
package es.uvigo.markpredictor.external;

/** Calculadora de becas de otra empresa. NO SE PUEDE MODIFICAR. */
public final class ScholarshipCalculator {

    /**
     * @param marks notas SOBRE 100; tiene que haber al menos una
     * @return 0 = sin beca, 1 = beca parcial, 2 = beca completa
     */
    public int evaluate(double[] marks) {
        if (marks.length == 0) {
            throw new IllegalArgumentException("marks is empty");
        }
        double sum = 0;
        for (double mark : marks) {
            if (mark < 50) {
                return 0;
            }
            sum += mark;
        }
        return sum / marks.length >= 80 ? 2 : 1;
    }
}
```

## Cómo se resuelve

### 1. Elegir el patrón

Es información **opcional** que se añade al informe y se combina con la que ya hay: **Decorator**. Además, la clase dada
no encaja con nuestros datos, así que el decorador hace también de **Adapter**:

| Nuestro proyecto | `ScholarshipCalculator` |
|---|---|
| Lista de `EnrollmentRecord`, con notas que pueden ser `null` | `double[]` con al menos una nota |
| Notas de 0 a 10 | Notas de 0 a 100 |
| Un texto | `0`, `1` o `2` |

### 2. Crear el decorador

`report/ScholarshipDecorator.java`, tomando como modelo `StatisticsDecorator`:

```java
package es.uvigo.markpredictor.report;

import es.uvigo.markpredictor.external.ScholarshipCalculator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Decorador 4: indica si el estudiante tiene beca, usando la clase ScholarshipCalculator. */
public class ScholarshipDecorator extends ReportDecorator {

    private static final String[] RESULTS = {"SIN BECA", "PARCIAL", "COMPLETA"};

    private final ScholarshipCalculator calculator = new ScholarshipCalculator();

    public ScholarshipDecorator(AcademicReport report) {
        super(report);
    }

    @Override
    protected String getSectionName() {
        return "scholarship";
    }

    @Override
    protected Object buildSection() {
        // 1. Traducir la entrada: solo las matrículas con nota, y de 0-10 a 0-100
        List<Double> grades = new ArrayList<>();
        for (EnrollmentRecord e : getEnrollments()) {
            if (e.grade() != null) {
                grades.add(e.grade());
            }
        }
        if (grades.isEmpty()) {
            return Map.of("result", "SIN DATOS");
        }
        double[] marks = new double[grades.size()];
        for (int i = 0; i < marks.length; i++) {
            marks[i] = grades.get(i) * 10;
        }

        // 2. Llamar a la clase dada y 3. traducir la salida: de 0, 1 o 2 a un texto
        return Map.of("result", RESULTS[calculator.evaluate(marks)]);
    }
}
```

### 3. Conectarlo

En `report/AcademicReportFacade.java`, un parámetro más al final, `boolean scholarship`, y después del `if (summary)`:

```java
        if (scholarship) {
            report = new ScholarshipDecorator(report);
        }
```

El método corto tiene que pasar un `false` más:

```java
        return generateReport(studentId, format, false, false, false, false);
```

En `controller/ReportController.java`, otro parámetro, que se pasa a la fachada:

```java
                                           @RequestParam(defaultValue = "false") boolean scholarship) {
        GeneratedReport report = reportFacade.generateReport(studentId, format, statistics, predictions,
                summary, scholarship);
```

Python no cambia: el servicio de informes ya escribe cualquier sección que reciba.

### 4. Escribir los tests

`backend/src/test/java/es/uvigo/markpredictor/report/ScholarshipDecoratorTest.java`:

```java
package es.uvigo.markpredictor.report;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScholarshipDecoratorTest {

    private Object beca(Double... notas) {
        List<EnrollmentRecord> matriculas = new ArrayList<>();
        for (Double nota : notas) {
            matriculas.add(new EnrollmentRecord("Asignatura", "2025/2026", 5, nota));
        }
        AcademicReport informe = new CsvReport(1L, "Ana", matriculas);
        return new ScholarshipDecorator(informe).getExtraSections().get("scholarship");
    }

    @Test
    void conUnOchoDeMediaLaBecaEsCompleta() {
        assertEquals(Map.of("result", "COMPLETA"), beca(9.0, 7.0));
    }

    @Test
    void conUnSuspensoNoHayBeca() {
        assertEquals(Map.of("result", "SIN BECA"), beca(10.0, 4.9));
    }

    @Test
    void lasMatriculasSinNotaNoCuentan() {
        assertEquals(Map.of("result", "PARCIAL"), beca(6.0, null));
        assertEquals(Map.of("result", "SIN DATOS"), beca((Double) null));
    }
}
```

- El primero comprueba el caso normal, justo en el umbral. Falla si se olvida pasar las notas a 0-100.
- El segundo comprueba que un suspenso quita la beca aunque la media sea alta.
- El tercero comprueba los casos límite: notas `null` y ninguna nota.

### 5. Justificarlo

«He usado Decorator porque la beca es información opcional que se combina con las demás secciones sin modificar `CsvReport`
ni `JsonReport`. El decorador también adapta la clase dada, que no se puede modificar: convierte las notas a su escala y su
resultado numérico a un texto.»
