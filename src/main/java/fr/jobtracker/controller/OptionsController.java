package fr.jobtracker.controller;

import fr.jobtracker.domain.ApplicationSource;
import fr.jobtracker.domain.ApplicationStatus;
import fr.jobtracker.domain.ContractType;
import fr.jobtracker.domain.EventType;
import fr.jobtracker.dto.Option;
import fr.jobtracker.dto.OptionsView;
import java.util.Arrays;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OptionsController {

    private static final OptionsView OPTIONS = new OptionsView(
            Option.allOf(ContractType.class),
            Option.allOf(ApplicationSource.class),
            Option.allOf(ApplicationStatus.class),
            Option.of(Arrays.stream(EventType.values()).filter(t -> t != EventType.CHANGEMENT_STATUT).toList()));

    @GetMapping("/api/options")
    public OptionsView options() {
        return OPTIONS;
    }
}
