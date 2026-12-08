package com.polyglotmesh.engine;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "polyglot")
public class PolyglotProperties {

    private long timeoutMs = 3000;
    private boolean allowIo = false;

    public long getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(long timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public boolean isAllowIo() {
        return allowIo;
    }

    public void setAllowIo(boolean allowIo) {
        this.allowIo = allowIo;
    }
}