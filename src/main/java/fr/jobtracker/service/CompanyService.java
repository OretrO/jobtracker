package fr.jobtracker.service;

import fr.jobtracker.domain.Company;
import fr.jobtracker.domain.Contact;
import fr.jobtracker.dto.ApplicationSummary;
import fr.jobtracker.dto.CompanyDetail;
import fr.jobtracker.dto.CompanyForm;
import fr.jobtracker.dto.CompanySummary;
import fr.jobtracker.dto.ContactForm;
import fr.jobtracker.dto.ContactView;
import fr.jobtracker.repository.CompanyRepository;
import fr.jobtracker.repository.JobApplicationRepository;
import fr.jobtracker.repository.CompanyRepository.CompanyRow;
import java.text.Collator;
import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompanyService {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");

    private final CompanyRepository companies;
    private final JobApplicationRepository applications;
    private final Clock clock;

    public CompanyService(CompanyRepository companies, JobApplicationRepository applications, Clock clock) {
        this.companies = companies;
        this.applications = applications;
        this.clock = clock;
    }

    /**
     * Case- and accent-insensitive "contains" search on the name. Filtering is done in Java because
     * SQLite's {@code lower()} and {@code LIKE} only fold ASCII letters ("École" would not match "éco").
     */
    public List<CompanySummary> search(String query) {
        Collator collator = Collator.getInstance(Locale.FRENCH);
        return companies.findAllRows().stream()
                .filter(row -> nameMatches(row.getName(), query))
                .sorted(Comparator.comparing(CompanyRow::getName, collator))
                .map(CompanyService::toSummary)
                .toList();
    }

    private static boolean nameMatches(String name, String query) {
        return query == null || normalize(name).contains(normalize(query));
    }

    private static String normalize(String text) {
        return DIACRITICS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD))
                .replaceAll("")
                .toLowerCase(Locale.ROOT);
    }

    public CompanyDetail getDetail(long id) {
        return toDetail(find(id));
    }

    public CompanyForm getForm(long id) {
        Company company = find(id);
        return new CompanyForm(company.getName(), company.getWebsite(), company.getSector(), company.getCity(),
                company.getNotes());
    }

    public List<ContactView> getContacts(long companyId) {
        return toViews(find(companyId).getContacts());
    }

    public void ensureExists(long id) {
        if (!companies.existsById(id)) {
            throw companyNotFound(id);
        }
    }

    @Transactional
    public long create(CompanyForm form) {
        Company company = new Company(form.name(), LocalDateTime.now(clock));
        apply(form, company);
        return companies.save(company).getId();
    }

    @Transactional
    public void update(long id, CompanyForm form) {
        apply(form, find(id));
    }

    @Transactional
    public CompanyDetail addContact(long companyId, ContactForm form) {
        Company company = find(companyId);
        Contact contact = new Contact(company, form.fullName());
        contact.setPosition(form.position());
        contact.setEmail(form.email());
        contact.setPhone(form.phone());
        contact.setLinkedinUrl(form.linkedinUrl());
        company.addContact(contact);
        companies.flush();
        return toDetail(company);
    }

    @Transactional
    public CompanyDetail deleteContact(long companyId, long contactId) {
        Company company = find(companyId);
        Contact contact = company.getContacts().stream()
                .filter(c -> c.getId() == contactId)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Contact " + contactId + " not found in company " + companyId));
        applications.detachContact(contact);
        company.removeContact(contact);
        companies.flush();
        return toDetail(company);
    }

    private Company find(long id) {
        return companies.findById(id).orElseThrow(() -> companyNotFound(id));
    }

    private static NotFoundException companyNotFound(long id) {
        return new NotFoundException("Company " + id + " not found");
    }

    private static void apply(CompanyForm form, Company company) {
        company.setName(form.name());
        company.setWebsite(form.website());
        company.setSector(form.sector());
        company.setCity(form.city());
        company.setNotes(form.notes());
    }

    private static CompanySummary toSummary(CompanyRow row) {
        return new CompanySummary(row.getId(), row.getName(), row.getSector(), row.getCity(), row.getContactCount(),
                row.getApplicationCount());
    }

    private CompanyDetail toDetail(Company company) {
        return new CompanyDetail(company.getId(), company.getName(), company.getWebsite(), company.getSector(),
                company.getCity(), company.getNotes(), toViews(company.getContacts()), applicationsOf(company));
    }

    private List<ApplicationSummary> applicationsOf(Company company) {
        return applications.findByCompanyId(company.getId()).stream()
                .sorted(ApplicationService.DISPLAY_ORDER)
                .map(ApplicationMapper::toSummary)
                .toList();
    }

    private static List<ContactView> toViews(List<Contact> contacts) {
        return contacts.stream()
                .sorted(Comparator.comparing(Contact::getFullName, Collator.getInstance(Locale.FRENCH)))
                .map(CompanyService::toView)
                .toList();
    }

    private static ContactView toView(Contact contact) {
        return new ContactView(contact.getId(), contact.getFullName(), contact.getPosition(), contact.getEmail(),
                contact.getPhone(), contact.getLinkedinUrl());
    }
}
