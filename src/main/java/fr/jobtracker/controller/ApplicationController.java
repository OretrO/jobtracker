package fr.jobtracker.controller;

import fr.jobtracker.domain.ApplicationSource;
import fr.jobtracker.domain.ApplicationStatus;
import fr.jobtracker.domain.ContractType;
import fr.jobtracker.domain.EventType;
import fr.jobtracker.dto.ApplicationForm;
import fr.jobtracker.dto.EventForm;
import fr.jobtracker.dto.Option;
import fr.jobtracker.dto.StatusChangeForm;
import fr.jobtracker.service.ApplicationService;
import fr.jobtracker.service.BusinessRuleException;
import fr.jobtracker.service.FieldRuleException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Arrays;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/applications")
public class ApplicationController {

    private static final String FORM_VIEW = "applications/form";
    private static final String STATUS_FRAGMENT = "applications/fragments :: status";
    private static final String TIMELINE_FRAGMENT = "applications/fragments :: timeline";
    private static final String INVALID_STATUS_MESSAGE = "Statut invalide.";

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String status, Model model) {
        addRows(status, model);
        model.addAttribute("statuses", Option.allOf(ApplicationStatus.class));
        return "applications/list";
    }

    @GetMapping("/rows")
    public String rows(@RequestParam(required = false) String status, Model model) {
        addRows(status, model);
        return "applications/fragments :: rows";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long companyId, Model model) {
        ApplicationForm form = ApplicationForm.forCompany(companyId);
        model.addAttribute("form", form);
        addFormOptions(form, model);
        return FORM_VIEW;
    }

    @PostMapping
    public ModelAndView create(@Valid @ModelAttribute("form") ApplicationForm form, BindingResult result,
                               Model model) {
        if (!result.hasErrors()) {
            try {
                return seeOther(applicationService.create(form));
            } catch (FieldRuleException e) {
                result.rejectValue(e.field(), "business", e.getMessage());
            }
        }
        return unprocessableForm(form, model);
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("jobApplication", applicationService.getDetail(id));
        addTimeline(id, applicationService.newEventForm(), model);
        return "applications/detail";
    }

    @GetMapping("/{id}/timeline")
    public String timeline(@PathVariable long id, Model model) {
        model.addAttribute("jobApplication", applicationService.getDetail(id));
        addTimeline(id, applicationService.newEventForm(), model);
        return TIMELINE_FRAGMENT;
    }

    @GetMapping("/{id}/info")
    public String info(@PathVariable long id, Model model) {
        model.addAttribute("jobApplication", applicationService.getDetail(id));
        return "applications/fragments :: info";
    }

    @PostMapping("/{id}/events")
    public ModelAndView addEvent(@PathVariable long id, @Valid @ModelAttribute("eventForm") EventForm form,
                                 BindingResult result, Model model) {
        applicationService.ensureExists(id);
        if (!result.hasErrors()) {
            try {
                applicationService.addEvent(id, form);
                form = applicationService.newEventForm();
            } catch (FieldRuleException e) {
                result.rejectValue(e.field(), "business", e.getMessage());
            }
        }
        model.addAttribute("jobApplication", applicationService.getDetail(id));
        addTimeline(id, form, model);
        return new ModelAndView(TIMELINE_FRAGMENT,
                result.hasErrors() ? HttpStatus.UNPROCESSABLE_ENTITY : HttpStatus.OK);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        ApplicationForm form = applicationService.getForm(id);
        model.addAttribute("form", form);
        model.addAttribute("applicationId", id);
        addFormOptions(form, model);
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public ModelAndView update(@PathVariable long id, @Valid @ModelAttribute("form") ApplicationForm form,
                               BindingResult result, Model model) {
        applicationService.ensureExists(id);
        if (!result.hasErrors()) {
            try {
                applicationService.update(id, form);
                return seeOther(id);
            } catch (FieldRuleException e) {
                result.rejectValue(e.field(), "business", e.getMessage());
            }
        }
        model.addAttribute("applicationId", id);
        return unprocessableForm(form, model);
    }

    @PostMapping("/{id}/status")
    public ModelAndView changeStatus(@PathVariable long id,
                                     @Valid @ModelAttribute("statusForm") StatusChangeForm form,
                                     BindingResult result, HttpServletResponse response, Model model) {
        if (result.hasErrors()) {
            return statusRefused(id, INVALID_STATUS_MESSAGE, model);
        }
        try {
            model.addAttribute("jobApplication", applicationService.changeStatus(id, form.status()));
        } catch (BusinessRuleException e) {
            return statusRefused(id, e.getMessage(), model);
        }
        response.setHeader("HX-Trigger", "timeline-changed");
        return new ModelAndView(STATUS_FRAGMENT);
    }

    private ModelAndView statusRefused(long id, String message, Model model) {
        model.addAttribute("jobApplication", applicationService.getDetail(id));
        model.addAttribute("error", message);
        return new ModelAndView(STATUS_FRAGMENT, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    private void addTimeline(long id, EventForm form, Model model) {
        model.addAttribute("events", applicationService.timeline(id));
        model.addAttribute("eventForm", form);
        model.addAttribute("eventTypes", Option.of(Arrays.stream(EventType.values())
                .filter(type -> type != EventType.CHANGEMENT_STATUT)
                .toList()));
    }

    private void addRows(String status, Model model) {
        ApplicationStatus filter = ApplicationStatus.parse(status).orElse(null);
        model.addAttribute("applications", applicationService.list(filter));
        model.addAttribute("status", filter == null ? null : filter.name());
    }

    private void addFormOptions(ApplicationForm form, Model model) {
        model.addAttribute("companies", applicationService.companyOptions());
        model.addAttribute("contacts", applicationService.contactOptions(form.companyId()));
        model.addAttribute("types", Option.allOf(ContractType.class));
        model.addAttribute("sources", Option.allOf(ApplicationSource.class));
    }

    private ModelAndView unprocessableForm(ApplicationForm form, Model model) {
        addFormOptions(form, model);
        return new ModelAndView(FORM_VIEW, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    private static ModelAndView seeOther(long id) {
        RedirectView redirect = new RedirectView("/applications/" + id, true);
        redirect.setStatusCode(HttpStatus.SEE_OTHER);
        return new ModelAndView(redirect);
    }
}
