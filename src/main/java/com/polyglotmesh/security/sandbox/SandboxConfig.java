
package com.polyglotmesh.security.sandbox;

import java.io.OutputStream;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.io.IOAccess;
import org.springframework.stereotype.Component;

@Component
public class SandboxConfig {

    private static final HostAccess PYTHON_HOST_ACCESS =
            HostAccess.newBuilder(HostAccess.NONE)
                    .allowMapAccess(true)
                    .allowListAccess(true)
                    .build();

    public Context createPythonContext(
            OutputStream out,
            OutputStream err) {

        return Context.newBuilder("python")
                .allowAllAccess(false)
                .allowHostAccess(PYTHON_HOST_ACCESS)
                .allowIO(IOAccess.NONE)
                .out(out)
                .err(err)
                .build();
    }

    public Context createJavaScriptContext(
            OutputStream out,
            OutputStream err) {

        return Context.newBuilder("js")
                .allowAllAccess(false)
                .allowIO(IOAccess.NONE)
                .out(out)
                .err(err)
                .build();
    }
}
