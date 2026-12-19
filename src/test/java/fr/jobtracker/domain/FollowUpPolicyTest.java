package fr.jobtracker.domain;

import static fr.jobtracker.domain.ApplicationStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class FollowUpPolicyTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-19T09:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate TODAY = LocalDate.now(CLOCK);
    private static final LocalDateTime CREATED = TODAY.minusDays(40).atStartOfDay();

    private final FollowUpPolicy policy = new FollowUpPolicy(10);

    private boolean dueAfter(long days, ApplicationStatus status) {
        return policy.isDue(TODAY, status, TODAY.minusDays(days));
    }

    @Test
    void nineDaysIsNotDue() {
        assertThat(dueAfter(9, POSTULEE)).isFalse();
    }

    @Test
    void tenAndElevenDaysAreDue() {
        assertThat(dueAfter(10, POSTULEE)).isTrue();
        assertThat(dueAfter(11, POSTULEE)).isTrue();
    }

    @Test
    void otherStatusesAreIgnoredEvenWhenOld() {
        for (ApplicationStatus status : values()) {
            if (status != POSTULEE) {
                assertThat(dueAfter(30, status)).as(status.name()).isFalse();
            }
        }
    }

    @Test
    void appliedOnIsUsedWithoutEvent() {
        LocalDate lastActivity = FollowUpPolicy.lastActivityOn(null, TODAY.minusDays(12), CREATED);
        assertThat(policy.isDue(TODAY, POSTULEE, lastActivity)).isTrue();
    }

    @Test
    void recentEventWinsOverOldAppliedOn() {
        LocalDateTime event = TODAY.minusDays(2).atTime(15, 30);
        LocalDate lastActivity = FollowUpPolicy.lastActivityOn(event, TODAY.minusDays(15), CREATED);
        assertThat(policy.isDue(TODAY, POSTULEE, lastActivity)).isFalse();
    }

    @Test
    void createdAtIsTheLastResort() {
        assertThat(FollowUpPolicy.lastActivityOn(null, null, CREATED)).isEqualTo(CREATED.toLocalDate());
    }
}
