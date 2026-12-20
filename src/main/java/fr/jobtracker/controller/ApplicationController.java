package fr.jobtracker.controller;

import fr.jobtracker.domain.ApplicationStatus;
import fr.jobtracker.dto.ApplicationDetail;
import fr.jobtracker.dto.ApplicationRequest;
import fr.jobtracker.dto.ApplicationSummary;
import fr.jobtracker.dto.EventRequest;
import fr.jobtracker.dto.EventView;
import fr.jobtracker.dto.StatusChangeRequest;
import fr.jobtracker.service.ApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public List<ApplicationSummary> list(@RequestParam(required = false) String status) {
        return applicationService.list(ApplicationStatus.parse(status).orElse(null));
    }

    @PostMapping
    public ResponseEntity<ApplicationDetail> create(@Valid @RequestBody ApplicationRequest request) {
        long id = applicationService.create(request);
        return ResponseEntity.created(Locations.of("/api/applications/{id}", id))
                .body(applicationService.getDetail(id));
    }

    @GetMapping("/{id}")
    public ApplicationDetail detail(@PathVariable long id) {
        return applicationService.getDetail(id);
    }

    @PutMapping("/{id}")
    public ApplicationDetail update(@PathVariable long id, @Valid @RequestBody ApplicationRequest request) {
        applicationService.update(id, request);
        return applicationService.getDetail(id);
    }

    @PostMapping("/{id}/status")
    public ApplicationDetail changeStatus(@PathVariable long id, @Valid @RequestBody StatusChangeRequest request) {
        return applicationService.changeStatus(id, request.status());
    }

    @GetMapping("/{id}/events")
    public List<EventView> events(@PathVariable long id) {
        return applicationService.timeline(id);
    }

    @PostMapping("/{id}/events")
    public ResponseEntity<EventView> addEvent(@PathVariable long id, @Valid @RequestBody EventRequest request) {
        EventView event = applicationService.addEvent(id, request);
        return ResponseEntity.created(Locations.of("/api/applications/{id}/events/{eventId}", id, event.id()))
                .body(event);
    }
}
