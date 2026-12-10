# Simulacros de examen

Tres funcionalidades nuevas para mark-predictor, sin web ni MySQL. Se entrega un fichero que no se puede modificar, hay
que integrarlo sin romper los tests que ya existen y hay que **escribir 2 o 3 tests propios**.

| Simulacro | De qué va | Lenguaje | Dificultad |
|---|---|---|---|
| [0 · Becas](0-ejemplo-resuelto.md) | **Ejemplo ya resuelto**: una sección nueva del informe | Java | Baja |
| [1 · Predicción local](1-prediccion-local/enunciado.md) | Una estrategia de predicción calculada en Java | Java | Media |
| [2 · Informe XML](2-informe-xml/enunciado.md) | Un formato de informe generado en Java | Java | Alta |
| [3 · Tendencia](3-tendencia/enunciado.md) | Una estrategia nueva y una sección nueva del informe | Python y Java | Media |

Son invención nuestra a partir de lo que ha contado el profesor: **no son el examen**. Orden recomendado:

1. [Comodín](comodin.md): la estructura que sirve para cualquier funcionalidad.
2. [Ejemplo de las becas](0-ejemplo-resuelto.md) y [cuatro ejemplos más](ejemplos-resueltos.md), ya resueltos.
3. Los simulacros 1, 2 y 3, sin mirar la solución.

Los simulacros 1, 2 y 3 tienen tres carpetas: `dado` (lo que te dan), `correccion` (tests para comprobar tu solución **al
terminar**) y `solucion`.

## Preparación (una vez, con internet)

Desde la raíz del proyecto. La primera orden guarda las librerías de Java en un volumen de Docker:

```bash
docker run --rm -v maven-examen:/root/.m2 -v "$PWD/backend":/build -w /build maven:3.9-eclipse-temurin-21 mvn -B clean test
```

```bash
python3 -m venv .venv && .venv/bin/pip install -r prediction-service/requirements-dev.txt -r report-service/requirements-dev.txt
```

## Hacer un simulacro

1. Crea una rama y copia el fichero dado. Para el simulacro 1:

```bash
git switch -c practica-1 && cp -R simulacros/1-prediccion-local/dado/. .
```

2. Resuelve el enunciado y escribe tus 2 o 3 tests, sin internet y sin IA.

3. Pasa los tests de Java (esta orden funciona sin internet):

```bash
docker run --rm --network none -v maven-examen:/root/.m2 -v "$PWD/backend":/build -w /build maven:3.9-eclipse-temurin-21 mvn -B -o clean test
```

Y los de Python:

```bash
(cd prediction-service && ../.venv/bin/python -m pytest -q)
```

4. Comprueba que tus tests sirven: rompe a propósito una línea de tu solución y mira si alguno falla. Si no falla
   ninguno, ese test no está comprobando nada. Después deshaz el cambio.

5. Cuando creas que has terminado, añade los tests de corrección y repite el paso 3:

```bash
cp -R simulacros/1-prediccion-local/correccion/. .
```

6. Guarda tu intento en su rama y vuelve a `main`:

```bash
git add backend prediction-service report-service && git commit -m "Práctica 1" && git switch main
```

## Qué tests escribir

Con tres tests se cubre casi todo:

1. **El caso normal**, con números calculados a mano.
2. **El caso límite**: sin notas, una nota `null`, justo en el umbral…
3. **Lo de antes sigue igual**, o el error que te parezca más fácil de cometer.

Dentro de cada test, tres pasos: preparar los datos, llamar al método y comparar con `assertEquals`. El nombre del test
dice qué tiene que pasar. Para no depender de MySQL ni de Python, se usa un objeto falso: una subclase que devuelve lo
que tú quieras, como `FakeClient` en `ReportServiceAdapterTest`.

## Ver la solución

`solucion/solucion.md` la explica, con tres tests de ejemplo, y `solucion/solucion.patch` tiene el código completo. Para
verla funcionando, en una rama nueva con el fichero dado ya copiado:

```bash
git apply simulacros/1-prediccion-local/solucion/solucion.patch
```
