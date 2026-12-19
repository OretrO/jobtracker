package fr.jobtracker.controller;

import fr.jobtracker.dto.CompanyForm;
import fr.jobtracker.dto.ContactForm;
import fr.jobtracker.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

@Controller
@RequestMapping("/companies")
public class CompanyController {

    private static final String FORM_VIEW = "companies/form";
    private static final String CONTACTS_FRAGMENT = "companies/fragments :: contacts";

    private final CompanyService companyService;

    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        addSearchResults(q, model);
        return "companies/list";
    }

    @GetMapping("/rows")
    public String rows(@RequestParam(required = false) String q, Model model) {
        addSearchResults(q, model);
        return "companies/fragments :: rows";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", CompanyForm.empty());
        return FORM_VIEW;
    }

    @PostMapping
    public ModelAndView create(@Valid @ModelAttribute("form") CompanyForm form, BindingResult result) {
        if (result.hasErrors()) {
            return unprocessable(FORM_VIEW);
        }
        return seeOther(companyService.create(form));
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("company", companyService.getDetail(id));
        model.addAttribute("contactForm", ContactForm.empty());
        return "companies/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        model.addAttribute("form", companyService.getForm(id));
        model.addAttribute("companyId", id);
        return FORM_VIEW;
    }

    @PostMapping("/{id}")
    public ModelAndView update(@PathVariable long id, @Valid @ModelAttribute("form") CompanyForm form,
                               BindingResult result, Model model) {
        companyService.ensureExists(id);
        if (result.hasErrors()) {
            model.addAttribute("companyId", id);
            return unprocessable(FORM_VIEW);
        }
        companyService.update(id, form);
        return seeOther(id);
    }

    @PostMapping("/{id}/contacts")
    public ModelAndView addContact(@PathVariable long id, @Valid @ModelAttribute("contactForm") ContactForm form,
                                   BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("company", companyService.getDetail(id));
            return unprocessable(CONTACTS_FRAGMENT);
        }
        model.addAttribute("company", companyService.addContact(id, form));
        model.addAttribute("contactForm", ContactForm.empty());
        return new ModelAndView(CONTACTS_FRAGMENT);
    }

    @DeleteMapping("/{id}/contacts/{contactId}")
    public String deleteContact(@PathVariable long id, @PathVariable long contactId, Model model) {
        model.addAttribute("company", companyService.deleteContact(id, contactId));
        model.addAttribute("contactForm", ContactForm.empty());
        return CONTACTS_FRAGMENT;
    }

    @GetMapping("/{id}/contacts/options")
    public String contactOptions(@PathVariable long id, Model model) {
        model.addAttribute("contacts", companyService.getContacts(id));
        return "companies/fragments :: contact-options";
    }

    private void addSearchResults(String q, Model model) {
        model.addAttribute("companies", companyService.search(q));
        model.addAttribute("q", q);
    }

    private static ModelAndView unprocessable(String view) {
        return new ModelAndView(view, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    private static ModelAndView seeOther(long id) {
        RedirectView redirect = new RedirectView("/companies/" + id, true);
        redirect.setStatusCode(HttpStatus.SEE_OTHER);
        return new ModelAndView(redirect);
    }
}
