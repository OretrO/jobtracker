package fr.jobtracker.repository;

import fr.jobtracker.domain.Company;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    @Query("""
            select c.id as id, c.name as name, c.sector as sector, c.city as city,
                   (select count(ct) from Contact ct where ct.company = c) as contactCount,
                   (select count(a) from JobApplication a where a.company = c) as applicationCount
            from Company c
            """)
    List<CompanyRow> findAllRows();

    interface CompanyRow {
        Long getId();

        String getName();

        String getSector();

        String getCity();

        long getContactCount();

        long getApplicationCount();
    }
}
