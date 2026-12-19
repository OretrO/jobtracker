package fr.jobtracker.repository;

import fr.jobtracker.domain.ApplicationEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationEventRepository extends JpaRepository<ApplicationEvent, Long> {

    List<ApplicationEvent> findByApplicationIdOrderByOccurredAtDescIdDesc(long applicationId);
}
