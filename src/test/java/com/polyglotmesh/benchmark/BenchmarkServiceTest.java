package com.polyglotmesh.benchmark;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.polyglotmesh.engine.PolyglotEngine;
import com.polyglotmesh.security.sandbox.ExecutionGuard;
import com.polyglotmesh.security.sandbox.SandboxConfig;
import com.polyglotmesh.security.validation.InputValidator;

class BenchmarkServiceTest {

    private ExecutionGuard executionGuard;
    private BenchmarkService benchmarkService;

    @BeforeEach
    void setUp() {
        executionGuard = new ExecutionGuard();

        PolyglotEngine engine = new PolyglotEngine(
                new SandboxConfig(),
                executionGuard,
                new InputValidator()
        );

        benchmarkService = new BenchmarkService(engine);
    }

    @AfterEach
    void tearDown() {
        executionGuard.shutdown();
    }

    @Test
    void shouldBenchmarkPython() {
        BenchmarkService.BenchmarkResult result =
                benchmarkService.benchmark("python");

        assertEquals("python", result.language());
        assertEquals(3, result.warmupIterations());
        assertEquals(20, result.measuredIterations());
        assertNotNull(result.polyglot());
        assertNotNull(result.mockRest());
    }

    @Test
    void shouldBenchmarkJavaScript() {
        BenchmarkService.BenchmarkResult result =
                benchmarkService.benchmark("javascript");

        assertEquals("javascript", result.language());
        assertNotNull(result.polyglot());
        assertNotNull(result.mockRest());
    }

    @Test
    void shouldAcceptPythonAlias() {
        BenchmarkService.BenchmarkResult result =
                benchmarkService.benchmark("py");

        assertEquals("python", result.language());
    }

    @Test
    void shouldRejectUnsupportedLanguage() {
        assertThrows(
                IllegalArgumentException.class,
                () -> benchmarkService.benchmark("java")
        );
    }

    @Test
    void shouldRejectNullLanguage() {
        assertThrows(
                IllegalArgumentException.class,
                () -> benchmarkService.benchmark(null)
        );
    }
}
