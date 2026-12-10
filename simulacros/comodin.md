# Comodín: la misma estructura para cualquier funcionalidad

Casi cualquier ejercicio de «te damos esto, intégralo» es lo mismo:

```
nuestros datos → [ proteger → traducir → LLAMAR a lo dado → traducir ] → nuestro resultado
                 └──────────────── una clase nueva ─────────────────┘
                                         ↑
                        se conecta con UNA línea en el proyecto
```

Lo que cambia de un ejercicio a otro es **dónde se conecta** y **qué hay que traducir**.

## Los 5 pasos

1. **Lee lo que te dan.** Apunta qué recibe, qué devuelve, en qué unidades y qué no admite.
2. **Elige el enganche** con la tabla de abajo.
3. **Escribe la clase nueva** con la plantilla.
4. **Conéctala.**
5. **Escribe 3 tests**, pasa todos y justifica el patrón.

## Dónde se conecta

| Si lo que piden… | | Tu clase | La línea que la conecta | Copia de | Patrón |
|---|---|---|---|---|---|
| Calcula la predicción de otra forma | A | `class X(EstrategiaPrediccion)` | `"x": X(),` en `ESTRATEGIAS` | `PrediccionPorHistorial` | Strategy |
| Añade información al informe | B | `X extends ReportDecorator` | `case "x" -> new X(report);` en `AcademicReportFacade` | `StatisticsDecorator` | Decorator |
| Es otro formato de informe | C | `X extends AcademicReport` y una función en Python | `case "x" -> new X(...);` en `ReportFactory` y `"x": (funcion, "tipo"),` en `FORMATOS` | `JsonReport` y `generar_json` | Factory |
| Reacciona cuando se matricula o se pone una nota | D | `X implements AcademicEventObserver` | Ninguna: basta `@Component` | `NotificationObserver` | Observer |
| No encaja en nada de lo anterior | E | Interfaz nueva y `X implements` esa interfaz | Un servicio que la use y un controlador | `ReportGenerator` y `ReportServiceAdapter` | Adapter |

**Dónde están:** `ESTRATEGIAS` en `prediction-service/app/main.py`, `FORMATOS` en `report-service/main.py` y todo lo de Java en
una sola carpeta, `backend/src/main/java/edu/example/studentperformance/`.

**Dónde va el fichero que te dan:**

| Fichero | Carpeta | Cómo se usa |
|---|---|---|
| `.java` | La misma carpeta que el resto | Sin `import`: es el mismo paquete. Si trae otro `package`, hay que importarlo |
| `.py` de predicción | `prediction-service/app/` | `from .fichero import Clase` (**con punto**) |
| `.py` de informes | `report-service/` | `from fichero import Clase` (sin punto) |

**Si es una predicción pero te dan una clase Java**, no puede ir en Python: es el enganche E. El
[simulacro 1](1-prediccion-local/enunciado.md) practica justo ese caso.

Si además lo dado tiene otros nombres, tipos o unidades, tu clase **también es un Adapter**. Dilo al justificarlo.

## Plantilla en Java

Rellena los huecos `____`:

```java
package edu.example.studentperformance;

@Component                                        // enganches D y E; en B y C no, porque se crean con new
public class ____ implements ____ {               // o "extends ReportDecorator"

    private final ClaseDada dada = new ClaseDada();   // si guarda datos dentro, créala en el método

    @Override
    public ____ metodo(____ datos) {
        // 1. Proteger: ¿qué no admite la clase dada?
        if (____) {
            return ____;
        }
        // 2. Traducir la entrada: nombres, tipos, unidades
        ____ entrada = ____;
        // 3. Llamar
        ____ respuesta = dada.suMetodo(entrada);
        // 4. Traducir la salida
        return ____;
    }
}
```

Para un decorador, los 4 pasos van dentro de `buildSection()`.

## Plantilla en Python

```python
class ____(EstrategiaPrediccion):

    def __init__(self):
        self.dada = ClaseDada()

    def calcular(self, datos):
        notas = datos.grades or [5]                         # 1. proteger: puede no haber notas
        entrada = ____                                      # 2. traducir la entrada
        respuesta = self.dada.su_metodo(entrada)            # 3. llamar
        base = ____                                         # 4. traducir la salida, a 0-10
        return {"base": base, "coefficient": 1.0, "predicted_grade": limitar(base)}
```

## Plantilla de los tests

La misma que usa el profesor: preparar, ejecutar y verificar.

```java
class ____Test {

    @Test
    void casoNormal() {
        // Preparación
        ____ objeto = new ____();
        // Ejecución
        ____ resultado = objeto.metodo(____);
        // Verificación: el valor esperado, calculado a mano
        assertEquals(____, resultado);
    }

    @Test
    void casoLimite() { }          // sin notas, nota null, justo en el umbral

    @Test
    void elErrorMasFacil() { }     // otra escala, redondeo, o que lo de antes siga igual
}
```

**Si la clase necesita MySQL o Python, se sustituye** por un objeto simulado, como en `StudentPredictionTest`:

```java
PredictionClient python = mock(PredictionClient.class);
when(python.requestPrediction(5.0)).thenReturn(7.5);   // "cuando te pidan esto, responde esto"
```

## Qué suele haber que traducir

| Nuestro proyecto | Lo dado puede usar | Conversión |
|---|---|---|
| Notas y predicciones de 0 a 10 | 0 a 100 | `* 10` a la ida, `/ 10` a la vuelta |
| Horas por semana | Minutos, u horas al día | `* 60`, o `/ 7` |
| `List<Double>` | `double[]` | Un bucle `for` |
| Nota `null` (sin calificar) | No lo admite | Saltarla con un `if` |
| Un texto o un objeto | Un código: `0`, `1`, `-1`, `"A"` | Un array, un `if` o un diccionario |
| Lista de notas vacía | Lanza una excepción | Usar un valor por defecto o devolver `SIN DATOS` |

## Cómo justificarlo

> «He usado **[patrón]** porque **[qué cambia]**: es [otra forma de calcular / información opcional / otro formato / una
> reacción a un evento]. La clase dada no se puede modificar y trabaja con **[sus datos]**, así que mi clase la adapta a
> **[los nuestros]**. El resto del proyecto solo conoce **[interfaz o clase base]**, por eso no ha cambiado.»

## Enunciados que encajan con este proyecto

Son suposiciones, no una filtración. Los marcados con ✅ están resueltos en [ejemplos-resueltos.md](ejemplos-resueltos.md).

| Enunciado | Enganche |
|---|---|
| ✅ Predecir con un motor de reglas que devuelve letras | A |
| Combinar varias estrategias y devolver la media | A |
| ✅ Añadir al informe las notas en el sistema de EE. UU. | B |
| Añadir al informe el riesgo de abandono o una recomendación de horas de estudio | B |
| Añadir al informe la posición del estudiante en su curso | B |
| ✅ Exportar el informe en Markdown | C |
| Exportar el informe en XML, HTML o texto | C |
| Avisar al tutor cuando hay un suspenso | D |
| ✅ Calcular qué nota necesita para llegar a una media | E |
| Comparar a dos estudiantes | E |
