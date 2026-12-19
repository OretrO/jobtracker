package fr.jobtracker.controller;

import fr.jobtracker.service.FollowUpService;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {

    private final FollowUpService followUpService;

    public GlobalControllerAdvice(FollowUpService followUpService) {
        this.followUpService = followUpService;
    }

    @InitBinder
    public void trimStrings(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @ModelAttribute("followUpCount")
    public long followUpCount() {
        return followUpService.count();
    }
}
