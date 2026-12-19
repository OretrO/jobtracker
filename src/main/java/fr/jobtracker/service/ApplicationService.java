package fr.jobtracker.service;

import fr.jobtracker.domain.ApplicationEvent;
import fr.jobtracker.domain.ApplicationStatus;
import fr.jobtracker.domain.Company;
import fr.jobtracker.domain.Contact;
import fr.jobtracker.domain.EventType;
import fr.jobtracker.domain.JobApplication;
import fr.jobtracker.dto.ApplicationDetail;
import fr.jobtracker.dto.ApplicationForm;
import fr.jobtracker.dto.ApplicationSummary;
import fr.jobtracker.dto.ContactView;
import fr.jobtracker.dto.EventForm;
import fr.jobtracker.dto.EventView;
import fr.jobtracker.dto.Option;
import fr.jobtracker.repository.ApplicationEventRepository;
import fr.jobtracker.repository.CompanyRepository;
import fr.jobtracker.repository.JobApplicationRepository;
import java.text.Collator;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ApplicationService {

    static final Comparator<JobApplication> DISPLAY_ORDER = Comparator
            .comparing(JobApplication::getAppliedOn, Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(JobApplication::getCreatedAt, Comparator.reverseOrder())
            .thenComparing(JobApplication::getId, Comparator.reverseOrder());

    private final JobApplicationRepository applications;
    private final ApplicationEventRepository events;
    private final CompanyRepository companies;
    private final Clock clock;

    public ApplicationService(JobApplicationRepository applications, ApplicationEventRepository events,
                              CompanyRepository companies, Clock clock) {
        this.applications = applications;
        this.events = events;
        this.companies = companies;
        this.clock = clock;
    }

    public List<ApplicationSummary> list(ApplicationStatus status) {
        List<JobApplication> found = status == null
                ? applications.findAllWithCompany()
                : applications.findByStatusWithCompany(status);
        return found.stream().sorted(DISPLAY_ORDER).map(ApplicationMapper::toSummary).toList();
    }

    public ApplicationDetail getDetail(long id) {
        return ApplicationMapper.toDetail(find(id));
    }

    public ApplicationForm getForm(long id) {
        return ApplicationMapper.toForm(find(id));
    }

    public void ensureExists(long id) {
        if (!applications.existsById(id)) {
            throw applicationNotFound(id);
        }
    }

    public List<Option> companyOptions() {
        Collator collator = Collator.getInstance(Locale.FRENCH);
        return companies.findAll().stream()
                .sorted(Comparator.comparing(Company::getName, collator))
                .map(c -> new Option(String.valueOf(c.getId()), c.getName()))
                .toList();
    }

    public List<ContactView> contactOptions(Long companyId) {
        if (companyId == null) {
            return List.of();
        }
        return companies.findById(companyId)
                .map(company -> company.getContacts().stream()
                        .sorted(Comparator.comparing(Contact::getFullName, Collator.getInstance(Locale.FRENCH)))
                        .map(c -> new ContactView(c.getId(), c.getFullName(), c.getPosition(), c.getEmail(),
                                c.getPhone(), c.getLinkedinUrl()))
                        .toList())
                .orElse(List.of());
    }

    @Transactional
    public long create(ApplicationForm form) {
        Company company = findCompany(form);
        JobApplication application = new JobApplication(company, LocalDateTime.now(clock));
        apply(form, company, application);
        return applications.save(application).getId();
    }

    @Transactional
    public void update(long id, ApplicationForm form) {
        JobApplication application = find(id);
        apply(form, findCompany(form), application);
    }

    @Transactional
    public ApplicationDetail changeStatus(long id, ApplicationStatus target) {
        JobApplication application = find(id);
        ApplicationStatus current = application.getStatus();
        if (!current.canTransitionTo(target)) {
            throw new BusinessRuleException("Transition impossible : « %s » → « %s ».".formatted(current.label(), target.label()));
        }
        application.setStatus(target);
        application.setFollowUpDue(false);
        events.save(ApplicationEvent.statusChange(application, current, target, LocalDateTime.now(clock)));
        if (target == ApplicationStatus.POSTULEE && application.getAppliedOn() == null) {
            application.setAppliedOn(LocalDate.now(clock));
        }
        return ApplicationMapper.toDetail(application);
    }

    public List<EventView> timeline(long id) {
        ensureExists(id);
        return events.findByApplicationIdOrderByOccurredAtDescIdDesc(id).stream()
                .map(ApplicationMapper::toEventView)
                .toList();
    }

    public EventForm newEventForm() {
        return new EventForm(null, LocalDateTime.now(clock).truncatedTo(ChronoUnit.MINUTES), null);
    }

    @Transactional
    public void addEvent(long id, EventForm form) {
        JobApplication application = find(id);
        if (form.type() == EventType.CHANGEMENT_STATUT) {
            throw new FieldRuleException("type", "Ce type d'événement est créé automatiquement.");
        }
        events.save(new ApplicationEvent(application, form.type(), form.occurredAt(), form.content()));
        application.setFollowUpDue(false);
    }

    private Company findCompany(ApplicationForm form) {
        return companies.findById(form.companyId())
                .orElseThrow(() -> new FieldRuleException("companyId", "Cette entreprise n'existe pas."));
    }

    private void apply(ApplicationForm form, Company company, JobApplication application) {
        application.setCompany(company);
        application.setContact(findContact(company, form.contactId()));
        application.setPosition(form.position());
        application.setType(form.type());
        application.setOfferUrl(form.offerUrl());
        application.setAppliedOn(form.appliedOn());
        application.setSource(form.source());
    }

    private static Contact findContact(Company company, Long contactId) {
        if (contactId == null) {
            return null;
        }
        return company.getContacts().stream()
                .filter(c -> c.getId().equals(contactId))
                .findFirst()
                .orElseThrow(() -> new FieldRuleException("contactId",
                        "Ce contact n'appartient pas à l'entreprise sélectionnée."));
    }

    private JobApplication find(long id) {
        return applications.findById(id).orElseThrow(() -> applicationNotFound(id));
    }

    private static NotFoundException applicationNotFound(long id) {
        return new NotFoundException("Application " + id + " not found");
    }
}
