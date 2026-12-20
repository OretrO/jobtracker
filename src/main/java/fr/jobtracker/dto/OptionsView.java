package fr.jobtracker.dto;

import java.util.List;

public record OptionsView(List<Option> types, List<Option> sources, List<Option> statuses,
                          List<Option> eventTypes) {
}
