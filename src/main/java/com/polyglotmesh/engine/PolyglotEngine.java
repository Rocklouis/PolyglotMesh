package com.polyglotmesh.engine;

import com.polyglotmesh.engine.dto.ExecuteRequest;
import com.polyglotmesh.engine.dto.ExecuteResponse;

import jakarta.annotation.PostConstruct;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.PolyglotException;
import org.graalvm.polyglot.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.graalvm.polyglot.proxy.ProxyObject;


@Component
public class PolyglotEngine {

    private final PolyglotProperties properties;
    private final MockCatalog catalog;
    private final EngineStats stats;

    public PolyglotEngine(PolyglotProperties properties, MockCatalog catalog, EngineStats stats) {
        this.properties = properties;
        this.catalog = catalog;
        this.stats = stats;
        
    }

    public boolean isReady() {
        try (Context context = newContext("python")) {
            context.eval("python", "1");
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public ExecuteResponse execute(ExecuteRequest request) {
        String language = normalizeLanguage(request.language());
        String code = request.code() == null ? "" : request.code();
        int maxChars = properties.getMaxCodeChars();
        if (maxChars > 0 && code.length() > maxChars) {
            return new ExecuteResponse(false, language, "", "", null,
                    "code exceeds maxCodeChars (" + maxChars + ")", false, 0);
        }

        if (language == null) {
            return new ExecuteResponse(false, request.language(), "", "", null,
                    "language must be python or js", false, 0);
        }

        if (code.isBlank()) {
            return new ExecuteResponse(false, language, "", "", null, "code is required", false, 0);
        }

        long timeoutMs = request.timeoutMs() != null && request.timeoutMs() > 0
                ? request.timeoutMs()
                : properties.getTimeoutMs();
        if (timeoutMs > 15_000) {
            timeoutMs = 15_000;
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        // Per-request Context: never reuse a field-level Context between HTTP calls.
        Context context = newContext(language, out, err);

        if (request.bindings() != null) {
            var guest = context.getBindings(language);
            request.bindings().forEach(guest::putMember);
        }

        if (Boolean.TRUE.equals(request.useDb())) {
            context.getBindings(language).putMember(
                    "db",
                    org.graalvm.polyglot.proxy.ProxyObject.fromMap(new java.util.HashMap<>(catalog.snapshot()))
            );
        }

        long started = System.nanoTime();

        ExecutorService pool = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "polyglot-eval");
            t.setDaemon(true);
            return t;
        });

        try {
            Future<Value> future = pool.submit(() -> context.eval(language, code));
            Value value = future.get(timeoutMs, TimeUnit.MILLISECONDS);
            long durationMs = elapsedMs(started);
            ExecuteResponse res = new ExecuteResponse(
                    true,
                    language,
                    out.toString(StandardCharsets.UTF_8),
                    err.toString(StandardCharsets.UTF_8),
                    ValueConverter.toJson(value),
                    null,
                    false,
                    durationMs
            );
            stats.record(language, true, false, durationMs);
            return res;
        } catch (TimeoutException ex) {
            context.close(true);
            long durationMs = elapsedMs(started);
            ExecuteResponse res = new ExecuteResponse(false, language,
                    out.toString(StandardCharsets.UTF_8),
                    err.toString(StandardCharsets.UTF_8),
                    null,
                    "evaluation timed out after " + timeoutMs + " ms",
                    true,
                    durationMs);
            stats.record(language, false, true, durationMs);
            return res;
        } catch (ExecutionException ex) {
            Throwable cause = ex.getCause() == null ? ex : ex.getCause();
            long durationMs = elapsedMs(started);
            ExecuteResponse res = new ExecuteResponse(false, language,
                    out.toString(StandardCharsets.UTF_8),
                    err.toString(StandardCharsets.UTF_8),
                    null,
                    cause.getMessage(),
                    false,
                    durationMs);
            stats.record(language, false, false, durationMs);
            return res;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            context.close(true);
            long durationMs = elapsedMs(started);
            stats.record(language, false, false, durationMs);
            return new ExecuteResponse(false, language, "", "", null, "evaluation interrupted", false, durationMs);
        } finally {
            pool.shutdownNow();
            try {
                context.close();
            } catch (Exception ignored) {
            }
        }
    }

    public ExecuteResponse executePythonWithData(String code, Map<String, Object> data) {
        String language = "python";
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        Context context = newContext(language, out, err);
        try {
            Map<String, Object> copy = data == null ? new HashMap<>() : new HashMap<>(data);
            context.getBindings("python").putMember("data", ProxyObject.fromMap(copy));
            Value value = context.eval("python", code);
            return new ExecuteResponse(
                    true,
                    language,
                    out.toString(StandardCharsets.UTF_8),
                    err.toString(StandardCharsets.UTF_8),
                    ValueConverter.toJson(value),
                    null,
                    false, 
                    0
            );
        } catch (PolyglotException ex) {
            return new ExecuteResponse(
                    false,
                    language,
                    out.toString(StandardCharsets.UTF_8),
                    err.toString(StandardCharsets.UTF_8),
                    null,
                    ex.getMessage(),
                    false, 
                    0
            );
        } finally {
            context.close();
        }
    }

    @PostConstruct
    public void warmup() {
        try (Context python = newContext("python")) {
            python.eval("python", "1");
        } catch (Exception ignored) {
            // first load can be slow; execute() still reports errors
        }
        try (Context js = newContext("js")) {
            js.eval("js", "1");
        } catch (Exception ignored) {
        }
    }

    Context newContext(String language) {
        return newContext(language, new ByteArrayOutputStream(), new ByteArrayOutputStream());
    }

    Context newContext(String language, ByteArrayOutputStream out, ByteArrayOutputStream err) {
                return Context.newBuilder(language)
                .allowAllAccess(false)
                .allowIO(properties.isAllowIo())
                .allowNativeAccess(false)
                .allowCreateProcess(false)
                .allowHostClassLookup(className -> false)
                .allowHostAccess(HostAccess.newBuilder(HostAccess.ALL)
                        .allowMapAccess(true)
                        .allowListAccess(true)
                        .allowArrayAccess(true)
                        .allowIterableAccess(true)
                        .allowIteratorAccess(true)
                        .build())
                .option("engine.WarnInterpreterOnly", "false")
                .out(out)
                .err(err)
                .build();
    }

    static String normalizeLanguage(String language) {
        if (language == null) {
            return null;
        }
        String n = language.trim().toLowerCase();
        if (n.equals("python") || n.equals("python3") || n.equals("py")) {
            return "python";
        }
        if (n.equals("js") || n.equals("javascript")) {
            return "js";
        }
        return null;
    }

    static long elapsedMs(long startedNanos) {
        return Math.max(0L, (System.nanoTime() - startedNanos) / 1_000_000L);
    }

    static Object stringify(Value value) {
        if (value == null || value.isNull()) {
            return null;
        }
        if (value.isBoolean()) {
            return value.asBoolean();
        }
        if (value.isNumber()) {
            if (value.fitsInInt()) {
                return value.asInt();
            }
            if (value.fitsInLong()) {
                return value.asLong();
            }
            return value.asDouble();
        }
        if (value.isString()) {
            return value.asString();
        }
        return value.toString();
    }
}