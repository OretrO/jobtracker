package fr.jobtracker.dto;

import fr.jobtracker.domain.EventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record EventRequest(
        @NotNull EventType type,
        @NotNull LocalDateTime occurredAt,
        @NotBlank @Size(max = 2000) String content) {
}
