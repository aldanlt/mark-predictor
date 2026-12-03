# Simulacro 2 · Informe en XML

La universidad exige poder exportar el historial de un estudiante en XML. Se dispone de un generador escrito en Java
(`external/XmlExporter.java`). El XML tiene que generarse **en Java**; CSV y JSON se siguen generando en Python.

## Se entrega

`external/XmlExporter.java`. **No se puede modificar.**

## Se pide

1. El formato `xml` en `ReportFactory`, con una clase `XmlReport`. Su tipo de contenido es
   `application/xml; charset=UTF-8`.
2. Una clase `XmlReportAdapter`, con constructor sin parámetros, que sea un `ReportGenerator` y use `XmlExporter`:
   - Un elemento `enrollment` por matrícula, con los atributos `subject`, `course`, `hours` y `grade`, en ese orden.
     Si no hay nota, `grade` queda vacío.
   - Después, las secciones de los decoradores. Cada sección es un elemento con su nombre (`statistics`, `summary`…) y
     sus datos como atributos. Si la sección es una lista, como `predictions`, va un elemento por fila.
3. Una clase `ReportGeneratorRouter`, con constructor `(ReportServiceAdapter, XmlReportAdapter)`, que sea un
   `ReportGenerator` y decida quién genera cada informe.
4. `AcademicReportFacade` **no se modifica**.

Resultado para un estudiante con una matrícula:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<report owner="Ana">
  <enrollment subject="Algoritmos" course="2025/2026" hours="6.0" grade="6.2"/>
</report>
```

## Condiciones

- Todos los tests que ya existían tienen que seguir pasando.
- Escribe **2 o 3 tests propios** para la funcionalidad nueva, sin base de datos y sin llamar a Python.
- La aplicación tiene que seguir arrancando.
- Explica en dos o tres frases qué patrones has usado y por qué.
