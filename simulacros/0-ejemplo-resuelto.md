# Ejemplo resuelto · Becas en el informe

Un ejemplo corto de principio a fin, para ver cómo se trabaja antes de hacer los simulacros.

## Enunciado

El informe de un estudiante tiene que poder indicar si le corresponde una beca. Se entrega la clase
`ScholarshipCalculator.java`, que **no se puede modificar**.

1. Crea `ScholarshipDecorator`, que añade al informe una sección `scholarship` con un dato, `result`: `SIN BECA`, `PARCIAL`
   o `COMPLETA`. Si el estudiante no tiene ninguna nota, `SIN DATOS`.
2. La sección es opcional: solo aparece si la petición lleva `extras=scholarship`.
3. Los tests que ya existían tienen que seguir pasando. Escribe 2 o 3 tests propios.

### Fichero que se entrega

```java
package edu.example.studentperformance;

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

`ScholarshipDecorator.java`, tomando como modelo `StatisticsDecorator`:

```java
package edu.example.studentperformance;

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
        // 1. Proteger: fuera las matrículas sin nota, y tiene que quedar alguna
        List<Double> grades = new ArrayList<>();
        for (EnrollmentRecord e : getEnrollments()) {
            if (e.grade() != null) {
                grades.add(e.grade());
            }
        }
        if (grades.isEmpty()) {
            return Map.of("result", "SIN DATOS");
        }
        // 2. Traducir la entrada: de 0-10 a 0-100
        double[] marks = new double[grades.size()];
        for (int i = 0; i < marks.length; i++) {
            marks[i] = grades.get(i) * 10;
        }
        // 3. Llamar
        int result = calculator.evaluate(marks);
        // 4. Traducir la salida: de 0, 1 o 2 a un texto
        return Map.of("result", RESULTS[result]);
    }
}
```

### 3. Conectarlo

Una línea en el `switch` de `AcademicReportFacade.decorate`:

```java
            case "scholarship" -> new ScholarshipDecorator(report);
```

El controlador no cambia, porque ya recibe la lista `extras`. Python tampoco: el servicio de informes escribe cualquier
sección que reciba.

### 4. Escribir los tests

`backend/src/test/java/edu/example/studentperformance/ScholarshipDecoratorTest.java`:

```java
package edu.example.studentperformance;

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
        AcademicReport informe = new CsvReport(1, "Ana", matriculas);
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
