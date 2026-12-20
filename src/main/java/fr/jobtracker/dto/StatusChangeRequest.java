package fr.jobtracker.dto;

import fr.jobtracker.domain.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record StatusChangeRequest(@NotNull ApplicationStatus status) {
}
