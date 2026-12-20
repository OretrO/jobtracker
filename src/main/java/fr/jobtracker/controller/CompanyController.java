package fr.jobtracker.controller;

import fr.jobtracker.dto.CompanyDetail;
import fr.jobtracker.dto.CompanyRequest;
import fr.jobtracker.dto.CompanySummary;
import fr.jobtracker.dto.ContactRequest;
import fr.jobtracker.dto.ContactView;
import fr.jobtracker.dto.Option;
import fr.jobtracker.service.ApplicationService;
import fr.jobtracker.service.CompanyService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;
    private final ApplicationService applicationService;

    public CompanyController(CompanyService companyService, ApplicationService applicationService) {
        this.companyService = companyService;
        this.applicationService = applicationService;
    }

    @GetMapping
    public List<CompanySummary> list(@RequestParam(required = false) String q) {
        return companyService.search(q);
    }

    @GetMapping("/options")
    public List<Option> options() {
        return applicationService.companyOptions();
    }

    @PostMapping
    public ResponseEntity<CompanyDetail> create(@Valid @RequestBody CompanyRequest request) {
        long id = companyService.create(request);
        return ResponseEntity.created(Locations.of("/api/companies/{id}", id)).body(companyService.getDetail(id));
    }

    @GetMapping("/{id}")
    public CompanyDetail detail(@PathVariable long id) {
        return companyService.getDetail(id);
    }

    @PutMapping("/{id}")
    public CompanyDetail update(@PathVariable long id, @Valid @RequestBody CompanyRequest request) {
        companyService.update(id, request);
        return companyService.getDetail(id);
    }

    @GetMapping("/{id}/contacts")
    public List<ContactView> contacts(@PathVariable long id) {
        return companyService.getContacts(id);
    }

    @PostMapping("/{id}/contacts")
    public ResponseEntity<ContactView> addContact(@PathVariable long id, @Valid @RequestBody ContactRequest request) {
        ContactView contact = companyService.addContact(id, request);
        return ResponseEntity.created(Locations.of("/api/companies/{id}/contacts/{contactId}", id, contact.id()))
                .body(contact);
    }

    @DeleteMapping("/{id}/contacts/{contactId}")
    public ResponseEntity<Void> deleteContact(@PathVariable long id, @PathVariable long contactId) {
        companyService.deleteContact(id, contactId);
        return ResponseEntity.noContent().build();
    }
}
