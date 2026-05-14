package com.vire.code.scenario.scenario.debug;

import java.io.IOException;

public class NativeXioBridgeFactory implements DebugBridgeFactory {

    private final String executable;
    private final String cwd;
    private final long requestTimeoutMs;

    public NativeXioBridgeFactory(String executable, String cwd, long requestTimeoutMs) {
        this.executable = executable;
        this.cwd = cwd;
        this.requestTimeoutMs = requestTimeoutMs;
    }

    @Override
    public DebugBridgeSession start() {
        try {
            return NativeXioBridgeClient.start(executable, cwd, requestTimeoutMs);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start native XIO bridge: " + executable, e);
        }
    }
}
