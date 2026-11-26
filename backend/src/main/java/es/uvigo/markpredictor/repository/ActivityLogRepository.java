package es.uvigo.markpredictor.repository;

import es.uvigo.markpredictor.model.ActivityLog;
import org.springframework.stereotype.Component;

import java.util.List;

/** Repositorio del historial de actividad (P8 · HU-03). */
@Component
public class ActivityLogRepository extends JpaRepositoryBase<ActivityLog> {

    public ActivityLogRepository() {
        super(ActivityLog.class);
    }

    public List<ActivityLog> findAllNewestFirst() {
        return entityManager.createQuery(
                "SELECT a FROM ActivityLog a ORDER BY a.createdAt DESC, a.id DESC", ActivityLog.class)
                .getResultList();
    }
}
