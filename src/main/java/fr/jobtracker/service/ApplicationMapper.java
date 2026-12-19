package fr.jobtracker.service;

import fr.jobtracker.domain.ApplicationEvent;
import fr.jobtracker.domain.Contact;
import fr.jobtracker.domain.JobApplication;
import fr.jobtracker.dto.ApplicationDetail;
import fr.jobtracker.dto.ApplicationForm;
import fr.jobtracker.dto.ApplicationSummary;
import fr.jobtracker.dto.EventView;
import fr.jobtracker.dto.Option;

final class ApplicationMapper {

    private ApplicationMapper() {
    }

    static ApplicationSummary toSummary(JobApplication a) {
        return new ApplicationSummary(a.getId(), a.getCompany().getId(), a.getCompany().getName(), a.getPosition(),
                a.getType().label(), a.getStatus(), a.getStatus().label(), a.getAppliedOn(),
                a.getSource().label(), a.isFollowUpDue());
    }

    static ApplicationDetail toDetail(JobApplication a) {
        Contact contact = a.getContact();
        return new ApplicationDetail(a.getId(), a.getCompany().getId(), a.getCompany().getName(),
                contact == null ? null : contact.getId(),
                contact == null ? null : contact.getFullName(),
                contact == null ? null : contact.getEmail(),
                a.getPosition(), a.getType(), a.getType().label(), a.getOfferUrl(), a.getAppliedOn(),
                a.getSource(), a.getSource().label(), a.getStatus(), a.getStatus().label(),
                Option.of(a.getStatus().nextStatuses()), a.isFollowUpDue());
    }

    static ApplicationForm toForm(JobApplication a) {
        return new ApplicationForm(a.getCompany().getId(), a.getContact() == null ? null : a.getContact().getId(),
                a.getPosition(), a.getType(), a.getOfferUrl(), a.getAppliedOn(), a.getSource());
    }

    static EventView toEventView(ApplicationEvent e) {
        return new EventView(e.getId(), e.getType(), e.getType().label(), e.getOccurredAt(), e.getContent(),
                e.getFromStatus() == null ? null : e.getFromStatus().label(),
                e.getToStatus() == null ? null : e.getToStatus().label());
    }
}
