package fr.jobtracker.dto;

import fr.jobtracker.domain.ApplicationSource;
import fr.jobtracker.domain.ApplicationStatus;
import fr.jobtracker.domain.ContractType;
import java.time.LocalDate;
import java.util.List;

public record ApplicationDetail(Long id, Long companyId, String companyName, Long contactId, String contactName,
                                String contactEmail, String position, ContractType type, String typeLabel,
                                String offerUrl, LocalDate appliedOn, ApplicationSource source, String sourceLabel,
                                ApplicationStatus status, String statusLabel, List<Option> nextStatuses,
                                boolean followUpDue) {
}
