package com.polyglotmesh.engine;

import com.polyglotmesh.engine.dto.ExecuteRequest;
import com.polyglotmesh.engine.dto.ExecuteResponse;
import org.junit.jupiter.api.Test;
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
        ExecuteResponse res = engine.execute(new ExecuteRequest("python", "print('Hello')", 3000));
        assertTrue(res.ok(), "error=" + res.error() + " stderr=" + res.stderr());
        assertTrue(res.stdout().contains("Hello"), "stdout=" + res.stdout());
    }

    @Test
    void jsHelloPrintsToStdout() {
        ExecuteResponse res = engine.execute(new ExecuteRequest("js", "console.log('Hello')", 3000));
        assertTrue(res.ok());
        assertTrue(res.stdout().contains("Hello"));
    }

    @Test
    void timeoutStopsInfiniteLoop() {
        ExecuteResponse res = engine.execute(new ExecuteRequest("python", "while True:\n    pass\n", 500));
        assertFalse(res.ok());
        assertTrue(res.timedOut());
    }
}