package fr.jobtracker.dto;

import java.time.LocalDate;

public record FollowUpView(long applicationId, String companyName, String position, String contactName,
                           LocalDate appliedOn, LocalDate lastActivityOn, long daysSinceLastActivity) {}
