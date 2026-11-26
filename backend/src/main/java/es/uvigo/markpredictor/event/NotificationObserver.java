package es.uvigo.markpredictor.event;

import es.uvigo.markpredictor.model.Notification;
import es.uvigo.markpredictor.repository.NotificationRepository;
import org.springframework.stereotype.Component;

/** Observador 1: guarda cada evento como notificación en MySQL para verla en la web. */
@Component
public class NotificationObserver implements AcademicEventObserver {

    private final NotificationRepository notificationRepository;

    public NotificationObserver(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void onEvent(AcademicEvent event) {
        Notification notification = new Notification();
        notification.setType(event.type());
        notification.setStudentId(event.studentId());
        notification.setStudentName(event.studentName());
        notification.setDescription(event.description());
        notification.setSubject(event.subject());
        notification.setCourse(event.course());
        notification.setGrade(event.grade());
        notification.setCreatedAt(event.date());
        notificationRepository.save(notification);
    }
}
