package com.polyglotmesh.engine;

import org.graalvm.polyglot.PolyglotException;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledFuture;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.polyglotmesh.security.databinding.DataBindingValidator;
import com.polyglotmesh.security.sandbox.ExecutionGuard;
import com.polyglotmesh.security.sandbox.SandboxConfig;
import com.polyglotmesh.security.validation.InputValidator;

@Component
public class PolyglotEngine {

    private static final Duration EXECUTION_TIMEOUT =
            Duration.ofSeconds(5);

    private static final int MAX_BINDINGS = 50;
    private static final int MAX_MAP_ENTRIES = 100;
    private static final int MAX_LIST_ELEMENTS = 100;
    private static final int MAX_NESTING_DEPTH = 5;

    private final SandboxConfig sandboxConfig;
    private final ExecutionGuard executionGuard;
    private final InputValidator inputValidator;
    private final DataBindingValidator dataBindingValidator;

    // Backward-compatible constructor for existing tests.
    public PolyglotEngine(
            SandboxConfig sandboxConfig,
            ExecutionGuard executionGuard,
            InputValidator inputValidator) {

        this(
                sandboxConfig,
                executionGuard,
                inputValidator,
                new DataBindingValidator()
        );
    }

    @Autowired
    public PolyglotEngine(
            SandboxConfig sandboxConfig,
            ExecutionGuard executionGuard,
            InputValidator inputValidator,
            DataBindingValidator dataBindingValidator) {

        this.sandboxConfig = sandboxConfig;
        this.executionGuard = executionGuard;
        this.inputValidator = inputValidator;
        this.dataBindingValidator = dataBindingValidator;
    }

    public boolean isReady() {
        return true;
    }

    public record EvalResult(
        String stdout,
        String stderr,
        String value,
        Object structuredValue,
        String error,
        Map<String, Object> bindings
) {}

    public EvalResult evalPython(String code) {
        return execute("python", code, true, Map.of());
    }

    public EvalResult evalJavaScript(String code) {
        return execute("js", code, false, Map.of());
    }

    private String validateBindingValue(Object value, int depth) {

        if (depth > MAX_NESTING_DEPTH) {
            return "Data binding nesting exceeds maximum depth";
        }

        if (value == null
                || value instanceof String
                || value instanceof Boolean
                || value instanceof Number) {

            return null;
        }

        if (value instanceof Map<?, ?> map) {

            if (map.size() > MAX_MAP_ENTRIES) {
                return "Data binding map contains too many entries";
            }

            for (Map.Entry<?, ?> entry : map.entrySet()) {

                if (!(entry.getKey() instanceof String)) {
                    return "Data binding map keys must be strings";
                }

                String error = validateBindingValue(
                        entry.getValue(),
                        depth + 1
                );

                if (error != null) {
                    return error;
                }
            }

            return null;
        }
        if (value instanceof List<?> list) {

            if (list.size() > MAX_LIST_ELEMENTS) {
                return "Data binding list contains too many elements";
            }

            for (Object item : list) {
                String error = validateBindingValue(item, depth + 1);

                if (error != null) {
                    return error;
                }
            }

            return null;
        }

        return "Unsupported data binding value type: "
                + value.getClass().getSimpleName();
    }

    private Object copyBindingValue(Object value) {

        if (value instanceof Map<?, ?> map) {

            Map<String, Object> copy = new HashMap<>();

            for (Map.Entry<?, ?> entry : map.entrySet()) {
                copy.put(
                        (String) entry.getKey(),
                        copyBindingValue(entry.getValue())
                );
            }

            return copy;
        }

        if (value instanceof List<?> list) {
            List<Object> copy = new ArrayList<>();

            for (Object item : list) {
                copy.add(copyBindingValue(item));
            }

            return copy;
        }

        return value;
    }

    private EvalResult execute(
            String language,
            String code,
            boolean python,
            Map<String, Object> suppliedBindings) {

        String validationError =
                inputValidator.validate(language, code);

        if (validationError != null) {
            return new EvalResult(
                    "", "", null, null, validationError, Map.of()
            );
        }

        Map<String, Object> bindings = new HashMap<>();

        if (suppliedBindings != null && !suppliedBindings.isEmpty()) {

            if (!python) {
                return new EvalResult(
                        "", "", null, null,
                        "Data bindings are currently supported only for Python",
                        Map.of()
                );
            }

            if (suppliedBindings.size() > MAX_BINDINGS) {
                return new EvalResult(
                        "", "", null, null,
                        "Too many data bindings",
                        Map.of()
                );
            }

            for (Map.Entry<String, Object> entry
                    : suppliedBindings.entrySet()) {

                String key = entry.getKey();

                String keyError =
                        dataBindingValidator.validateKey(key);

                if (keyError != null) {
                    return new EvalResult(
                            "", "", null, null, keyError, Map.of()
                    );
                }

                // Normalize whitespace before passing the key to Python.
                String normalizedKey = key.trim();

                if (bindings.containsKey(normalizedKey)) {
                    return new EvalResult(
                            "", "", null, null,
                            "Duplicate data binding key after trimming",
                            Map.of()
                    );
                }

                String valueError = validateBindingValue(
                        entry.getValue(), 0
                );

                if (valueError != null) {
                    return new EvalResult(
                            "", "", null, null, valueError, Map.of()
                    );
                }

                bindings.put(
                        normalizedKey,
                        copyBindingValue(entry.getValue())
                );
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();

        try (Context context = python
                ? sandboxConfig.createPythonContext(out, err)
                : sandboxConfig.createJavaScriptContext(out, err)) {

            // Initialize Python before starting the execution timeout.
            if (python) {
                context.eval("python", "pass");
            }

            ScheduledFuture<?> timeout =
                    executionGuard.scheduleCancellation(
                            context, EXECUTION_TIMEOUT
                    );

            try {
                if (python) {
                    for (Map.Entry<String, Object> entry
                            : bindings.entrySet()) {

                        context.getBindings("python").putMember(
                                entry.getKey(),
                                entry.getValue()
                        );
                    }
                }

                Value result = context.eval(language, code);
                Object structuredValue = ValueConverter.toJava(result);

                return new EvalResult(
                        out.toString(StandardCharsets.UTF_8),
                        err.toString(StandardCharsets.UTF_8),
                        result == null ? null : result.toString(),
                        structuredValue,
                        null,
                        bindings
                );

            } finally {
                timeout.cancel(false);
            }

        } catch (PolyglotException e) {

            String errorMessage = e.toString();

            if (e.isGuestException()) {
                StringBuilder stackTrace = new StringBuilder(errorMessage);

                for (PolyglotException.StackFrame frame
                        : e.getPolyglotStackTrace()) {

                    stackTrace.append(System.lineSeparator())
                            .append(frame.toString());
                }

                errorMessage = stackTrace.toString();
            }

            return new EvalResult(
                    out.toString(StandardCharsets.UTF_8),
                    err.toString(StandardCharsets.UTF_8),
                    null,
                    null,
                    errorMessage,
                    bindings
            );

        } catch (Exception e) {

            return new EvalResult(
                    out.toString(StandardCharsets.UTF_8),
                    err.toString(StandardCharsets.UTF_8),
                    null,
                    null,
                    e.toString(),
                    bindings
            );
        }


    }

    // Backward-compatible execution method.
    public EvalResult eval(String language, String code) {
        return eval(language, code, Map.of());
    }

    // Execution method supporting optional data bindings.
    public EvalResult eval(
            String language,
            String code,
            Map<String, Object> bindings) {

        if ("python".equalsIgnoreCase(language)
                || "py".equalsIgnoreCase(language)) {

            return execute("python", code, true, bindings);
        }

        if ("js".equalsIgnoreCase(language)
                || "javascript".equalsIgnoreCase(language)) {

            return execute("js", code, false, bindings);
        }

        return new EvalResult(
        "", "", null, null,
        "Unsupported language: " + language,
        Map.of()
);
    }
}
