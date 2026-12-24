
package com.polyglotmesh.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.HashMap;
import java.util.List;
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

    @Test
    void shouldProcessListOfNestedMapBindingsInPython() {

        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            List<Map<String, Object>> records = new java.util.ArrayList<>();

            Map<String, Object> first = new HashMap<>();
            first.put("name", "Laptop");
            first.put("amount", 50000);

            Map<String, Object> second = new HashMap<>();
            second.put("name", "Phone");
            second.put("amount", 20000);

            records.add(first);
            records.add(second);

            Map<String, Object> bindings = new HashMap<>();
            bindings.put("records", records);

            String pythonCode = """
                    total = sum(record["amount"] for record in records)
                    print(total)
                    """;

            PolyglotEngine.EvalResult result =
                    engine.eval("python", pythonCode, bindings);

            assertNull(result.error());
            assertEquals("70000", result.stdout().trim());

        } finally {
            guard.shutdown();
        }
    }

    @Test
    void shouldRejectInvalidBindingKey() {
        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            Map<String, Object> bindings = new HashMap<>();
            bindings.put("1invalid", 100);

            PolyglotEngine.EvalResult result =
                    engine.eval("python", "pass", bindings);

            assertEquals(
                    "Invalid data binding key format",
                    result.error()
            );

        } finally {
            guard.shutdown();
        }
    }

    @Test
    void shouldRejectDuplicateKeysAfterTrimming() {
        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            Map<String, Object> bindings = new HashMap<>();
            bindings.put("score", 80);
            bindings.put(" score ", 90);

            PolyglotEngine.EvalResult result =
                    engine.eval("python", "pass", bindings);

            assertEquals(
                    "Duplicate data binding key after trimming",
                    result.error()
            );

        } finally {
            guard.shutdown();
        }
    }

    @Test
    void shouldRejectUnsupportedBindingValueType() {
        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            Map<String, Object> bindings = new HashMap<>();
            bindings.put("data", new Object());

            PolyglotEngine.EvalResult result =
                    engine.eval("python", "pass", bindings);

            assertEquals(
                    "Unsupported data binding value type: Object",
                    result.error()
            );

        } finally {
            guard.shutdown();
        }
    }

    @Test
    void shouldRejectTooManyBindings() {
        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            Map<String, Object> bindings = new HashMap<>();

            for (int i = 0; i < 51; i++) {
                bindings.put("key" + i, i);
            }

            PolyglotEngine.EvalResult result =
                    engine.eval("python", "pass", bindings);

            assertEquals("Too many data bindings", result.error());

        } finally {
            guard.shutdown();
        }
    }

    @Test
    void shouldRejectMapWithTooManyEntries() {
        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            Map<String, Object> largeMap = new HashMap<>();

            for (int i = 0; i < 101; i++) {
                largeMap.put("item" + i, i);
            }

            Map<String, Object> bindings = new HashMap<>();
            bindings.put("data", largeMap);

            PolyglotEngine.EvalResult result =
                    engine.eval("python", "pass", bindings);

            assertEquals(
                    "Data binding map contains too many entries",
                    result.error()
            );

        } finally {
            guard.shutdown();
        }
    }

    @Test
    void shouldRejectBindingListWithTooManyElements() {
        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            List<Integer> largeList = new java.util.ArrayList<>();

            for (int i = 0; i < 101; i++) {
                largeList.add(i);
            }

            Map<String, Object> bindings = new HashMap<>();
            bindings.put("data", largeList);

            PolyglotEngine.EvalResult result =
                    engine.eval("python", "pass", bindings);

            assertEquals(
                    "Data binding list contains too many elements",
                    result.error()
            );

        } finally {
            guard.shutdown();
        }
    }

    @Test
    void shouldRejectExcessiveListAndMapNesting() {
        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            List<Object> nested = new java.util.ArrayList<>();
            Map<String, Object> current = new HashMap<>();

            nested.add(current);

            for (int i = 0; i < 6; i++) {
                Map<String, Object> child = new HashMap<>();
                current.put("child", child);
                current = child;
            }

            Map<String, Object> bindings = new HashMap<>();
            bindings.put("data", nested);

            PolyglotEngine.EvalResult result =
                    engine.eval("python", "pass", bindings);

            assertEquals(
                    "Data binding nesting exceeds maximum depth",
                    result.error()
            );

        } finally {
            guard.shutdown();
        }
    }

    @Test
    void shouldRejectExcessiveBindingNesting() {
        ExecutionGuard guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        try {
            Map<String, Object> nested = new HashMap<>();
            Map<String, Object> current = nested;

            for (int i = 0; i < 7; i++) {
                Map<String, Object> child = new HashMap<>();
                current.put("child", child);
                current = child;
            }

            Map<String, Object> bindings = new HashMap<>();
            bindings.put("data", nested);

            PolyglotEngine.EvalResult result =
                    engine.eval("python", "pass", bindings);

            assertEquals(
                    "Data binding nesting exceeds maximum depth",
                    result.error()
            );

        } finally {
            guard.shutdown();
        }
    }
}
