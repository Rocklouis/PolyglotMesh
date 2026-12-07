package com.polyglotmesh.security.sandbox;

import java.time.Duration;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ExecutionGuardTest {

    @Test
    void shouldCancelContextAfterTimeout() throws Exception {

        ExecutionGuard guard = new ExecutionGuard();

        Context context = Context.newBuilder("js")
                .allowAllAccess(false)
                .build();

        try {
            ScheduledFuture<?> future =
                    guard.scheduleCancellation(
                            context,
                            Duration.ofMillis(200)
                    );

            assertTrue(
                    future.get(2, TimeUnit.SECONDS) == null
            );

            assertThrows(PolyglotException.class,
        () -> context.eval("js", "1 + 1"));

        } finally {
            context.close(true);
            guard.shutdown();
        }
    }
}