package com.vire.code.scenario.scenario.debug;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vire.code.scenario.scenario.debug.DebugModels.BridgeStateResponse;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugBreakpointGroup;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugDiagnostic;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugStackFrame;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugVariable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

public class NativeXioBridgeClient implements DebugBridgeSession {

    private static final Logger log = LoggerFactory.getLogger(NativeXioBridgeClient.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final Process process;
    private final BufferedWriter writer;
    private final AtomicInteger nextId = new AtomicInteger(1);
    private final Map<Integer, CompletableFuture<JsonNode>> pending = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final StringBuilder stderrBuffer = new StringBuilder();
    private final long requestTimeoutMs;

    private final long assignTimeOut = 10000L;

    private NativeXioBridgeClient(Process process, long requestTimeoutMs) {
        this.process = process;
        this.writer = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
        this.requestTimeoutMs = requestTimeoutMs;
        startReaderThreads();
    }

    public static NativeXioBridgeClient start(String executable, String cwd, long requestTimeoutMs) throws IOException {
        ProcessBuilder builder = new ProcessBuilder(executable);
        if (cwd != null && !cwd.trim().isEmpty()) {
            builder.directory(new File(cwd));
        }
        return new NativeXioBridgeClient(builder.start(), requestTimeoutMs);
    }

    static NativeXioBridgeClient startCommandLine(String commandLine, String cwd, long requestTimeoutMs) throws IOException {
        ProcessBuilder builder = new ProcessBuilder("cmd", "/c", commandLine);
        if (cwd != null && !cwd.trim().isEmpty()) {
            builder.directory(new File(cwd));
        }
        return new NativeXioBridgeClient(builder.start(), requestTimeoutMs);
    }

    @Override
    public BridgeStateResponse initialize(String sessionId,
                                          String scenarioRoot,
                                          String startup,
                                          int xioReceivePort,
                                          List<DebugBreakpointGroup> breakpoints) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("sessionId", sessionId);
        payload.put("scenarioRoot", scenarioRoot);
        payload.put("startup", startup);
        payload.put("xioReceivePort", xioReceivePort);
        payload.put("breakpoints", breakpoints);
        return sendForState("initialize", payload);
    }

    @Override
    public BridgeStateResponse setBreakpoints(String filePath, List<Integer> lines) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("filePath", filePath);
        payload.put("lines", lines);
        return sendForState("setBreakpoints", payload);
    }

    @Override
    public BridgeStateResponse command(String command) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("command", command);
        return sendForState("command", payload);
    }

    @Override
    public BridgeStateResponse state() {
        return sendForStateAssignOvertime("state", new HashMap<>(),assignTimeOut);
    }

    @Override
    public List<DebugVariable> variables() {
        JsonNode response = sendAssignOverTime("variables", new HashMap<>(),assignTimeOut);
        List<DebugVariable> result = new ArrayList<>();
        JsonNode variables = response.get("variables");
        if (variables != null && variables.isArray()) {
            for (JsonNode variable : variables) {
                result.add(MAPPER.convertValue(variable, DebugVariable.class));
            }
        }
        return result;
    }

    @Override
    public List<DebugStackFrame> callStack() {
        JsonNode response = sendAssignOverTime("callStack", new HashMap<>(),assignTimeOut);
        List<DebugStackFrame> result = new ArrayList<>();
        JsonNode frames = response.get("callStack");
        if (frames != null && frames.isArray()) {
            for (JsonNode frame : frames) {
                result.add(MAPPER.convertValue(frame, DebugStackFrame.class));
            }
        }
        return result;
    }

    @Override
    public BridgeStateResponse stop() {
        try {
            return sendForState("stop", new HashMap<>());
        } finally {
            close();
        }
    }

    @Override
    public void close() {
        scheduler.shutdownNow();
        if (process.isAlive()) {
            process.destroyForcibly();
        }
    }

    private BridgeStateResponse sendForStateAssignOvertime(String type, Map<String, Object> payload,Long timeout) {
        JsonNode response = sendAssignOverTime(type, payload,timeout);
        BridgeStateResponse state = MAPPER.convertValue(response, BridgeStateResponse.class);
        List<DebugDiagnostic> diagnostics = takeStderrDiagnostics();
        if (!diagnostics.isEmpty()) {
            if (state.getDiagnostics() == null) {
                state.setDiagnostics(new ArrayList<>());
            }
            state.getDiagnostics().addAll(diagnostics);
        }
        return state;
    }

    private BridgeStateResponse sendForState(String type, Map<String, Object> payload) {
        return sendForStateAssignOvertime(type,payload,null);
    }

    private JsonNode sendAssignOverTime(String type, Map<String, Object> payload,Long timeout) {
        int id = nextId.getAndIncrement();
        Map<String, Object> request = new HashMap<>(payload);
        request.put("id", id);
        request.put("type", type);
        CompletableFuture<JsonNode> future = new CompletableFuture<>();
        pending.put(id, future);

        long requestTimeOut = timeout == null ? requestTimeoutMs : timeout;

        scheduler.schedule(() -> {
            CompletableFuture<JsonNode> removed = pending.remove(id);
            if (removed != null) {
                removed.completeExceptionally(new TimeoutException("Native XIO bridge request timed out: " + type));
            }
        }, requestTimeOut, TimeUnit.MILLISECONDS);

        try {
            synchronized (writer) {
                writer.write(MAPPER.writeValueAsString(request));
                writer.newLine();
                writer.flush();
            }
            JsonNode response = future.get(requestTimeOut + 1000, TimeUnit.MILLISECONDS);
//            JsonNode response = future.get();
            if (response.has("ok") && !response.get("ok").asBoolean()) {
                throw new IllegalStateException(response.has("error") ? response.get("error").asText() : "Native XIO bridge request failed");
            }
            return response;
        } catch (Exception e) {
            pending.remove(id);
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    private JsonNode send(String type, Map<String, Object> payload) {
        return sendAssignOverTime(type,payload,null);
    }

    private void startReaderThreads() {
        Thread stdout = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    handleLine(line);
                }
            } catch (IOException e) {
                log.warn("Native XIO bridge stdout reader failed", e);
            }
        }, "native-xio-bridge-stdout");
        stdout.setDaemon(true);
        stdout.start();

        Thread stderr = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    synchronized (stderrBuffer) {
                        stderrBuffer.append(line).append('\n');
                    }
                }
            } catch (IOException e) {
                log.warn("Native XIO bridge stderr reader failed", e);
            }
        }, "native-xio-bridge-stderr");
        stderr.setDaemon(true);
        stderr.start();
    }

    private void handleLine(String line) {
        try {
            JsonNode response = MAPPER.readTree(line);
            if (!response.has("id")) {
                return;
            }
            int id = response.get("id").asInt();
            CompletableFuture<JsonNode> future = pending.remove(id);
            if (future != null) {
                future.complete(response);
            }
        } catch (IOException e) {
            log.debug("Ignoring non-json native bridge output: {}", line);
        }
    }

    private List<DebugDiagnostic> takeStderrDiagnostics() {
        String stderr;
        synchronized (stderrBuffer) {
            stderr = stderrBuffer.toString();
            stderrBuffer.setLength(0);
        }
        List<DebugDiagnostic> diagnostics = new ArrayList<>();
        if (stderr.trim().isEmpty()) {
            return diagnostics;
        }
        String[] lines = stderr.split("\\r?\\n");
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                diagnostics.add(DebugDiagnostic.of("info", line.trim()));
            }
        }
        return diagnostics;
    }
}
