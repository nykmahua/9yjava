package com.vire.code.scenario.scenario.debug;

import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.scenario.scenario.debug.DebugMissionLauncher.DebugLaunch;
import com.vire.code.scenario.scenario.debug.DebugModels.BridgeStateResponse;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugBreakpointGroup;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugDiagnostic;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugSessionSnapshot;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugStackFrame;
import com.vire.code.scenario.scenario.debug.DebugModels.DebugVariable;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.scenario.scenario.utils.WsUtil;

import javax.websocket.Session;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

public class DebugSessionManager {

    private final DebugMissionLauncher missionLauncher;
    private final DebugBridgeFactory bridgeFactory;
    private final Map<String, DebugRuntime> sessions = new ConcurrentHashMap<>();

    public DebugSessionManager(DebugMissionLauncher missionLauncher, DebugBridgeFactory bridgeFactory) {
        this.missionLauncher = missionLauncher;
        this.bridgeFactory = bridgeFactory;
    }

    public DebugSessionSnapshot create(String sessionId, String scenarioRoot, String startup) {
        DebugRuntime runtime = new DebugRuntime(sessionId, scenarioRoot, startup);
        sessions.put(sessionId, runtime);
        runtime.state = "ready";
        runtime.diagnostics.add(DebugDiagnostic.of("info", "Debug session is ready. Send DEBUG_START to launch mission with XIO debugging."));
        return snapshot(runtime);
    }

    public DebugSessionSnapshot start(Session session,
                                      List<DebugBreakpointGroup> breakpoints,
                                      BiConsumer<String, Boolean> logConsumer,
                                      Boolean runner,
                                      String scenarioEditId) {
        DebugRuntime runtime = require(session.getId());
        synchronized (runtime) {
            stopProcesses(runtime);
            runtime.breakpoints = normalizeBreakpointGroups(breakpoints);
            try {

                DebugLaunch launch = missionLauncher.start(session.getId(), runtime.scenarioRoot, runtime.startup,runner);
                runtime.process = launch.getProcess();
                runtime.mission = launch.getRecord();
                runtime.state = "starting";
                runtime.diagnostics.add(0, DebugDiagnostic.of("info",
                        "mission started with Wizard-compatible XIO debug settings on port " + runtime.mission.getXioReceivePort() + "."));
                streamMissionOutput(runtime, logConsumer);

                if (runner) {
                    String result = ScenarioNativeUtil.getInstance().InsertTempXIOInfo(ScenarioCacheUtil.getNativeId(scenarioEditId),runtime.scenarioRoot,runtime.startup);
                    sendWs(session,"DEBUG_SIMULATION_INIT",null);
                }

//                Thread.sleep(10000);

                runtime.bridge = bridgeFactory.start();

                applyBridgeState(runtime, runtime.bridge.initialize(
                        session.getId(),
                        runtime.scenarioRoot,
                        runtime.startup,
                        runtime.mission.getXioReceivePort(),
                        new ArrayList<>()));
                waitForBridgeReady(runtime);

                for (DebugBreakpointGroup breakpoint : runtime.breakpoints) {
                    BridgeStateResponse state = runtime.bridge.setBreakpoints(
                            toBridgeFilePath(runtime.scenarioRoot, breakpoint.getFilePath()),
                            breakpoint.getLines());
                    applyBridgeState(runtime, state);
                }
                applyBridgeState(runtime, runtime.bridge.command("continueFast"));
                runtime.diagnostics.add(0, DebugDiagnostic.of("info",
                        "Native XIO bridge attached; " + countBreakpoints(runtime.breakpoints) + " breakpoint(s) synchronized; mission resumed in fast debug mode."));
            } catch (Exception e) {
                runtime.state = "error";
                runtime.diagnostics.add(0, DebugDiagnostic.of("error", e.getMessage()));
                throw new IllegalStateException(e.getMessage(), e);
            }
            return snapshot(runtime);
        }
    }

    public DebugSessionSnapshot setBreakpoints(String sessionId, String filePath, List<Integer> lines) {
        DebugRuntime runtime = require(sessionId);
        synchronized (runtime) {
            String normalizedFilePath = normalizePath(filePath);
            List<Integer> normalizedLines = normalizeLines(lines);
            List<DebugBreakpointGroup> next = new ArrayList<>();
            for (DebugBreakpointGroup group : runtime.breakpoints) {
                if (!Objects.equals(group.getFilePath(), normalizedFilePath)) {
                    next.add(group);
                }
            }
            if (!normalizedLines.isEmpty()) {
                DebugBreakpointGroup group = new DebugBreakpointGroup();
                group.setFilePath(normalizedFilePath);
                group.setLines(normalizedLines);
                next.add(group);
            }
            runtime.breakpoints = sortBreakpointGroups(next);
            if (runtime.bridge != null) {
                BridgeStateResponse state = runtime.bridge.setBreakpoints(
                        toBridgeFilePath(runtime.scenarioRoot, normalizedFilePath),
                        normalizedLines);
                applyBridgeState(runtime, state);
            }
            return snapshot(runtime);
        }
    }

    public DebugSessionSnapshot command(String sessionId, String command) {
        DebugRuntime runtime = require(sessionId);
        synchronized (runtime) {
            if (runtime.bridge == null) {
                runtime.diagnostics.add(0, DebugDiagnostic.of("warning", "Native XIO bridge is not available."));
                return snapshot(runtime);
            }
            applyBridgeState(runtime, runtime.bridge.command(command));
            return snapshot(runtime);
        }
    }

    public List<DebugVariable> variables(String sessionId) {
        DebugRuntime runtime = require(sessionId);
        synchronized (runtime) {
            return runtime.bridge == null ? new ArrayList<>() : runtime.bridge.variables();
        }
    }

    public List<DebugStackFrame> callStack(String sessionId) {
        DebugRuntime runtime = require(sessionId);
        synchronized (runtime) {
            return runtime.bridge == null ? new ArrayList<>() : runtime.bridge.callStack();
        }
    }

    public DebugSessionSnapshot state(String sessionId) {
        DebugRuntime runtime = require(sessionId);
        synchronized (runtime) {
            if (runtime.bridge != null && !"stopped".equals(runtime.state)) {
                applyBridgeState(runtime, runtime.bridge.state());
            }
            return snapshot(runtime);
        }
    }

    public DebugSessionSnapshot restart(Session session, BiConsumer<String, Boolean> logConsumer, String scenarioEditId) {
        DebugRuntime runtime = require(session.getId());
        List<DebugBreakpointGroup> breakpoints;
        synchronized (runtime) {
            breakpoints = normalizeBreakpointGroups(runtime.breakpoints);
            stopProcesses(runtime);
        }
        return start(session, breakpoints, logConsumer,false,scenarioEditId);
    }

    public DebugSessionSnapshot stop(String sessionId) {
        DebugRuntime runtime = sessions.get(sessionId);
        if (runtime == null) {
            return null;
        }
        synchronized (runtime) {
            stopProcesses(runtime);
            runtime.state = "stopped";
            runtime.diagnostics.add(0, DebugDiagnostic.of("info", "Debug session stopped."));
            return snapshot(runtime);
        }
    }

    public Process getProcess(String sessionId) {
        DebugRuntime runtime = sessions.get(sessionId);
        return runtime == null ? null : runtime.process;
    }

    public DebugSessionSnapshot remove(String sessionId) {
        DebugRuntime runtime = sessions.remove(sessionId);
        if (runtime == null) {
            return null;
        }
        synchronized (runtime) {
            stopProcesses(runtime);
            runtime.state = "stopped";
            return snapshot(runtime);
        }
    }

    public void stopAll() {
        for (String sessionId : new ArrayList<>(sessions.keySet())) {
            remove(sessionId);
        }
    }

    static List<DebugBreakpointGroup> normalizeBreakpointGroups(List<DebugBreakpointGroup> groups) {
        List<DebugBreakpointGroup> result = new ArrayList<>();
        if (groups == null) {
            return result;
        }
        for (DebugBreakpointGroup group : groups) {
            if (group == null || group.getFilePath() == null || group.getFilePath().trim().isEmpty()) {
                continue;
            }
            List<Integer> lines = normalizeLines(group.getLines());
            if (lines.isEmpty()) {
                continue;
            }
            DebugBreakpointGroup normalized = new DebugBreakpointGroup();
            normalized.setFilePath(normalizePath(group.getFilePath()));
            normalized.setLines(lines);
            result.add(normalized);
        }
        return sortBreakpointGroups(result);
    }

    static String normalizePath(String path) {
        return path == null ? "" : path.replace('\\', '/').replaceAll("^/+", "");
    }

    static List<Integer> normalizeLines(List<Integer> lines) {
        List<Integer> result = new ArrayList<>();
        if (lines == null) {
            return result;
        }
        for (Integer line : lines) {
            if (line != null && line > 0 && !result.contains(line)) {
                result.add(line);
            }
        }
        result.sort(Integer::compareTo);
        return result;
    }

    private static List<DebugBreakpointGroup> sortBreakpointGroups(List<DebugBreakpointGroup> groups) {
        groups.sort(Comparator.comparing(DebugBreakpointGroup::getFilePath));
        return groups;
    }

    private DebugRuntime require(String sessionId) {
        DebugRuntime runtime = sessions.get(sessionId);
        if (runtime == null) {
            throw new IllegalStateException("Debug session not found: " + sessionId);
        }
        return runtime;
    }

    private void streamMissionOutput(DebugRuntime runtime, BiConsumer<String, Boolean> logConsumer) {
        Thread thread = new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(runtime.process.getInputStream(), Charset.defaultCharset()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    logConsumer.accept(line, false);
                }
                int exitCode = runtime.process.waitFor();
                synchronized (runtime) {
                    if (runtime.mission != null) {
                        runtime.mission.setExitCode(exitCode);
                        runtime.mission.setState("stopped");
                    }
                    if (!"stopped".equals(runtime.state)) {
                        runtime.state = exitCode == 1 ? "stopped" : "error";
                    }
                }
                logConsumer.accept(String.valueOf(exitCode), true);
            } catch (Exception e) {
                synchronized (runtime) {
                    runtime.state = "error";
                    runtime.diagnostics.add(0, DebugDiagnostic.of("error", e.getMessage()));
                }
            }
        }, "debug-mission-" + runtime.sessionId);
        thread.setDaemon(true);
        thread.start();
    }

    private void waitForBridgeReady(DebugRuntime runtime) {
        long deadline = System.currentTimeMillis() + 10000L;
        while ("starting".equals(runtime.state) && System.currentTimeMillis() < deadline) {
            try {
                Thread.sleep(100L);
                if (runtime.bridge != null) {
                    applyBridgeState(runtime, runtime.bridge.state());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                runtime.diagnostics.add(0, DebugDiagnostic.of("warning", "Waiting for native XIO bridge readiness failed: " + e.getMessage()));
                return;
            }
        }
        if ("starting".equals(runtime.state)) {
            runtime.diagnostics.add(0, DebugDiagnostic.of("warning", "Native XIO bridge is still starting; breakpoints will be synchronized anyway."));
        }
    }

    private void stopProcesses(DebugRuntime runtime) {
        if (runtime.bridge != null) {
            try {
                runtime.bridge.stop();
            } catch (Exception ignored) {
                try {
                    runtime.bridge.close();
                } catch (IOException ignoredClose) {
                    // ignore
                }
            }
            runtime.bridge = null;
        }
        if (runtime.process != null && runtime.process.isAlive()) {
            runtime.process.destroyForcibly();
        }
        if (runtime.mission != null) {
            runtime.mission.setState("stopped");
            if (runtime.mission.getExitCode() == null && runtime.process != null && !runtime.process.isAlive()) {
                try {
                    runtime.mission.setExitCode(runtime.process.exitValue());
                } catch (IllegalThreadStateException ignored) {
                    // ignore
                }
            }
        }
    }

    private void applyBridgeState(DebugRuntime runtime, BridgeStateResponse state) {
        if (state == null) {
            return;
        }
        if (state.getState() != null) {
            runtime.state = state.getState();
        }
        if (state.getCurrentLocation() != null) {
            state.getCurrentLocation().setFilePath(toUiFilePath(runtime.scenarioRoot, state.getCurrentLocation().getFilePath()));
            runtime.currentLocation = state.getCurrentLocation();
        } else if (state.getCurrentLocation() == null && state.getState() != null) {
            runtime.currentLocation = null;
        }
        if (state.getBreakpoints() != null) {
            DebugBreakpointGroup accepted = new DebugBreakpointGroup();
            accepted.setFilePath(toUiFilePath(runtime.scenarioRoot, state.getBreakpoints().getFilePath()));
            accepted.setLines(normalizeLines(state.getBreakpoints().getLines()));
            List<DebugBreakpointGroup> next = new ArrayList<>();
            for (DebugBreakpointGroup group : runtime.breakpoints) {
                if (!Objects.equals(group.getFilePath(), accepted.getFilePath())) {
                    next.add(group);
                }
            }
            if (!accepted.getLines().isEmpty()) {
                next.add(accepted);
            }
            runtime.breakpoints = sortBreakpointGroups(next);
        }
        if (state.getDiagnostics() != null && !state.getDiagnostics().isEmpty()) {
            runtime.diagnostics.addAll(0, state.getDiagnostics());
            if (runtime.diagnostics.size() > 80) {
                runtime.diagnostics = new ArrayList<>(runtime.diagnostics.subList(0, 80));
            }
        }
    }

    private static String toBridgeFilePath(String scenarioRoot, String filePath) {
        Path path = Paths.get(filePath);
        if (path.isAbsolute()) {
            return path.toString();
        }
        return Paths.get(scenarioRoot, filePath).toAbsolutePath().toString();
    }

    private static String toUiFilePath(String scenarioRoot, String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return filePath;
        }
        Path path = Paths.get(filePath);
        if (!path.isAbsolute()) {
            return normalizePath(filePath);
        }
        Path root = Paths.get(scenarioRoot).toAbsolutePath().normalize();
        Path absolute = path.toAbsolutePath().normalize();
        if (absolute.startsWith(root)) {
            return root.relativize(absolute).toString().replace('\\', '/');
        }
        return normalizePath(filePath);
    }

    private static int countBreakpoints(List<DebugBreakpointGroup> groups) {
        int count = 0;
        for (DebugBreakpointGroup group : groups) {
            count += group.getLines() == null ? 0 : group.getLines().size();
        }
        return count;
    }

    private DebugSessionSnapshot snapshot(DebugRuntime runtime) {
        DebugSessionSnapshot snapshot = new DebugSessionSnapshot();
        snapshot.setId(runtime.sessionId);
        snapshot.setState(runtime.state);
        snapshot.setScenarioRoot(runtime.scenarioRoot);
        snapshot.setStartup(runtime.startup);
        snapshot.setCurrentLocation(runtime.currentLocation);
        snapshot.setBreakpoints(normalizeBreakpointGroups(runtime.breakpoints));
        snapshot.setDiagnostics(new ArrayList<>(runtime.diagnostics));
        snapshot.setMission(runtime.mission);
        return snapshot;
    }

    private static class DebugRuntime {
        private final String sessionId;
        private final String scenarioRoot;
        private final String startup;
        private String state = "starting";
        private Process process;
        private DebugBridgeSession bridge;
        private DebugMissionRecord mission;
        private DebugModels.DebugLocation currentLocation;
        private List<DebugBreakpointGroup> breakpoints = new ArrayList<>();
        private List<DebugDiagnostic> diagnostics = new ArrayList<>();

        private DebugRuntime(String sessionId, String scenarioRoot, String startup) {
            this.sessionId = sessionId;
            this.scenarioRoot = scenarioRoot;
            this.startup = startup;
        }
    }


    private void sendWs(Session session, String type, Object data) {
        HashMap<String, Object> msgMap = new HashMap<>();
        msgMap.put("type", type);
        msgMap.put("msg", data);
        WsUtil.sendMessage(session, JacksonUtil.toJsonStr(msgMap));
    }
}
