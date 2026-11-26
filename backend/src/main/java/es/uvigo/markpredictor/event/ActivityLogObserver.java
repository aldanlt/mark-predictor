package es.uvigo.markpredictor.event;

import es.uvigo.markpredictor.model.ActivityLog;
import es.uvigo.markpredictor.repository.ActivityLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Observador 2: mantiene el historial de actividad (qué operación se hizo y cuándo).
 * Lo guarda en MySQL y también lo escribe en el log del backend.
 */
@Component
public class ActivityLogObserver implements AcademicEventObserver {

    private static final Logger log = LoggerFactory.getLogger(ActivityLogObserver.class);

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogObserver(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @Override
    public void onEvent(AcademicEvent event) {
        String message = event.studentName() + ": " + event.description();

        ActivityLog entry = new ActivityLog();
        entry.setOperation(event.type().name());
        entry.setStudentId(event.studentId());
        entry.setMessage(message);
        entry.setCreatedAt(event.date());
        activityLogRepository.save(entry);

        log.info("[ACTIVIDAD] {} - {}", event.type(), message);
    }
}
