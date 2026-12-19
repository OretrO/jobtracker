package fr.jobtracker.domain;

import static fr.jobtracker.domain.ApplicationStatus.*;
import static org.assertj.core.api.Assertions.assertThat;

import fr.jobtracker.domain.StatsCalculator.Candidate;
import java.util.List;
import org.junit.jupiter.api.Test;

class StatsCalculatorTest {

    private static Candidate c(ApplicationStatus status, boolean interview) {
        return new Candidate(status, interview);
    }

    @Test
    void nominalCase() {
        List<Candidate> list = List.of(
                c(POSTULEE, false), c(SANS_REPONSE, false), c(ENTRETIEN, true), c(OFFRE, true));
        assertThat(StatsCalculator.responseRate(list)).isEqualTo(50.0);
        assertThat(StatsCalculator.interviewRate(list)).isEqualTo(50.0);
    }

    @Test
    void noSentApplicationGivesNull() {
        assertThat(StatsCalculator.responseRate(List.of())).isNull();
        assertThat(StatsCalculator.interviewRate(List.of(c(A_POSTULER, false)))).isNull();
    }

    @Test
    void refusedAfterInterviewCountsAsInterview() {
        List<Candidate> list = List.of(c(REFUSEE, true), c(REFUSEE, false), c(POSTULEE, false), c(POSTULEE, false));
        assertThat(StatsCalculator.interviewRate(list)).isEqualTo(25.0);
        assertThat(StatsCalculator.responseRate(list)).isEqualTo(50.0);
    }

    @Test
    void toApplyIsExcludedFromDenominator() {
        List<Candidate> list = List.of(c(A_POSTULER, false), c(A_POSTULER, false), c(ENTRETIEN, true));
        assertThat(StatsCalculator.responseRate(list)).isEqualTo(100.0);
        assertThat(StatsCalculator.interviewRate(list)).isEqualTo(100.0);
    }

    @Test
    void roundsToOneDecimal() {
        List<Candidate> list = List.of(c(ENTRETIEN, true), c(POSTULEE, false), c(POSTULEE, false));
        assertThat(StatsCalculator.responseRate(list)).isEqualTo(33.3);
        assertThat(StatsCalculator.interviewRate(List.of(c(ENTRETIEN, true), c(POSTULEE, false), c(POSTULEE, false),
                c(POSTULEE, false), c(POSTULEE, false), c(POSTULEE, false), c(POSTULEE, false)))).isEqualTo(14.3);
    }
}
