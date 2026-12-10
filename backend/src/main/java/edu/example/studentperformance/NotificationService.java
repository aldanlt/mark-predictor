package edu.example.studentperformance;

import org.springframework.stereotype.Service;

import java.util.List;

/** Consulta de notificaciones e historial de actividad (P8 · HU-03). */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ActivityLogRepository activityLogRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               ActivityLogRepository activityLogRepository) {
        this.notificationRepository = notificationRepository;
        this.activityLogRepository = activityLogRepository;
    }

    public List<Notification> notifications() {
        return notificationRepository.findAllNewestFirst();
    }

    public List<ActivityLog> activity() {
        return activityLogRepository.findAllNewestFirst();
    }
}
