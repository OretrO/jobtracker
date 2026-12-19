package fr.jobtracker.domain;

public enum ApplicationSource implements Labeled {
    LINKEDIN("LinkedIn"),
    INDEED("Indeed"),
    WELCOME_TO_THE_JUNGLE("Welcome to the Jungle"),
    SITE_ENTREPRISE("Site de l'entreprise"),
    CANDIDATURE_SPONTANEE("Candidature spontanée"),
    RESEAU("Réseau"),
    ECOLE("École"),
    AUTRE("Autre");

    private final String label;

    ApplicationSource(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
