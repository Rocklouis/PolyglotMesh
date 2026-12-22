package com.polyglotmesh.engine;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class EngineStats {

    private final AtomicLong evalCount = new AtomicLong();
    private final AtomicLong timeoutCount = new AtomicLong();
    private final AtomicLong errorCount = new AtomicLong();
    private volatile String lastLanguage = "";
    private final AtomicLong lastDurationMs = new AtomicLong();

    public void record(String language, boolean ok, boolean timedOut, long durationMs) {
        evalCount.incrementAndGet();
        lastLanguage = language == null ? "" : language;
        lastDurationMs.set(durationMs);
        if (timedOut) {
            timeoutCount.incrementAndGet();
        } else if (!ok) {
            errorCount.incrementAndGet();
        }
    }

    public Map<String, Object> snapshot() {
        return Map.of(
                "evalCount", evalCount.get(),
                "timeoutCount", timeoutCount.get(),
                "errorCount", errorCount.get(),
                "lastLanguage", lastLanguage,
                "lastDurationMs", lastDurationMs.get()
        );
    }
}