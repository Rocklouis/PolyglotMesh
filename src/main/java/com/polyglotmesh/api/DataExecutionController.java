package com.polyglotmesh.api;

import java.util.List;
import java.util.Map;

import com.polyglotmesh.data.MockDocumentRepository;
import com.polyglotmesh.engine.PolyglotEngine;
import com.polyglotmesh.security.validation.InputValidator;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api/data")
@CrossOrigin(origins = "http://localhost:5173")
public class DataExecutionController {

    private final PolyglotEngine engine;
    private final InputValidator validator;
    private final MockDocumentRepository repository;

    public DataExecutionController(
            PolyglotEngine engine,
            InputValidator validator,
            MockDocumentRepository repository) {

        this.engine = engine;
        this.validator = validator;
        this.repository = repository;
    }

    public record DataExecutionRequest(
            String language,
            String code
    ) {}

    public record DataExecutionResponse(
            boolean success,
            String stdout,
            String stderr,
            String value,
            Object structuredValue,
            String error,
            Map<String, Object> bindings
    ) {}

    @PostMapping("/execute")
    public Mono<ResponseEntity<DataExecutionResponse>> execute(
            @RequestBody(required = false) DataExecutionRequest request) {

        if (request == null) {
            return Mono.just(ResponseEntity.badRequest().body(
                    new DataExecutionResponse(
                            false, "", "", null, null,
                            "Request cannot be empty",
                            Map.of()
                    )
            ));
        }

        String validationError = validator.validate(
                request.language(),
                request.code()
        );

        if (validationError != null) {
            return Mono.just(ResponseEntity.badRequest().body(
                    new DataExecutionResponse(
                            false, "", "", null, null,
                            validationError,
                            Map.of()
                    )
            ));
        }

        if (!"python".equalsIgnoreCase(request.language().trim())
                && !"py".equalsIgnoreCase(request.language().trim())) {

            return Mono.just(ResponseEntity.badRequest().body(
                    new DataExecutionResponse(
                            false, "", "", null, null,
                            "Mock data execution currently supports Python only",
                            Map.of()
                    )
            ));
        }

        return Mono.fromCallable(() -> {

            List<Map<String, Object>> records = repository.findAll();

            PolyglotEngine.EvalResult result = engine.eval(
                    "python",
                    request.code(),
                    Map.of("records", records)
            );

            return ResponseEntity.ok(
                    new DataExecutionResponse(
                            result.error() == null,
                            result.stdout() == null ? "" : result.stdout(),
                            result.stderr() == null ? "" : result.stderr(),
                            result.value(),
                            result.structuredValue(),
                            result.error(),
                            result.bindings()
                    )
            );

        }).subscribeOn(Schedulers.boundedElastic());
    }
}