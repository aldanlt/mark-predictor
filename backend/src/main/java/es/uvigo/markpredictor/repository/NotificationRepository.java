package es.uvigo.markpredictor.repository;

import es.uvigo.markpredictor.model.Notification;
import org.springframework.stereotype.Component;

import java.util.List;

/** Repositorio de notificaciones académicas (P8 · HU-03). */
@Component
public class NotificationRepository extends JpaRepositoryBase<Notification> {

    public NotificationRepository() {
        super(Notification.class);
    }

    /** De la más reciente a la más antigua. */
    public List<Notification> findAllNewestFirst() {
        return entityManager.createQuery(
                "SELECT n FROM Notification n ORDER BY n.createdAt DESC, n.id DESC", Notification.class)
                .getResultList();
    }
}
