package fr.jobtracker.domain;

import static fr.jobtracker.domain.ApplicationStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ApplicationStatusTest {

    private static final Map<ApplicationStatus, List<ApplicationStatus>> ALLOWED = Map.of(
            A_POSTULER, List.of(POSTULEE),
            POSTULEE, List.of(ENTRETIEN, REFUSEE, SANS_REPONSE),
            SANS_REPONSE, List.of(ENTRETIEN, REFUSEE),
            ENTRETIEN, List.of(OFFRE, REFUSEE),
            OFFRE, List.of(ACCEPTEE, REFUSEE),
            ACCEPTEE, List.of(),
            REFUSEE, List.of());

    @Test
    void allowedTransitionsPass() {
        ALLOWED.forEach((from, targets) -> targets.forEach(
                target -> assertThat(from.canTransitionTo(target)).as("%s -> %s", from, target).isTrue()));
    }

    @Test
    void everyOtherTransitionIsRefused() {
        for (ApplicationStatus from : values()) {
            for (ApplicationStatus target : values()) {
                if (!ALLOWED.get(from).contains(target)) {
                    assertThat(from.canTransitionTo(target)).as("%s -> %s", from, target).isFalse();
                }
            }
        }
    }

    @Test
    void everyStatusRefusesAtLeastOneTransition() {
        for (ApplicationStatus from : values()) {
            assertThat(values()).anyMatch(target -> !from.canTransitionTo(target));
        }
    }

    @Test
    void sameStatusIsRefused() {
        for (ApplicationStatus status : values()) {
            assertThat(status.canTransitionTo(status)).as(status.name()).isFalse();
        }
    }

    @Test
    void terminalStatusesHaveNoExit() {
        assertThat(ACCEPTEE.nextStatuses()).isEmpty();
        assertThat(REFUSEE.nextStatuses()).isEmpty();
    }

    @Test
    void nextStatusesMatchTheTable() {
        ALLOWED.forEach((from, targets) -> assertThat(from.nextStatuses()).containsExactlyInAnyOrderElementsOf(targets));
    }
}
