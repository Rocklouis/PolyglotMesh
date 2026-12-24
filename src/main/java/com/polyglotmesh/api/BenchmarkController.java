package com.polyglotmesh.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.polyglotmesh.benchmark.BenchmarkService;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    public record BenchmarkRequest(String language) {}

    public record BenchmarkError(String error) {}

    @PostMapping("/benchmark")
    public Mono<ResponseEntity<?>> benchmark(
            @RequestBody(required = false) BenchmarkRequest request) {

        if (request == null || request.language() == null
                || request.language().isBlank()) {

            return Mono.just(
                    ResponseEntity.badRequest()
                            .body(new BenchmarkError(
                                    "Language is required"
                            ))
            );
        }

        return Mono.<ResponseEntity<?>>fromCallable(() ->
                ResponseEntity.ok(benchmarkService.benchmark(
                        request.language()
                ))
        )
        .subscribeOn(Schedulers.boundedElastic())
        .onErrorResume(IllegalArgumentException.class, error ->
                Mono.just(
                        ResponseEntity.badRequest()
                                .body(new BenchmarkError(error.getMessage()))
                )
        )
        .onErrorResume(Exception.class, error ->
                Mono.just(
                        ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new BenchmarkError(
                                        "Benchmark execution failed: "
                                                + error.getMessage()
                                ))
                )
        );
    }
}
