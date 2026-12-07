package com.polyglotmesh.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

import com.polyglotmesh.security.sandbox.ExecutionGuard;
import com.polyglotmesh.security.sandbox.SandboxConfig;
import com.polyglotmesh.security.validation.InputValidator;

class PolyglotEngineTest {

    @Test
    void shouldExecuteJavaScriptSuccessfully() {

        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(), guard, new InputValidator());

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
            new SandboxConfig(), guard, new InputValidator());

    try {
        PolyglotEngine.EvalResult result =
                engine.evalJavaScript("while (true) {}");

        assertNotNull(result.error(),
                "Execution should stop after timeout");

    } finally {
        guard.shutdown();
    }
}
}