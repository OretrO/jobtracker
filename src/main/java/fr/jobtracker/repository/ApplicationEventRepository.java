package fr.jobtracker.repository;

import fr.jobtracker.domain.ApplicationEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ApplicationEventRepository extends JpaRepository<ApplicationEvent, Long> {

    List<ApplicationEvent> findByApplicationIdOrderByOccurredAtDescIdDesc(long applicationId);

    @Query("select new fr.jobtracker.repository.LastEvent(e.application.id, max(e.occurredAt)) "
            + "from ApplicationEvent e group by e.application.id")
    List<LastEvent> findLastEvents();

    @Query("select distinct e.application.id from ApplicationEvent e where e.type = fr.jobtracker.domain.EventType.ENTRETIEN "
            + "or (e.type = fr.jobtracker.domain.EventType.CHANGEMENT_STATUT "
            + "and e.toStatus = fr.jobtracker.domain.ApplicationStatus.ENTRETIEN)")
    List<Long> findApplicationIdsWithInterview();
}
