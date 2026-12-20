package fr.jobtracker.dto;

import java.util.List;

public record FollowUpList(int delayDays, List<FollowUpView> items) {
}
