# Solución · Informe en XML

Código completo en [solucion.patch](solucion.patch). Pasan los 31 tests de Java del proyecto y los 16 de corrección.

## Patrones

- **Factory y clase abstracta** (`ReportFactory`, `XmlReport`): un formato nuevo es una subclase y un `case`.
- **Adapter** (`XmlReportAdapter`): convierte `begin`/`row`/`end` en nuestro `generate(report)`.
- **`ReportGeneratorRouter`** implementa la misma interfaz que los objetos a los que llama y elige uno. Se parece a un
  Proxy. Gracias a él, la fachada sigue pidiendo un único `ReportGenerator`.
- **Decorator**: no se toca. Sus secciones llegan por `getExtraSections()`.

## Orden para hacerlo

1. `XmlReport`: copia `JsonReport` y cambia el formato y el tipo de contenido. Añade el `case` en la factoría.
2. `XmlReportAdapter`: primero las matrículas. Escribe un test, pásalo y sigue con las secciones.
3. `ReportGeneratorRouter`, con `@Primary` y `@Component`.

## Trampas

Las tres primeras se han provocado a propósito y los tests de corrección las detectan.

- **`XmlExporter` guarda el texto dentro.** Si es un atributo del adaptador, el segundo informe incluye los datos del
  primero, porque Spring solo crea un adaptador. Hay que hacer `new XmlExporter()` dentro de `generate`.
- **Hay tres `ReportGenerator`.** Sin `@Primary`, Spring no sabe cuál dar a la fachada y la aplicación no arranca
  (`NoUniqueBeanDefinitionException`).
- **Un informe decorado no es un `XmlReport`.** Es un `StatisticsDecorator` que envuelve a un `XmlReport`, así que
  `report instanceof XmlReport` da `false`. Hay que mirar `report.getFormat()`.
- **`XmlExporter` no admite `null`**, y una matrícula sin nota tiene `grade() == null`.
- **Una sección puede ser un `Map` o una lista de `Map`.** Mira qué devuelve `buildSection()` en cada decorador.

## Tres tests de ejemplo

`backend/src/test/java/edu/example/studentperformance/XmlReportAdapterTest.java`:

```java
package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XmlReportAdapterTest {

    private final XmlReportAdapter adapter = new XmlReportAdapter();

    private AcademicReport informe(String estudiante, String asignatura, Double nota) {
        return new XmlReport(1, estudiante, List.of(new EnrollmentRecord(asignatura, "2025/2026", 6, nota)));
    }

    @Test
    void escribeLaMatriculaYLasEstadisticas() {
        String xml = adapter.generate(new StatisticsDecorator(informe("Ana", "Algoritmos", 6.2)));
        assertTrue(xml.contains("<enrollment subject=\"Algoritmos\" course=\"2025/2026\" hours=\"6.0\" grade=\"6.2\"/>"));
        assertTrue(xml.contains("<statistics total_enrollments=\"1\""));
    }

    @Test
    void unaMatriculaSinNotaNoFalla() {
        assertTrue(adapter.generate(informe("Ana", "Redes", null)).contains("grade=\"\""));
    }

    @Test
    void dosInformesSeguidosNoSeMezclan() {
        adapter.generate(informe("Ana", "Algoritmos", 6.2));
        assertFalse(adapter.generate(informe("Bruno", "Redes", 8.0)).contains("Ana"));
    }
}
```

## Cómo justificarlo

«He usado Adapter porque `XmlExporter` no se puede modificar y su interfaz no es la de `ReportGenerator`. La factoría
crea el informe a partir del nombre del formato. El router implementa la misma interfaz, así que la fachada, el
controlador y los decoradores no cambian.»
