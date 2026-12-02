package com.polyglotmesh.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.junit.jupiter.api.Test;

import com.polyglotmesh.security.sandbox.ExecutionGuard;
import com.polyglotmesh.security.sandbox.SandboxConfig;

class PolyglotEngineTest {

    @Test
    void shouldExecuteJavaScriptSuccessfully() {

        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(), guard);

        try {
            PolyglotEngine.EvalResult result =
                    engine.evalJavaScript("1 + 1");

            assertEquals("2", result.value());
            assertNull(result.error());

        } finally {
            guard.shutdown();
        }
    }
}