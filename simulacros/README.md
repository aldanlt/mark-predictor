# Simulacros de examen

Mismo formato que el examen real: **os dan un microservicio Python terminado** y hay que:

| Parte | Puntos |
|---|---|
| 1. Levantarlo en Docker y conectarlo a Java (endpoint nuevo) | 4 |
| 2. Aplicar patrones de diseño | 3 |
| 3. Dos tests de la funcionalidad: **uno unitario y otro de integración** | 3 |

| Simulacro | Microservicio | Patrones | Dificultad |
|---|---|---|---|
| [1 · Riesgo de abandono](1-riesgo/enunciado.md) | `risk-service` (8003) | Singleton, Adapter, Facade | Baja |
| [2 · Recomendación de horas](2-recomendaciones/enunciado.md) | `recommendation-service` (8004) | Singleton, Adapter, Decorator | Media |
| [3 · Ranking](3-ranking/enunciado.md) | `ranking-service` (8005) | Singleton, clase abstracta, Factory, Adapter, Facade | Alta |

Son invención nuestra a partir de lo que ha contado el profesor: **no son el examen**. Antes, lee el
[comodín](comodin.md): la receta que sirve para cualquier microservicio.

Cada simulacro tiene `dado/` (el microservicio que os dan) y `solucion/` (la explicación y un `.patch` con la solución
completa, comprobada con Docker de punta a punta).

## Hacer un simulacro

Desde la raíz del proyecto (ejemplo con el 1):

```bash
git switch -c practica-1 && cp -R simulacros/1-riesgo/dado/. . && git add -A && git commit -m "Servicio dado"
```

```bash
docker compose up --build -d
```

```bash
python3 scripts/seed_demo.py
```

Resuelve el enunciado sin mirar la solución, sin internet y sin IA. Para comprobar:

```bash
docker compose up --build -d
```

```bash
docker compose run --rm java-test
```

Y el `curl` de la sección «Comprobación» del enunciado. Para ver si tus tests sirven, rompe a propósito una línea de tu
solución: alguno tiene que fallar.

Al terminar, compara con `solucion/solucion.md` y vuelve a `main`:

```bash
git add -A && git commit -m "Práctica 1" && git switch main
```
