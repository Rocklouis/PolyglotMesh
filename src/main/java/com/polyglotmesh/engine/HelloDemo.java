package com.polyglotmesh.engine;

import com.polyglotmesh.engine.dto.ExecuteRequest;
import com.polyglotmesh.engine.dto.ExecuteResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class HelloDemo implements CommandLineRunner {

    private final PolyglotEngine engine;

    public HelloDemo(PolyglotEngine engine) {
        this.engine = engine;
    }

    @Override
    public void run(String... args) {
        ExecuteResponse r = engine.execute(
            new ExecuteRequest("python", "print('Hello')", 15000, null, null)
        );
        System.out.println("HelloDemo stdout=" + r.stdout() + " ok=" + r.ok());
    }
}