package es.uvigo.markpredictor.event;

import es.uvigo.markpredictor.external.ServicioCorreo;
import es.uvigo.markpredictor.model.EventType;
import org.springframework.stereotype.Component;

/**
 * PATRÓN ADAPTER + OBSERVER.
 * El publicador solo sabe llamar a onEvent(AcademicEvent); ServicioCorreo solo sabe
 * enviarCorreo(destinatario, asunto, cuerpo). Esta clase traduce una cosa a la otra.
 * Con @Component, Spring la añade sola a la lista de observadores de AcademicEventPublisher.
 */
@Component
public class CorreoObserver implements AcademicEventObserver {

    private final ServicioCorreo servicioCorreo;   // la clase adaptada (no se modifica)

    /** El que usa Spring. */
    public CorreoObserver() {
        this(new ServicioCorreo());
    }

    /** El que usan los tests, para pasar un ServicioCorreo falso. */
    CorreoObserver(ServicioCorreo servicioCorreo) {
        this.servicioCorreo = servicioCorreo;
    }

    @Override
    public void onEvent(AcademicEvent event) {
        // Solo interesa avisar cuando se registra un suspenso
        if (event.type() != EventType.CALIFICACION_REGISTRADA || event.grade() == null || event.grade() >= 5) {
            return;
        }
        String asunto = "Suspenso de " + event.studentName();
        String cuerpo = event.subject() + " (" + event.course() + "): " + event.grade();
        servicioCorreo.enviarCorreo("tutoria@uvigo.es", asunto, cuerpo);
    }
}
