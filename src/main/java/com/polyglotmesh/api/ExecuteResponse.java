package com.polyglotmesh.api;

public class ExecuteResponse {

    private String stdout;
    private String stderr;
    private String value;
    private String error;
    private long durationMs;

    public ExecuteResponse() {}

    public ExecuteResponse(String stdout, String stderr, String value, String error, long durationMs) {
        this.stdout = stdout;
        this.stderr = stderr;
        this.value = value;
        this.error = error;
        this.durationMs = durationMs;
    }

    public String getStdout() { return stdout; }
    public void setStdout(String stdout) { this.stdout = stdout; }

    public String getStderr() { return stderr; }
    public void setStderr(String stderr) { this.stderr = stderr; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public long getDurationMs() { return durationMs; }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
}