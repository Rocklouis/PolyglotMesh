package com.polyglotmesh.engine;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ScheduledFuture;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;
import org.springframework.stereotype.Component;

import com.polyglotmesh.security.sandbox.ExecutionGuard;
import com.polyglotmesh.security.sandbox.SandboxConfig;
import com.polyglotmesh.security.validation.InputValidator;

@Component
public class PolyglotEngine {

    private static final Duration EXECUTION_TIMEOUT =
            Duration.ofSeconds(5);

    private final SandboxConfig sandboxConfig;
    private final ExecutionGuard executionGuard;
    private final InputValidator inputValidator;
   public PolyglotEngine(
        SandboxConfig sandboxConfig,
        ExecutionGuard executionGuard,
        InputValidator inputValidator) {

    this.sandboxConfig = sandboxConfig;
    this.executionGuard = executionGuard;
    this.inputValidator = inputValidator;
}

    public boolean isReady() {
        return true;
    }

    public record EvalResult(
            String stdout,
            String stderr,
            String value,
            String error
    ) {}

    public EvalResult evalPython(String code) {
        return execute("python", code, true);
    }

    public EvalResult evalJavaScript(String code) {
        return execute("js", code, false);
    }

    private EvalResult execute(
            String language,
            String code,
            boolean python) {
                String validationError = inputValidator.validate(language, code);

if (validationError != null) {
    return new EvalResult(
            "", "", null, validationError
    );
}

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();

        try (Context context = python
                ? sandboxConfig.createPythonContext(out, err)
                : sandboxConfig.createJavaScriptContext(out, err)) {

            ScheduledFuture<?> timeout =
                    executionGuard.scheduleCancellation(
                            context, EXECUTION_TIMEOUT);

            try {
                Value result = context.eval(language, code);

                return new EvalResult(
                        out.toString(StandardCharsets.UTF_8),
                        err.toString(StandardCharsets.UTF_8),
                        result == null ? null : result.toString(),
                        null
                );

            } finally {
                timeout.cancel(false);
            }

        } catch (Exception e) {
            return new EvalResult(
                    out.toString(StandardCharsets.UTF_8),
                    err.toString(StandardCharsets.UTF_8),
                    null,
                    e.toString()
            );
        }
    }

    public EvalResult eval(String language, String code) {

        if ("python".equalsIgnoreCase(language)
                || "py".equalsIgnoreCase(language)) {
            return evalPython(code);
        }

        if ("js".equalsIgnoreCase(language)
                || "javascript".equalsIgnoreCase(language)) {
            return evalJavaScript(code);
        }

        return new EvalResult(
                "", "", null,
                "Unsupported language: " + language
        );
    }
}
