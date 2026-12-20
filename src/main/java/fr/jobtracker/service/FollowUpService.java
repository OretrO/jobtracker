package fr.jobtracker.service;

import fr.jobtracker.domain.ApplicationEvent;
import fr.jobtracker.domain.Contact;
import fr.jobtracker.domain.EventType;
import fr.jobtracker.domain.FollowUpPolicy;
import fr.jobtracker.domain.JobApplication;
import fr.jobtracker.dto.FollowUpDraft;
import fr.jobtracker.dto.FollowUpView;
import fr.jobtracker.repository.ApplicationEventRepository;
import fr.jobtracker.repository.JobApplicationRepository;
import fr.jobtracker.repository.LastEvent;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class FollowUpService {

    private static final String DONE_CONTENT = "Relance envoyée";

    private static final Logger log = LoggerFactory.getLogger(FollowUpService.class);
    private static final DateTimeFormatter DRAFT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final JobApplicationRepository applications;
    private final ApplicationEventRepository events;
    private final FollowUpPolicy policy;
    private final Clock clock;

    public FollowUpService(JobApplicationRepository applications, ApplicationEventRepository events,
                           FollowUpPolicy policy, Clock clock) {
        this.applications = applications;
        this.events = events;
        this.policy = policy;
        this.clock = clock;
    }

    public int delayDays() {
        return policy.delayDays();
    }

    public long count() {
        return applications.countByFollowUpDueTrue();
    }

    @Transactional
    public void detect() {
        LocalDate today = LocalDate.now(clock);
        Map<Long, LocalDateTime> lastEvents = lastEvents();
        int due = 0;
        for (JobApplication application : applications.findAll()) {
            boolean isDue = policy.isDue(today, application.getStatus(), lastActivityOn(application, lastEvents));
            if (isDue && !application.isFollowUpDue()) {
                application.setFollowUpDetectedOn(today);
            }
            application.setFollowUpDue(isDue);
            due += isDue ? 1 : 0;
        }
        log.info("Follow-up detection: {} application(s) to follow up", due);
    }

    public List<FollowUpView> list() {
        LocalDate today = LocalDate.now(clock);
        Map<Long, LocalDateTime> lastEvents = lastEvents();
        return applications.findFollowUpDue().stream()
                .map(a -> toView(a, today, lastActivityOn(a, lastEvents)))
                .sorted(Comparator.comparingLong(FollowUpView::daysSinceLastActivity).reversed()
                        .thenComparing(FollowUpView::applicationId))
                .toList();
    }

    public FollowUpDraft draft(long applicationId) {
        JobApplication a = find(applicationId);
        LocalDate sentOn = a.getAppliedOn() != null ? a.getAppliedOn() : lastActivityOn(a, lastEvents());
        Contact contact = a.getContact();
        String greeting = contact == null ? "Madame, Monsieur" : contact.getFullName();
        String company = a.getCompany().getName();
        String body = String.join("\n\n",
                "Bonjour " + greeting + ",",
                "Je me permets de revenir vers vous concernant ma candidature au poste de %s (%s), envoyée le %s."
                        .formatted(a.getPosition(), a.getType().label().toLowerCase(Locale.FRENCH),
                                DRAFT_DATE.format(sentOn)),
                "Je reste très motivé(e) par cette opportunité et disponible pour un échange.",
                "Cordialement,\n[Votre nom]");
        return new FollowUpDraft(a.getId(), contact == null ? null : contact.getEmail(),
                "Relance – candidature %s chez %s".formatted(a.getPosition(), company), body);
    }

    @Transactional
    public void markDone(long applicationId) {
        JobApplication application = find(applicationId);
        events.save(new ApplicationEvent(application, EventType.EMAIL,
                LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES), DONE_CONTENT));
        application.setFollowUpDue(false);
    }

    private FollowUpView toView(JobApplication a, LocalDate today, LocalDate lastActivityOn) {
        Contact contact = a.getContact();
        return new FollowUpView(a.getId(), a.getCompany().getName(), a.getPosition(),
                contact == null ? null : contact.getFullName(), a.getAppliedOn(), lastActivityOn,
                ChronoUnit.DAYS.between(lastActivityOn, today));
    }

    private Map<Long, LocalDateTime> lastEvents() {
        Map<Long, LocalDateTime> result = new HashMap<>();
        for (LastEvent e : events.findLastEvents()) {
            result.put(e.applicationId(), e.occurredAt());
        }
        return result;
    }

    private static LocalDate lastActivityOn(JobApplication a, Map<Long, LocalDateTime> lastEvents) {
        return FollowUpPolicy.lastActivityOn(lastEvents.get(a.getId()), a.getAppliedOn(), a.getCreatedAt());
    }

    private JobApplication find(long id) {
        return applications.findById(id)
                .orElseThrow(() -> new NotFoundException("Application " + id + " not found"));
    }
}
