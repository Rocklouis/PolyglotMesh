
package com.polyglotmesh.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.polyglotmesh.security.sandbox.ExecutionGuard;
import com.polyglotmesh.security.sandbox.SandboxConfig;
import com.polyglotmesh.security.validation.InputValidator;

class PolyglotEngineTest {

    @Test
    void shouldExecuteJavaScriptSuccessfully() {
        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            PolyglotEngine.EvalResult result =
                    engine.evalJavaScript("1 + 1");

            assertEquals("2", result.value());
            assertNull(result.error());

        } finally {
            guard.shutdown();
        }
    }

    @Test
    void shouldStopJavaScriptExecutionAfterTimeout() {
        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            PolyglotEngine.EvalResult result =
                    engine.evalJavaScript("while (true) {}");

            assertNotNull(
                    result.error(),
                    "Execution should stop after timeout"
            );

        } finally {
            guard.shutdown();
        }
    }

    @Test
    void shouldAllowPythonToModifyJavaBindings() {

        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            Map<String, Object> shared = new HashMap<>();
            shared.put("score", 80);

            Map<String, Object> bindings = new HashMap<>();
            bindings.put("shared", shared);

            String pythonCode = """
                    shared["score"] = 100
                    shared["status"] = "passed"
                    """;

            PolyglotEngine.EvalResult result =
                    engine.eval("python", pythonCode, bindings);

            assertNull(result.error());

            Map<?, ?> updatedShared =
                    (Map<?, ?>) result.bindings().get("shared");

            assertNotNull(updatedShared);

            assertEquals(
                    100,
                    ((Number) updatedShared.get("score")).intValue()
            );

            assertEquals(
                    "passed",
                    updatedShared.get("status")
            );

        } finally {
            guard.shutdown();
        }
    }
}
