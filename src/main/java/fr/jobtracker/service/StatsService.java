package fr.jobtracker.service;

import fr.jobtracker.domain.ApplicationSource;
import fr.jobtracker.domain.ApplicationStatus;
import fr.jobtracker.domain.JobApplication;
import fr.jobtracker.domain.StatsCalculator;
import fr.jobtracker.domain.StatsCalculator.Candidate;
import fr.jobtracker.dto.LabelCount;
import fr.jobtracker.dto.StatsView;
import fr.jobtracker.repository.ApplicationEventRepository;
import fr.jobtracker.repository.JobApplicationRepository;
import java.time.Clock;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StatsService {

    private static final int MONTHS = 12;
    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("MMM yyyy", Locale.FRENCH);

    private final JobApplicationRepository applications;
    private final ApplicationEventRepository events;
    private final Clock clock;

    public StatsService(JobApplicationRepository applications, ApplicationEventRepository events, Clock clock) {
        this.applications = applications;
        this.events = events;
        this.clock = clock;
    }

    public StatsView compute() {
        List<JobApplication> all = applications.findAll();
        Set<Long> interviewed = Set.copyOf(events.findApplicationIdsWithInterview());
        List<Candidate> candidates = all.stream()
                .map(a -> new Candidate(a.getStatus(), interviewed.contains(a.getId())))
                .toList();
        return new StatsView(all.size(), byStatus(all), byMonth(all),
                StatsCalculator.responseRate(candidates), StatsCalculator.interviewRate(candidates), bySource(all));
    }

    private List<LabelCount> byStatus(List<JobApplication> all) {
        Map<ApplicationStatus, Long> counts = new EnumMap<>(ApplicationStatus.class);
        all.forEach(a -> counts.merge(a.getStatus(), 1L, Long::sum));
        return Stream.of(ApplicationStatus.values())
                .map(s -> new LabelCount(s.label(), counts.getOrDefault(s, 0L)))
                .toList();
    }

    private List<LabelCount> byMonth(List<JobApplication> all) {
        Map<YearMonth, Long> counts = all.stream()
                .filter(a -> a.getAppliedOn() != null)
                .collect(Collectors.groupingBy(a -> YearMonth.from(a.getAppliedOn()), Collectors.counting()));
        YearMonth current = YearMonth.now(clock);
        return IntStream.rangeClosed(1 - MONTHS, 0)
                .mapToObj(current::plusMonths)
                .map(m -> new LabelCount(MONTH_LABEL.format(m), counts.getOrDefault(m, 0L)))
                .toList();
    }

    private List<LabelCount> bySource(List<JobApplication> all) {
        Map<ApplicationSource, Long> counts = all.stream()
                .collect(Collectors.groupingBy(JobApplication::getSource, Collectors.counting()));
        return counts.entrySet().stream()
                .map(e -> new LabelCount(e.getKey().label(), e.getValue()))
                .sorted(Comparator.comparingLong(LabelCount::count).reversed().thenComparing(LabelCount::label))
                .toList();
    }
}
