package fr.jobtracker.dto;

import fr.jobtracker.domain.Labeled;
import java.util.Arrays;
import java.util.List;

public record Option(String code, String label) {

    public static <E extends Enum<E> & Labeled> Option of(E value) {
        return new Option(value.name(), value.label());
    }

    public static <E extends Enum<E> & Labeled> List<Option> allOf(Class<E> type) {
        return of(Arrays.asList(type.getEnumConstants()));
    }

    public static <E extends Enum<E> & Labeled> List<Option> of(List<E> values) {
        return values.stream().map(Option::of).toList();
    }
}
