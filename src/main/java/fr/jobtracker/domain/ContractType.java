package fr.jobtracker.domain;

public enum ContractType implements Labeled {
    STAGE("Stage"),
    ALTERNANCE("Alternance");

    private final String label;

    ContractType(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
