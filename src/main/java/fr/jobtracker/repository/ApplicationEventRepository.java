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
}
