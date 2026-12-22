package com.polyglotmesh.engine;

import com.polyglotmesh.engine.dto.ExecuteRequest;
import com.polyglotmesh.engine.dto.ExecuteResponse;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PolyglotEngineTest {

    @Autowired
    private PolyglotEngine engine;
    
    @Test
    void pythonHelloPrintsToStdout() {
        ExecuteResponse res = engine.execute(new ExecuteRequest("python", "print('Hello')", 15000, null, null));        assertTrue(res.stdout().contains("Hello"), "stdout=" + res.stdout());
    }

    @Test
    void jsHelloPrintsToStdout() {
        ExecuteResponse res = engine.execute(new ExecuteRequest("js", "console.log('Hello')", 15000, null, null));        assertTrue(res.stdout().contains("Hello"));
    }

    @Test
    void timeoutStopsInfiniteLoop() {
        ExecuteResponse res = engine.execute(new ExecuteRequest("python", "while True:\n    pass\n", 500, null, null));        assertFalse(res.ok());
        assertTrue(res.timedOut());
    }

    @Test
    void executeBindingsAreVisibleInPython() {
        var bindings = new HashMap<String, Object>();
        bindings.put("user", "mesh");
        ExecuteResponse res = engine.execute(
                new ExecuteRequest("python", "print(user)", 15000, bindings, null)
        );
        assertTrue(res.ok(), "error=" + res.error() + " stderr=" + res.stderr());
        assertTrue(res.stdout().contains("mesh"), "stdout=" + res.stdout());
    }

    @Test
    void executeBindingsHashMapRoundTrip() {
        var bindings = new HashMap<String, Object>();
        var data = new HashMap<String, Object>();
        data.put("sku", "ROPE");
        data.put("qty", 2);
        bindings.put("data", data);

                ExecuteResponse res = engine.execute(new ExecuteRequest(
                "python",
                "print(data['sku'])\ndata['qty'] + 10",
                15000,
                bindings,
                null
        ));
        assertTrue(res.ok(), "error=" + res.error() + " stderr=" + res.stderr());
        assertTrue(res.stdout().contains("ROPE"), "stdout=" + res.stdout());
        assertTrue(res.value() instanceof Number, "value=" + res.value());
    }

    @Test
    void executeUseDbBindsMockCatalog() {
        ExecuteResponse res = engine.execute(new ExecuteRequest(
                "python",
                "print(db.app)",
                3000,
                null,
                true
        ));
        assertTrue(res.ok(), "error=" + res.error() + " stderr=" + res.stderr());
        assertTrue(res.stdout().contains("polyglot-engine"), "stdout=" + res.stdout());
    }

    @Test
    void executeWithoutUseDbHasNoDb() {
        ExecuteResponse res = engine.execute(new ExecuteRequest(
                "python",
                "print(db.app)",
                3000,
                null,
                false
        ));
        assertFalse(res.ok());
    }

    @Test
    void executeReportsDurationMs() {
        ExecuteResponse res = engine.execute(
                new ExecuteRequest("python", "print('Hello')", 15000, null, null)
        );
        assertTrue(res.ok(), "error=" + res.error() + " stderr=" + res.stderr());
        assertTrue(res.durationMs() >= 0, "durationMs=" + res.durationMs());
    }

    @Test
    void executeRejectsCodeOverMaxChars() {
        String huge = "print('x')\n".repeat(50_000);
        ExecuteResponse res = engine.execute(
                new ExecuteRequest("python", huge, 15000, null, null)
        );
        assertFalse(res.ok());
        assertTrue(res.error() != null && res.error().contains("maxCodeChars"), "error=" + res.error());
    }
}