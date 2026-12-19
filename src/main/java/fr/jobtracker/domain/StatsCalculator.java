package fr.jobtracker.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public final class StatsCalculator {

    private static final Set<ApplicationStatus> RESPONDED = EnumSet.of(
            ApplicationStatus.ENTRETIEN, ApplicationStatus.OFFRE, ApplicationStatus.ACCEPTEE, ApplicationStatus.REFUSEE);

    public record Candidate(ApplicationStatus status, boolean hadInterview) {}

    private StatsCalculator() {
    }

    public static Double responseRate(List<Candidate> candidates) {
        return rate(candidates, c -> RESPONDED.contains(c.status()));
    }

    public static Double interviewRate(List<Candidate> candidates) {
        return rate(candidates, Candidate::hadInterview);
    }

    private static Double rate(List<Candidate> candidates, Predicate<Candidate> matches) {
        List<Candidate> sent = candidates.stream().filter(c -> c.status() != ApplicationStatus.A_POSTULER).toList();
        if (sent.isEmpty()) {
            return null;
        }
        long hits = sent.stream().filter(matches).count();
        return BigDecimal.valueOf(hits * 100.0 / sent.size()).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
