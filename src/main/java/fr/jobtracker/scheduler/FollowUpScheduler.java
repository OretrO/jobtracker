package fr.jobtracker.scheduler;

import fr.jobtracker.service.FollowUpService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FollowUpScheduler {

    private final FollowUpService followUpService;

    public FollowUpScheduler(FollowUpService followUpService) {
        this.followUpService = followUpService;
    }

    @Scheduled(cron = "${jobtracker.follow-up.cron}")
    public void detect() {
        followUpService.detect();
    }
}
