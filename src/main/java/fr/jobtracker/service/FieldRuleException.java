package fr.jobtracker.service;

public class FieldRuleException extends BusinessRuleException {

    private final String field;

    public FieldRuleException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String field() {
        return field;
    }
}
