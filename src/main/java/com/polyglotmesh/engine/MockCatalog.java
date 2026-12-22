package com.polyglotmesh.engine;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class MockCatalog {

    public Map<String, Object> snapshot() {
        Map<String, Object> db = new LinkedHashMap<>();
        db.put("app", "polyglot-engine");
        db.put("items", List.of("rope", "hook", "crate"));
        db.put("stock", Map.of("rope", 3, "hook", 10, "crate", 1));
        return db;
    }
}