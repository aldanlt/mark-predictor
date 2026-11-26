package es.uvigo.markpredictor.controller;

import es.uvigo.markpredictor.model.ActivityLog;
import es.uvigo.markpredictor.model.Notification;
import es.uvigo.markpredictor.service.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Consulta de notificaciones e historial de actividad (P8 · HU-03). */
@RestController
@RequestMapping("/api")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /** Notificaciones, de la más reciente a la más antigua. */
    @GetMapping("/notifications")
    public List<Notification> notifications() {
        return notificationService.notifications();
    }

    /** Historial de actividad, de lo más reciente a lo más antiguo. */
    @GetMapping("/activity")
    public List<ActivityLog> activity() {
        return notificationService.activity();
    }
}
