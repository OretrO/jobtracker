package fr.jobtracker.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record FollowUpPolicy(int delayDays) {

    public boolean isDue(LocalDate today, ApplicationStatus status, LocalDate lastActivityOn) {
        return status == ApplicationStatus.POSTULEE && !lastActivityOn.isAfter(today.minusDays(delayDays));
    }

    public static LocalDate lastActivityOn(LocalDateTime lastEventAt, LocalDate appliedOn, LocalDateTime createdAt) {
        if (lastEventAt != null) {
            return lastEventAt.toLocalDate();
        }
        return appliedOn != null ? appliedOn : createdAt.toLocalDate();
    }
}
