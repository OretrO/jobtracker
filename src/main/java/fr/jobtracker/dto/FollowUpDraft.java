package fr.jobtracker.dto;

public record FollowUpDraft(long applicationId, String to, String subject, String body) {}
