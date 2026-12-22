package com.polyglotmesh.engine.dto;

import java.util.Map;

public record ExecuteRequest(
        String language,
        String code,
        Integer timeoutMs,
        Map<String, Object> bindings,
        Boolean useDb
) {
}