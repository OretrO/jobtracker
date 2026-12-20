package fr.jobtracker.controller;

import fr.jobtracker.dto.StatsView;
import fr.jobtracker.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/api/stats")
    public StatsView stats() {
        return statsService.compute();
    }
}
