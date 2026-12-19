package fr.jobtracker.dto;

import java.util.List;

public record CompanyDetail(Long id, String name, String website, String sector, String city, String notes,
                            List<ContactView> contacts, List<ApplicationSummary> applications) {
}
