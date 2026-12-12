# Comodín: integrar cualquier microservicio Python en Java

La receta que sirve para cualquier microservicio del examen. En los ejemplos, el servicio se llama `nuevo-service`,
escucha en el **8002** y tiene un `POST /calcular`. Cambia los nombres por los del enunciado.

## 0. Leer el contrato (2 minutos)

Al principio del `main.py` que os den (o en `/docs`) está lo que recibe y lo que devuelve. Apunta los **nombres exactos**
de los campos: son los que tendrá que traducir el adaptador.

## 1. Docker Compose

```yaml
  nuevo-service:
    build: ./nuevo-service
    ports:
      - "8002:8002"
```

En `backend` → `environment:`, y **también en `java-test`** (para el test de integración):

```yaml
      NUEVO_SERVICE_HOST: nuevo-service
      NUEVO_SERVICE_PORT: 8002
```

```bash
docker compose up --build -d nuevo-service
```

Prueba el servicio solo en http://localhost:8002/docs («Try it out»). Si aquí no funciona, no sigas con Java.

## 2. Singleton: la URL en `AppConfig`

```java
private final String nuevoServiceUrl;
// en el constructor privado:
nuevoServiceUrl = "http://" + env("NUEVO_SERVICE_HOST", "localhost")
        + ":" + env("NUEVO_SERVICE_PORT", "8002");

public String getNuevoServiceUrl() { return nuevoServiceUrl; }
```

## 3. El cliente (habla "en Python")

```java
@Component
public class NuevoServiceClient {

    private final RestTemplate restTemplate = RestClients.create();
    private final String url = AppConfig.getInstance().getNuevoServiceUrl() + "/calcular";

    @SuppressWarnings("unchecked")
    public Map<String, Object> calcular(Map<String, Object> pythonData) {
        try {
            return restTemplate.postForObject(url, pythonData, Map.class);
        } catch (HttpClientErrorException e) {          // Python respondió 400/422
            throw new BadRequestException("Datos rechazados: " + e.getResponseBodyAsString());
        } catch (RestClientException e) {               // no responde
            throw new ServiceUnavailableException("El servicio nuevo no está disponible");
        }
    }
}
```

## 4. Adapter: Java no ve los nombres de Python

```java
public interface NuevoCalculator {                     // lo que necesita la aplicación
    NuevoResult calcular(NuevoRequest request);         // records con nombres de Java
}

@Component
public class NuevoServiceAdapter implements NuevoCalculator {
    private final NuevoServiceClient client;
    public NuevoServiceAdapter(NuevoServiceClient client) { this.client = client; }

    @Override
    public NuevoResult calcular(NuevoRequest request) {
        Map<String, Object> pythonData = new HashMap<>();
        pythonData.put("nombre_en_python", request.nombreEnJava());     // ida
        Map<String, Object> answer = client.calcular(pythonData);
        return new NuevoResult(((Number) answer.get("valor")).doubleValue());   // vuelta
    }
}
```

> Los números del JSON llegan como `Integer` o `Double` según el valor: convierte con `((Number) x).doubleValue()`.
> Si un campo puede ser `null`, usa `Double` (no `double`).

## 5. Facade + controlador

```java
@Service
public class NuevoFacade {
    // StudentService, EnrollmentService y NuevoCalculator por el constructor
    public NuevoRespuesta calcularParaEstudiante(int studentId) {
        Student student = studentService.getExistingStudent(studentId);       // 404 si no existe
        List<Enrollment> history = enrollmentService.history(studentId);     // sus matrículas
        // ...preparar los datos (p. ej. solo las notas que no son null)...
        NuevoResult result = calculator.calcular(new NuevoRequest(...));
        return new NuevoRespuesta(...);
    }
}

@RestController
@RequestMapping("/api/students")
public class NuevoController {
    // NuevoFacade por el constructor
    @GetMapping("/{id}/nuevo")
    public NuevoRespuesta nuevo(@PathVariable int id) { return facade.calcularParaEstudiante(id); }
}
```

```bash
docker compose up --build -d
```

```bash
curl localhost:8080/api/students/1/nuevo
```

## 6. Otros patrones, según el enunciado

| Si piden… | Modelo en el proyecto |
|---|---|
| Varios tipos o modos → **Factory** (+ clase abstracta) | `ReportFactory`, `AcademicReport` |
| Información opcional en el informe → **Decorator** | `StatisticsDecorator` + un `case` en `AcademicReportFacade.decorate` |
| Varias fórmulas → **Strategy** | `prediction-service/app/predictor/strategies.py` |
| Avisar cuando pase algo → **Observer** | `AcademicEventPublisher`, `NotificationObserver` |

Pon un comentario con el nombre del patrón en cada clase: el profesor lo busca.

## 7. Los dos tests (de la funcionalidad, no del patrón)

**Unitario** (sin Docker): fachada y adaptador reales, cliente simulado. `MockedServices` ya trae a Ana (id 1),
asignaturas, cursos y repositorios simulados.

```java
@Test
void nuevoUsaSoloLasNotasQueExisten() {
    MockedServices app = new MockedServices();
    app.history(app.enrollment(1, app.algoritmos, app.course2025, 6.0, 6.2),
                app.enrollment(2, app.ingles, app.course2025, 2.0, null));
    NuevoServiceClient client = mock(NuevoServiceClient.class);
    when(client.calcular(anyMap())).thenReturn(Map.of("valor", 7.5));
    NuevoFacade facade = new NuevoFacade(app.studentService, app.enrollmentService, new NuevoServiceAdapter(client));

    NuevoRespuesta r = facade.calcularParaEstudiante(1);

    ArgumentCaptor<Map<String, Object>> sent = ArgumentCaptor.forClass(Map.class);
    verify(client).calcular(sent.capture());
    assertEquals(List.of(6.2), sent.getValue().get("notas"));   // lo que se envió
    assertEquals(7.5, r.valor());                                // lo que se devuelve
}
```

**Integración** (con el servicio levantado): adaptador y cliente reales, resultado calculado a mano.

```java
@Test
void javaSeComunicaConElMicroservicioReal() {
    NuevoCalculator calculator = new NuevoServiceAdapter(new NuevoServiceClient());
    NuevoResult result = calculator.calcular(new NuevoRequest(...));
    assertEquals(7.5, result.valor());     // compruébalo antes en /docs
}
```

```bash
docker compose up -d nuevo-service
```

```bash
docker compose run --rm java-test
```

## Errores típicos

- **`localhost` dentro de Docker** es el propio contenedor: en `java-test` y `backend` hay que poner el nombre del servicio.
- Olvidar `--build`: se ejecuta el código viejo.
- Nombres de campos distintos a los de Python → llegan `null` o Python responde 422.
- `double` donde Python puede mandar `null` → `NullPointerException`.
- El test de integración falla si el servicio no está levantado.
