package fr.jobtracker.dto;

public record CompanySummary(Long id, String name, String sector, String city, long contactCount,
                             long applicationCount) {
}
