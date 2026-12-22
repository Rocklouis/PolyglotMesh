package com.polyglotmesh.api;

import com.polyglotmesh.engine.PolyglotProperties;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class InfoController {

    private final PolyglotProperties properties;

    public InfoController(PolyglotProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return Map.of(
                "service", "polyglot-engine",
                "guestLanguages", List.of("python", "js"),
                "hostLanguage", "java",
                "timeoutMs", properties.getTimeoutMs(),
                "allowIo", properties.isAllowIo(),
                "bindings", true,
                "useDb", true,
                "execute", "/api/execute",
                "health", "/api/health"
        );
    }
}