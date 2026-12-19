package fr.jobtracker.repository;

import java.time.LocalDateTime;

public record LastEvent(Long applicationId, LocalDateTime occurredAt) {}
