package com.polyglotmesh.engine.dto;

public record ExecuteRequest(String language, String code, Integer timeoutMs) {
}