package fr.jobtracker.controller;

import fr.jobtracker.dto.CountView;
import fr.jobtracker.dto.FollowUpDraft;
import fr.jobtracker.dto.FollowUpList;
import fr.jobtracker.service.FollowUpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/follow-ups")
public class FollowUpController {

    private final FollowUpService followUpService;

    public FollowUpController(FollowUpService followUpService) {
        this.followUpService = followUpService;
    }

    @GetMapping
    public FollowUpList list() {
        return new FollowUpList(followUpService.delayDays(), followUpService.list());
    }

    @GetMapping("/count")
    public CountView count() {
        return new CountView(followUpService.count());
    }

    @PostMapping("/detect")
    public FollowUpList detect() {
        followUpService.detect();
        return list();
    }

    @GetMapping("/{applicationId}/draft")
    public FollowUpDraft draft(@PathVariable long applicationId) {
        return followUpService.draft(applicationId);
    }

    @PostMapping("/{applicationId}/done")
    public ResponseEntity<Void> done(@PathVariable long applicationId) {
        followUpService.markDone(applicationId);
        return ResponseEntity.noContent().build();
    }
}
