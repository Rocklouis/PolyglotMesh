package com.polyglotmesh.api;

import com.polyglotmesh.engine.PolyglotEngine;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class HealthController {

    private final PolyglotEngine engine;

    public HealthController(PolyglotEngine engine) {
        this.engine = engine;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "service", "polyglot-engine",
                "status", "UP",
                "polyglotReady", engine.isReady()
        );
    }
}