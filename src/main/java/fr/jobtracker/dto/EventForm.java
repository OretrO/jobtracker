package fr.jobtracker.dto;

import fr.jobtracker.domain.EventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public record EventForm(
        @NotNull EventType type,
        @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime occurredAt,
        @NotBlank @Size(max = 2000) String content) {

    public static EventForm empty() {
        return new EventForm(null, null, null);
    }
}
