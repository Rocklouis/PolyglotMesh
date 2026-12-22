package com.polyglotmesh.api;

import com.polyglotmesh.engine.EngineStats;
import com.polyglotmesh.engine.PolyglotEngine;
import com.polyglotmesh.engine.UptimeService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class HealthController {

    private final PolyglotEngine engine;
    private final UptimeService uptime;
    private final EngineStats stats;

    public HealthController(PolyglotEngine engine, UptimeService uptime, EngineStats stats) {
        this.engine = engine;
        this.uptime = uptime;
        this.stats = stats;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("service", "polyglot-engine");
        body.put("status", "UP");
        body.put("polyglotReady", engine.isReady());
        body.put("startedAt", uptime.getStartedAt().toString());
        body.put("uptimeMs", uptime.getUptimeMs());
        body.put("stats", stats.snapshot());
        return body;
    }
}