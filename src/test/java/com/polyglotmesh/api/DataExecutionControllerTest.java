package com.polyglotmesh.api;

import com.polyglotmesh.data.MockDocumentRepository;
import com.polyglotmesh.engine.PolyglotEngine;
import com.polyglotmesh.security.sandbox.ExecutionGuard;
import com.polyglotmesh.security.sandbox.SandboxConfig;
import com.polyglotmesh.security.validation.InputValidator;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DataExecutionControllerTest {

    private ExecutionGuard guard;
    private DataExecutionController controller;

    @BeforeEach
    void setUp() {
        guard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                guard,
                new InputValidator()
        );

        MockDocumentRepository repository =
                new MockDocumentRepository();

        controller = new DataExecutionController(
                engine,
                new InputValidator(),
                repository
        );
    }

    @AfterEach
    void tearDown() {
        guard.shutdown();
    }

    @Test
    void shouldExecutePythonWithMockRecordsBinding() {

        var request = new DataExecutionController.DataExecutionRequest(
                "python",
                "print(len(records))"
        );

        var response = controller.execute(request).block();

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());

        var body = response.getBody();
        assertNotNull(body);

        assertTrue(body.success(), body.error());
        assertEquals("5\n", body.stdout());
        assertNotNull(body.bindings());
        assertTrue(body.bindings().containsKey("records"));
    }

    @Test
    void shouldRejectEmptyRequest() {

        var response = controller.execute(null).block();

        assertNotNull(response);
        assertEquals(400, response.getStatusCode().value());
        assertEquals(
                "Request cannot be empty",
                response.getBody().error()
        );
    }

    @Test
    void shouldRejectInvalidCode() {

        var request = new DataExecutionController.DataExecutionRequest(
                "python",
                " "
        );

        var response = controller.execute(request).block();

        assertNotNull(response);
        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody().error());
    }

    @Test
    void shouldRejectUnsupportedLanguage() {

        var request = new DataExecutionController.DataExecutionRequest(
                "javascript",
                "print('hello')"
        );

        var response = controller.execute(request).block();

        assertNotNull(response);
        assertEquals(400, response.getStatusCode().value());
        assertEquals(
                "Mock data execution currently supports Python only",
                response.getBody().error()
        );
    }
}