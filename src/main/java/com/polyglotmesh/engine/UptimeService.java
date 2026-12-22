package com.polyglotmesh.engine;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class UptimeService {

    private final Instant startedAt = Instant.now();

    public Instant getStartedAt() {
        return startedAt;
    }

    public long getUptimeMs() {
        return Duration.between(startedAt, Instant.now()).toMillis();
    }
}