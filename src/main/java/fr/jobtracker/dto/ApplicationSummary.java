package fr.jobtracker.dto;

import fr.jobtracker.domain.ApplicationStatus;
import java.time.LocalDate;

public record ApplicationSummary(Long id, Long companyId, String companyName, String position, String typeLabel,
                                 ApplicationStatus status, String statusLabel, LocalDate appliedOn,
                                 String sourceLabel, boolean followUpDue) {
}
