package fr.jobtracker.domain;

public enum EventType implements Labeled {
    EMAIL("Email"),
    APPEL("Appel"),
    ENTRETIEN("Entretien"),
    NOTE("Note"),
    CHANGEMENT_STATUT("Changement de statut");

    private final String label;

    EventType(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
