# Simulacro 3 · Ranking de estudiantes

**Dificultad:** alta · **Tiempo orientativo:** 2 h 30 min · Sin internet ni IA.

Os damos un microservicio Python ya terminado, `ranking-service`, que ordena estudiantes según un criterio.
**No se puede modificar.** Está en [`dado/ranking-service`](dado/ranking-service) y su contrato está al principio de `main.py`:

```
POST http://localhost:8005/ranking/{criterio}        criterio: media, aprobadas u horas
Petición:  {"estudiantes": [{"id": 1, "nombre": "Ana", "notas": [3.5, 6.2, 8.4], "horas": 10}]}
Respuesta: {"criterio": "media", "ranking": [{"posicion": 1, "id": 1, "nombre": "Ana", "valor": 6.03}]}
```

## Parte 1 · Integración con Java (4 puntos)

1. Añade `ranking-service` a `docker-compose.yml` (puerto 8005), levántalo y pruébalo en http://localhost:8005/docs.
2. Crea el endpoint **`GET /api/ranking?criterion=average`**, con `criterion` = `average`, `passed` u `hours`
   (por defecto `average`), que devuelva:

```json
{"criterion": "average", "label": "Nota media",
 "ranking": [{"position": 1, "studentId": 1, "studentName": "Ana Martínez", "value": 6.03}]}
```

   - Entran **todos** los estudiantes, con las notas de sus matrículas que tienen nota.
   - Criterio desconocido → **400**, sin llamar al microservicio. Servicio caído → **503**.

## Parte 2 · Patrones (3 puntos)

- **Singleton**: la dirección del servicio, en `AppConfig`.
- **Clase abstracta + Factory**: un `RankingCriterion` abstracto con una subclase por criterio, que sabe su nombre en
  Java, su nombre en Python y su texto. Una factoría crea el criterio a partir del texto de la petición.
- **Adapter**: interfaz con lo que necesita Java y adaptador que traduce a `estudiantes`, `nombre`, `notas`...
- **Facade**: un único método que elige el criterio, reúne los datos y llama al servicio.

## Parte 3 · Tests (3 puntos)

1. **Unitario** (microservicio simulado con Mockito): por ejemplo, que `passed` llama al criterio `aprobadas` de Python
   con las notas que existen.
2. **De integración** (microservicio real en Docker): por ejemplo, el orden por media de tres estudiantes, uno sin notas.

## Comprobación

```bash
curl "localhost:8080/api/ranking?criterion=hours"
```
→ Bruno López (15 h) primero y Ana Martínez (10 h) después, con los datos de ejemplo.
