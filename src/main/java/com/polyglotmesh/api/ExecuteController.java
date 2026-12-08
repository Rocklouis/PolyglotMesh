package com.polyglotmesh.api;

import com.polyglotmesh.engine.PolyglotEngine;
import com.polyglotmesh.engine.dto.ExecuteRequest;
import com.polyglotmesh.engine.dto.ExecuteResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@CrossOrigin(origins = "*")
public class ExecuteController {

    private final PolyglotEngine engine;

    public ExecuteController(PolyglotEngine engine) {
        this.engine = engine;
    }

    @PostMapping(path = "/api/execute", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<ExecuteResponse> execute(@RequestBody ExecuteRequest request) {
        return Mono.fromCallable(() -> engine.execute(request))
                .subscribeOn(Schedulers.boundedElastic());
    }
}