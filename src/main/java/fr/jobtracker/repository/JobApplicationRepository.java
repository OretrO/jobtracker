package fr.jobtracker.repository;

import fr.jobtracker.domain.ApplicationStatus;
import fr.jobtracker.domain.Contact;
import fr.jobtracker.domain.JobApplication;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    @Query("select a from JobApplication a join fetch a.company")
    List<JobApplication> findAllWithCompany();

    @Query("select a from JobApplication a join fetch a.company where a.status = :status")
    List<JobApplication> findByStatusWithCompany(@Param("status") ApplicationStatus status);

    @Query("select a from JobApplication a join fetch a.company where a.company.id = :companyId")
    List<JobApplication> findByCompanyId(@Param("companyId") long companyId);

    @Query("select a from JobApplication a join fetch a.company left join fetch a.contact where a.followUpDue = true")
    List<JobApplication> findFollowUpDue();

    long countByFollowUpDueTrue();

    @Modifying(flushAutomatically = true)
    @Query("update JobApplication a set a.contact = null where a.contact = :contact")
    void detachContact(@Param("contact") Contact contact);
}
