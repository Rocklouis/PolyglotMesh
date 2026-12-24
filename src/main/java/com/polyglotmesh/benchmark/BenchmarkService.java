package com.polyglotmesh.benchmark;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.polyglotmesh.engine.PolyglotEngine;

@Service
public class BenchmarkService {

    private static final int WARMUP_ITERATIONS = 3;
    private static final int MEASURED_ITERATIONS = 20;

    private static final String PYTHON_CODE = """
            total = 0
            for number in range(1, 101):
                total += number
            total
            """;

    private static final String JAVASCRIPT_CODE = """
            let total = 0;
            for (let number = 1; number <= 100; number++) {
                total += number;
            }
            total;
            """;

    private final PolyglotEngine engine;

    public BenchmarkService(PolyglotEngine engine) {
        this.engine = engine;
    }

    public record LatencyStats(
            double averageMs,
            double minMs,
            double maxMs
    ) {}

    public record BenchmarkResult(
            String language,
            int warmupIterations,
            int measuredIterations,
            String comparisonType,
            LatencyStats polyglot,
            LatencyStats mockRest
    ) {}

    public BenchmarkResult benchmark(String language) {

        String normalizedLanguage = normalizeLanguage(language);
        String code = getBenchmarkCode(normalizedLanguage);

        // Warm up both benchmark paths.
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            executePolyglot(normalizedLanguage, code);
            simulateMockRest(i);
        }

        List<Double> polyglotTimes = new ArrayList<>();
        List<Double> mockRestTimes = new ArrayList<>();

        for (int i = 0; i < MEASURED_ITERATIONS; i++) {

            long polyglotStart = System.nanoTime();

            executePolyglot(normalizedLanguage, code);

            long polyglotEnd = System.nanoTime();

            polyglotTimes.add(
                    (polyglotEnd - polyglotStart) / 1_000_000.0
            );

            long mockStart = System.nanoTime();

            simulateMockRest(i);

            long mockEnd = System.nanoTime();

            mockRestTimes.add(
                    (mockEnd - mockStart) / 1_000_000.0
            );
        }

        return new BenchmarkResult(
                normalizedLanguage,
                WARMUP_ITERATIONS,
                MEASURED_ITERATIONS,
                "Local mock REST-style processing; no network request",
                calculateStats(polyglotTimes),
                calculateStats(mockRestTimes)
        );
    }

    private String normalizeLanguage(String language) {

        if (language == null) {
            throw new IllegalArgumentException(
                    "Language is required"
            );
        }

        if ("python".equalsIgnoreCase(language)
                || "py".equalsIgnoreCase(language)) {
            return "python";
        }

        if ("javascript".equalsIgnoreCase(language)
                || "js".equalsIgnoreCase(language)) {
            return "javascript";
        }

        throw new IllegalArgumentException(
                "Benchmark supports Python and JavaScript only"
        );
    }

    private String getBenchmarkCode(String language) {
        return "python".equals(language)
                ? PYTHON_CODE
                : JAVASCRIPT_CODE;
    }

    private void executePolyglot(String language, String code) {

        PolyglotEngine.EvalResult result =
                engine.eval(language, code, Map.of());

        if (result.error() != null) {
            throw new IllegalStateException(
                    "Polyglot benchmark execution failed: "
                            + result.error()
            );
        }
    }

private volatile long mockRestResult;

private void simulateMockRest(int iteration) {

    long start = 1;
    long end = 100;

    // Simulate request processing.
    long total = 0;

    for (long number = start; number <= end; number++) {
        total += number;
    }

    // Simulate response serialization.
    String response = """
            {
              "success": true,
              "result": %d,
              "iteration": %d
            }
            """.formatted(total, iteration);

    byte[] payload = response.getBytes(StandardCharsets.UTF_8);

    mockRestResult = payload.length + total;
}
    private LatencyStats calculateStats(List<Double> measurements) {

        double total = measurements.stream()
                .mapToDouble(Double::doubleValue)
                .sum();

        double average = total / measurements.size();

        double min = measurements.stream()
                .mapToDouble(Double::doubleValue)
                .min()
                .orElse(0.0);

        double max = measurements.stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0.0);

        return new LatencyStats(
                round(average),
                round(min),
                round(max)
        );
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
