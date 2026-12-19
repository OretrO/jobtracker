package fr.jobtracker.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "application_event")
public class ApplicationEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private JobApplication application;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EventType type;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    @Column(length = 2000)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_status", length = 30)
    private ApplicationStatus fromStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_status", length = 30)
    private ApplicationStatus toStatus;

    protected ApplicationEvent() {
    }

    public ApplicationEvent(JobApplication application, EventType type, LocalDateTime occurredAt, String content) {
        this.application = application;
        this.type = type;
        this.occurredAt = occurredAt;
        this.content = content;
    }

    public static ApplicationEvent statusChange(JobApplication application, ApplicationStatus from,
                                                ApplicationStatus to, LocalDateTime occurredAt) {
        ApplicationEvent event = new ApplicationEvent(application, EventType.CHANGEMENT_STATUT, occurredAt,
                "Statut : %s → %s".formatted(from.label(), to.label()));
        event.fromStatus = from;
        event.toStatus = to;
        return event;
    }

    public Long getId() {
        return id;
    }

    public EventType getType() {
        return type;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public String getContent() {
        return content;
    }

    public ApplicationStatus getFromStatus() {
        return fromStatus;
    }

    public ApplicationStatus getToStatus() {
        return toStatus;
    }
}
