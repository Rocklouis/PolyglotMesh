
package com.polyglotmesh.security.databinding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

import org.graalvm.polyglot.Context;
import org.junit.jupiter.api.Test;

import com.polyglotmesh.security.sandbox.SandboxConfig;

class DataBindingInteropTest {

    @Test
    void pythonCanModifyOriginalJavaMapWithoutJsonSerialization() {
        SandboxConfig sandboxConfig = new SandboxConfig();

        Map<String, Object> sharedData = new HashMap<>();
        sharedData.put("score", 80);

        try (Context context = sandboxConfig.createPythonContext(
                new ByteArrayOutputStream(),
                new ByteArrayOutputStream())) {

            // Pass the original Java Map directly into Python.
            context.getBindings("python")
                    .putMember("shared", sharedData);

            // Modify the same Map from Python.
            context.eval("python", """
                    shared["score"] = 100
                    shared["status"] = "passed"
                    """);

            // Verify the original Java Map was modified.
            assertEquals(
                    100,
                    ((Number) sharedData.get("score")).intValue()
            );

            assertEquals("passed", sharedData.get("status"));
            assertTrue(sharedData.containsKey("status"));
        }
    }
}
