package fr.jobtracker.config;

import fr.jobtracker.domain.FollowUpPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class FollowUpConfig {

    @Bean
    public FollowUpPolicy followUpPolicy(@Value("${jobtracker.follow-up.delay-days}") int delayDays) {
        return new FollowUpPolicy(delayDays);
    }
}
