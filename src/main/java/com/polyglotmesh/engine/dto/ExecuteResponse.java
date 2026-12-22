package com.polyglotmesh.engine.dto;

public record ExecuteResponse(
        boolean ok, 
        String language, 
        String stdout, 
        String stderr, 
        Object value, 
        String error, 
        boolean timedOut, 
        long durationMs
) {
}