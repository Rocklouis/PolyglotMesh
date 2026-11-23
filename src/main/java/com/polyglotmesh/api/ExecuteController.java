package com.polyglotmesh.api;

import com.polyglotmesh.engine.PolyglotEngine;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class ExecuteController {

    private final PolyglotEngine engine;

    public ExecuteController(PolyglotEngine engine) {
        this.engine = engine;
    }

    @PostMapping("/execute")
    public ExecuteResponse execute(@RequestBody ExecuteRequest request) {
        long start = System.currentTimeMillis();
        String lang = request.getLanguage() == null ? "python" : request.getLanguage();
        String code = request.getCode() == null ? "" : request.getCode();

        PolyglotEngine.EvalResult r = engine.eval(lang, code);
        long ms = System.currentTimeMillis() - start;

        return new ExecuteResponse(r.stdout(), r.stderr(), r.value(), r.error(), ms);
    }
}