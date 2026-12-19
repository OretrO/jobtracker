package fr.jobtracker.domain;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public enum ApplicationStatus implements Labeled {
    A_POSTULER("À postuler"),
    POSTULEE("Postulée"),
    ENTRETIEN("Entretien"),
    OFFRE("Offre"),
    ACCEPTEE("Acceptée"),
    REFUSEE("Refusée"),
    SANS_REPONSE("Sans réponse");

    private final String label;

    ApplicationStatus(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }

    public List<ApplicationStatus> nextStatuses() {
        return switch (this) {
            case A_POSTULER -> List.of(POSTULEE);
            case POSTULEE -> List.of(ENTRETIEN, REFUSEE, SANS_REPONSE);
            case SANS_REPONSE -> List.of(ENTRETIEN, REFUSEE);
            case ENTRETIEN -> List.of(OFFRE, REFUSEE);
            case OFFRE -> List.of(ACCEPTEE, REFUSEE);
            case ACCEPTEE, REFUSEE -> List.of();
        };
    }

    public boolean canTransitionTo(ApplicationStatus target) {
        return nextStatuses().contains(target);
    }

    public static Optional<ApplicationStatus> parse(String code) {
        if (code == null) {
            return Optional.empty();
        }
        return Stream.of(values()).filter(s -> s.name().equals(code.trim())).findFirst();
    }
}
