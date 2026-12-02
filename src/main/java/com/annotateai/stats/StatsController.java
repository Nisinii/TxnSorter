package com.annotateai.stats;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final StatsService service;

    public StatsController(StatsService service) { this.service = service; }

    @GetMapping
    public StatsResponse stats() {
        return service.compute();
    }
}