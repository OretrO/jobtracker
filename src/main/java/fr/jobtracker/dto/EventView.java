package fr.jobtracker.dto;

import fr.jobtracker.domain.EventType;
import java.time.LocalDateTime;

public record EventView(Long id, EventType type, String typeLabel, LocalDateTime occurredAt, String content,
                        String fromStatusLabel, String toStatusLabel) {
}
