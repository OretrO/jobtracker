package fr.jobtracker.controller;

import fr.jobtracker.service.FollowUpService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/follow-ups")
public class FollowUpController {

    private final FollowUpService followUpService;

    public FollowUpController(FollowUpService followUpService) {
        this.followUpService = followUpService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("followUps", followUpService.list());
        model.addAttribute("delayDays", followUpService.delayDays());
        return "follow-ups/list";
    }

    @PostMapping("/detect")
    public ModelAndView detect() {
        followUpService.detect();
        RedirectView redirect = new RedirectView("/follow-ups", true);
        redirect.setStatusCode(HttpStatus.SEE_OTHER);
        return new ModelAndView(redirect);
    }

    @GetMapping("/{applicationId}/draft")
    public String draft(@PathVariable long applicationId, Model model) {
        model.addAttribute("draft", followUpService.draft(applicationId));
        return "follow-ups/fragments :: draft";
    }

    @PostMapping("/{applicationId}/done")
    public ResponseEntity<Void> done(@PathVariable long applicationId) {
        followUpService.markDone(applicationId);
        return ResponseEntity.ok().build();
    }
}
