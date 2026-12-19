package fr.jobtracker.repository;

import fr.jobtracker.domain.Company;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    @Query("""
            select c.id as id, c.name as name, c.sector as sector, c.city as city, count(ct) as contactCount
            from Company c left join c.contacts ct
            group by c.id, c.name, c.sector, c.city
            """)
    List<CompanyRow> findAllRows();

    interface CompanyRow {
        Long getId();

        String getName();

        String getSector();

        String getCity();

        long getContactCount();
    }
}
