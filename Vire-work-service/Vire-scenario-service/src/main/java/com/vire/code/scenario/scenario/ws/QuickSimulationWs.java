package com.vire.code.scenario.scenario.ws;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import com.vire.code.base.common.InputStreamMultipartFile;
import com.vire.code.base.entity.form.NodeHeartBeatForm;
import com.vire.code.base.entity.form.TaskResultNotifyForm;
import com.vire.code.base.feign.TaskFeignClient;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.debug.DebugBridgeFactory;
import com.vire.code.scenario.scenario.debug.DebugMessage;
import com.vire.code.scenario.scenario.debug.DebugMissionLauncher;
import com.vire.code.scenario.scenario.debug.DebugModels;
import com.vire.code.scenario.scenario.debug.DebugSessionManager;
import com.vire.code.scenario.scenario.debug.NativeXioBridgeFactory;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordAddReq;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordEmptyAddReq;
import com.vire.code.scenario.scenario.enums.ReplayRecordTypeEnum;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.scenario.scenario.utils.WsUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.commons.util.InetUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.websocket.CloseReason;
import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@ServerEndpoint("/ws/quickSimulation/")
@Component
public class QuickSimulationWs {

    private static String ewxBinPath = "";
    private static String debugBridgePath = "";
    private static String debugLogServerHost = "localhost";
    private static Integer debugLogServerPort = 18888;
    private static Long debugBridgeRequestTimeoutMs = 30000L;
    private static Integer port;
    private static InetUtils inetUtils;
    private static IReplayRecordService replayRecordService;
    private static TaskFeignClient taskFeignClient;
    private static DebugSessionManager debugSessionManager;

    private static final String NODE_ID = UUID.fastUUID().toString(true);
    private static final Integer STATUS = 0;
    private static final Integer TYPE = 2;
    private static final int RUN_MODE_FRAME_STEP = 1;
    private static final int RUN_MODE_REALTIME_FRAME_STEP = 2;

    private static final ConcurrentHashMap<String, Process> processMap = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, NodeHeartBeatForm.TaskHeartBeatInfo> taskInfos = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Boolean> debugSessions = new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<String,ScenarioCache> SCENARIO_MAP = new ConcurrentHashMap<>();

    /** 用于记录人在回路仿真运行 session id;  KEY:想定编辑ID；VALUE:sessionID */
    private static final ConcurrentHashMap<String,Session> RUNNER_SCENARIO_MAP = new ConcurrentHashMap<>();

    private String cachePath;
    private String startupFile;

    @Data
    private static class ScenarioCache {

        private String scenarioEditId;

        private String startupFile;

        private Long scenarioFileId;

        private String scenarioName;

        private Long userId;

    }


    @Value(value = "${server.port}")
    public void setPort(Integer port) {
        QuickSimulationWs.port = port;
    }

    @Autowired
    public void setInetUtils(InetUtils inetUtils) {
        QuickSimulationWs.inetUtils = inetUtils;
    }

    @Value("${ewx.bin-path:}")
    public void setEwxBinPath(String ewxBinPath) {
        QuickSimulationWs.ewxBinPath = ewxBinPath;
    }

    @Value("${ewx.debug.bridge-path:}")
    public void setDebugBridgePath(String debugBridgePath) {
        QuickSimulationWs.debugBridgePath = debugBridgePath;
    }

    @Value("${ewx.debug.log-server-host:localhost}")
    public void setDebugLogServerHost(String debugLogServerHost) {
        QuickSimulationWs.debugLogServerHost = debugLogServerHost;
    }

    @Value("${ewx.debug.log-server-port:18888}")
    public void setDebugLogServerPort(Integer debugLogServerPort) {
        QuickSimulationWs.debugLogServerPort = debugLogServerPort;
    }

    @Value("${ewx.debug.bridge-request-timeout-ms:30000}")
    public void setDebugBridgeRequestTimeoutMs(Long debugBridgeRequestTimeoutMs) {
        QuickSimulationWs.debugBridgeRequestTimeoutMs = debugBridgeRequestTimeoutMs;
    }

    @Autowired
    public void setReplayRecordService(IReplayRecordService replayRecordService) {
        QuickSimulationWs.replayRecordService = replayRecordService;
    }

    @Autowired
    public void setTaskFeignClient(TaskFeignClient taskFeignClient) {
        QuickSimulationWs.taskFeignClient = taskFeignClient;
    }

    @PostConstruct
    public void init() {
        initDebugSessionManager();
        Thread heartBeatThread = new Thread(this::heartBeatTask, "quick-simulation-heartbeat");
        heartBeatThread.setDaemon(true);
        heartBeatThread.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            processMap.forEach((k, v) -> v.destroyForcibly());
            if (debugSessionManager != null) {
                debugSessionManager.stopAll();
            }
            try {
                for (Map.Entry<String, NodeHeartBeatForm.TaskHeartBeatInfo> entry : taskInfos.entrySet()) {
                    taskFeignClient.notify(genFailNotify(entry.getValue(), tmpFilePath(entry.getKey())));
                }
            } catch (Exception ignored) {
            }
            taskInfos.clear();
        }));
    }

    @OnOpen
    public void onOpen(Session session) {
        String scenarioEditId = WsUtil.getStringQueryParam(session, "scenarioEditId", true);
        long scenarioId = WsUtil.getLongQueryParam(session, "scenarioId", true);
        String startUpFile = WsUtil.getStringQueryParam(session, "startUpFile", true);
        Integer runMode = WsUtil.getIntegerQueryParam(session, "runMode", false);
        Boolean debug = WsUtil.getBoolQueryParam(session, "debug", false);
        Long scenarioFileId = WsUtil.getLongQueryParam(session, "scenarioFileId", false);
        Long userId = WsUtil.getLongQueryParam(session, "userId", false);

        ScenarioCache scenarioCache = new ScenarioCache();
        scenarioCache.setScenarioEditId(scenarioEditId);
        scenarioCache.setStartupFile(startUpFile);
        scenarioCache.setScenarioFileId(scenarioFileId);
        scenarioCache.setUserId(userId);
        SCENARIO_MAP.put(session.getId(),scenarioCache);

        log.info("quick simulation websocket open, sessionId:{}, scenarioEditId:{}, scenarioId:{}, startUpFile:{}, debug:{}",
                session.getId(), scenarioEditId, scenarioId, startUpFile, debug);
        if (Boolean.TRUE.equals(debug)) {
            startDebugSimulationSession(session, scenarioEditId, startUpFile);
            return;
        }
        if (runMode != null) {
            startQuickSimulation(session, scenarioEditId, runMode, startUpFile);
        }
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        if (!Boolean.TRUE.equals(debugSessions.get(session.getId()))) {
            return;
        }
        DebugMessage debugMessage = JsonObjectUtil.readValue(message, DebugMessage.class);

        handlerRunnerSimulation(debugMessage.getRunner(),session);

        try {
            switch (StringUtils.defaultString(debugMessage.getType())) {
                case "DEBUG_START":
                    handleDebugStart(session, debugMessage);
                    break;
                case "DEBUG_STATE":
                    sendWs(session, "DEBUG_VARIABLES", debugSessionManager.variables(session.getId()));
                    sendWs(session, "DEBUG_CALL_STACK", debugSessionManager.callStack(session.getId()));
                    sendWs(session, "DEBUG_STATE", debugSessionManager.state(session.getId()));
                    break;
                case "DEBUG_SET_BREAKPOINTS":
                    sendWs(session, "DEBUG_BREAKPOINTS",
                            debugSessionManager.setBreakpoints(session.getId(), debugMessage.getFilePath(), debugMessage.getLines()));
                    break;
                case "DEBUG_COMMAND":
                    debugSessionManager.command(session.getId(), debugMessage.getCommand());
//                    sendWs(session, "DEBUG_STATE", );
                    break;
                case "DEBUG_VARIABLES":
                    sendWs(session, "DEBUG_VARIABLES", debugSessionManager.variables(session.getId()));
                    break;
                case "DEBUG_CALL_STACK":
                    sendWs(session, "DEBUG_CALL_STACK", debugSessionManager.callStack(session.getId()));
                    break;
                case "DEBUG_STOP":
                    stopDebugSession(session);
                    deleteXIO(session.getId());
                    break;
                case "DEBUG_RESTART":
                    handleDebugRestart(session);
                    sendWs(session, "DEBUG_VARIABLES", debugSessionManager.variables(session.getId()));
                    sendWs(session, "DEBUG_CALL_STACK", debugSessionManager.callStack(session.getId()));
                    sendWs(session, "DEBUG_STATE", debugSessionManager.state(session.getId()));
                    break;
                default:
                    sendWs(session, "DEBUG_DIAGNOSTIC",
                            DebugModels.DebugDiagnostic.of("warning", "Unknown debug message type: " + debugMessage.getType()));
                    break;
            }
        } catch (Exception e) {
            log.error("script debug message failed, sessionId:{}", session.getId(), e);
            sendWs(session, "DEBUG_DIAGNOSTIC", DebugModels.DebugDiagnostic.of("error", e.getMessage()));
        }
    }

    private void handlerRunnerSimulation(Boolean runner, Session session) {
        if (!runner) {
            return;
        }
        ScenarioCache scenarioCache = SCENARIO_MAP.get(session.getId());
        RUNNER_SCENARIO_MAP.put(scenarioCache.getScenarioEditId(),session);
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        log.info("quick simulation websocket closed, sessionId:{}, reason:{}", session.getId(), closeReason);
        Process process = processMap.remove(session.getId());
        if (process != null && process.isAlive()) {
            process.destroyForcibly();
        }
        if (Boolean.TRUE.equals(debugSessions.remove(session.getId())) && debugSessionManager != null) {
            debugSessionManager.remove(session.getId());
        }

        boolean successFlag = process == null || exitCode(process) == 0;
        notifyEnd(session, successFlag);
        taskInfos.remove(session.getId());
        cleanTempLog(session);
        uploadReplayIfPresent(session);
        cleanScenarioCache(session);
        deleteXIO(session.getId());

        deleteScenarioCache(session.getId());
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("quick simulation websocket error, session: {}", session, throwable);
        try {
            deleteXIO(session.getId());
            deleteScenarioCache(session.getId());
            session.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void deleteScenarioCache(String sessionId) {
        ScenarioCache scenarioCache = SCENARIO_MAP.get(sessionId);
        String scenarioEditId = scenarioCache.getScenarioEditId();

        SCENARIO_MAP.remove(sessionId);
        try {
            Session session = RUNNER_SCENARIO_MAP.remove(scenarioEditId);
            if (session != null) {
                session.close();
            }
        }catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startQuickSimulation(Session session, String scenarioEditId, int runMode, String startUpFile) {
        Path path = Paths.get(ewxBinPath, "DASIM.Mission");
        String localPath = ScenarioCacheUtil.getScenarioLocalCopy(scenarioEditId);
        cachePath = localPath;

        ProcessBuilder builder = new ProcessBuilder();
        builder.directory(new File(localPath));
        builder.command(path.toAbsolutePath().toString(), convertRunMode(runMode), new File(localPath, startUpFile).getAbsolutePath());
        builder.redirectErrorStream(true);
        cleanTempLog(session);

        Process process;
        try {
            log.info("starting process: command:{}, workdir:{}", StringUtils.join(builder.command(), " "), localPath);
            process = builder.start();
        } catch (IOException e) {
            log.error("failed to start mission", e);
            throw new RuntimeException(e);
        }
        processMap.put(session.getId(), process);
        taskInfos.put(session.getId(), genTaskInfo(session));
        streamNormalMission(session, process, localPath);
        startPingThread(session);
        notifyStart(session);
    }

    private void startDebugSimulationSession(Session session, String scenarioEditId, String startUpFile) {
        initDebugSessionManager();
        String localPath = ScenarioCacheUtil.getScenarioLocalCopy(scenarioEditId);
        ScenarioCacheUtil.setLocalCopyPath(scenarioEditId,localPath);
//        String localPath = ScenarioCacheUtil.getScenarioLocalCache(scenarioEditId);
        startupFile = startUpFile;
        cachePath = localPath;
        cleanTempLog(session);
        debugSessions.put(session.getId(), true);
        sendWs(session, "DEBUG_READY", debugSessionManager.create(session.getId(), localPath, startUpFile));
        startPingThread(session);
    }

    private void handleDebugStart(Session session, DebugMessage debugMessage) {
        if (!taskInfos.containsKey(session.getId())) {
            taskInfos.put(session.getId(), genTaskInfo(session));
            notifyStart(session);
        }
        ScenarioCache scenarioCache = SCENARIO_MAP.get(session.getId());
        DebugModels.DebugSessionSnapshot snapshot = debugSessionManager.start(
                session,
                debugMessage.getBreakpoints(),
                (line, completed) -> sendSimulationOutput(session, line, completed),
                debugMessage.getRunner(),
                scenarioCache.getScenarioEditId());
        Process process = debugSessionManager.getProcess(session.getId());
        if (process != null) {
            processMap.put(session.getId(), process);
        }
        sendWs(session, "DEBUG_SESSION", snapshot);
    }

    private void handleDebugRestart(Session session) {
        ScenarioCache scenarioCache = SCENARIO_MAP.get(session.getId());
        DebugModels.DebugSessionSnapshot snapshot = debugSessionManager.restart(
                session,
                (line, completed) -> sendSimulationOutput(session, line, completed),
                scenarioCache.getScenarioEditId());
        Process process = debugSessionManager.getProcess(session.getId());
        if (process != null) {
            processMap.put(session.getId(), process);
        }
        sendWs(session, "DEBUG_SESSION", snapshot);
    }

    private void stopDebugSession(Session session) {
        Process process = processMap.remove(session.getId());
        if (process != null && process.isAlive()) {
            process.destroyForcibly();
        }
        sendWs(session, "DEBUG_STOPPED", debugSessionManager.stop(session.getId()));
    }

    private void streamNormalMission(Session session, Process process, String localPath) {
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String replacedLocalPath = localPath.replace("\\", "/");
                String line;
                while (session.isOpen() && (line = reader.readLine()) != null) {
                    String replace = normalizeLogLine(line, replacedLocalPath);
                    sendSimulationLog(session, replace);
                    FileUtil.appendString(replace + "\n", tmpFilePath(session), StandardCharsets.UTF_8);
                }
                if (session.isOpen()) {
                    sendSimulationCompleted(session, process.exitValue() == 0);
                    session.close();
                }
            } catch (IOException e) {
                log.error("simulation log thread failed", e);
            }
        }, "quick-simulation-" + session.getId()).start();
    }

    private void sendSimulationOutput(Session session, String line, Boolean completed) {
        if (Boolean.TRUE.equals(completed)) {
            if ("1".equals(line)) {
                sendSimulationCompletedStop(session);
            } else {
                sendSimulationCompleted(session, "0".equals(line));
            }
            return;
        }
        String localPath = StringUtils.defaultString(cachePath).replace("\\", "/");
        String replace = normalizeLogLine(line, localPath);
        sendSimulationLog(session, replace);
        FileUtil.appendString(replace + "\n", tmpFilePath(session), StandardCharsets.UTF_8);
    }

    private String normalizeLogLine(String line, String replacedLocalPath) {
        String replace = line.replace("\\", "/");
        if (StringUtils.isNotBlank(replacedLocalPath)) {
            replace = replace.replace(replacedLocalPath + "/", "");
        }
        return dealLogLine(replace);
    }

    private void sendSimulationLog(Session session, String line) {
        HashMap<String, Object> msgMap = new HashMap<>();
        msgMap.put("type", "SIMULATION_LOG");
        msgMap.put("msg", line + "\n");
        WsUtil.sendMessage(session, JacksonUtil.toJsonStr(msgMap));
    }

    private void sendSimulationCompleted(Session session, boolean success) {
        HashMap<String, Object> msgMap = new HashMap<>();
        msgMap.put("type", "SIMULATION_COMPLETED");
        msgMap.put("msg", success);
        WsUtil.sendMessage(session, JacksonUtil.toJsonStr(msgMap));
    }

    private void sendSimulationCompletedStop(Session session) {
        HashMap<String, Object> msgMap = new HashMap<>();
        msgMap.put("type", "DEBUG_OVER");
        msgMap.put("msg", "debug_over");
        WsUtil.sendMessage(session, JacksonUtil.toJsonStr(msgMap));
    }

    private void startPingThread(Session session) {
        new Thread(() -> {
            int count = 0;
            while (true) {
                try {
                    Thread.sleep(6000);
                    HashMap<String, Object> msgMap = new HashMap<>();
                    msgMap.put("type", "SIMULATION_PING");
                    msgMap.put("msg", "ping");
                    if (session.isOpen() && count <= 100) {
                        WsUtil.sendMessage(session, JacksonUtil.toJsonStr(msgMap));
                    } else {
                        break;
                    }
                    count++;
                } catch (Exception e) {
                    log.error("ping thread failed", e);
                    break;
                }
            }
        }, "quick-simulation-ping-" + session.getId()).start();
    }

    private void sendWs(Session session, String type, Object data) {
        HashMap<String, Object> msgMap = new HashMap<>();
        msgMap.put("type", type);
        msgMap.put("msg", data);
        WsUtil.sendMessage(session, JacksonUtil.toJsonStr(msgMap));
    }

    private void notifyStart(Session session) {
        try {
            NodeHeartBeatForm.TaskHeartBeatInfo info = taskInfos.get(session.getId());
            if (info == null) {
                throw new ServiceException("task info is missing");
            }
            TaskResultNotifyForm notifyForm = genStartNotify(info);
            Result<?> notify = taskFeignClient.notify(notifyForm);
            if (notify == null || !notify.isSuccess()) {
                throw new ServiceException(String.format("task start notify failed, params:%s, result:%s",
                        JSON.toJSONString(notifyForm), JSON.toJSONString(notify)));
            }
        } catch (Exception e) {
            log.error("task start notify failed", e);
        }
    }

    private void notifyEnd(Session session, boolean successFlag) {
        try {
            NodeHeartBeatForm.TaskHeartBeatInfo info = taskInfos.get(session.getId());
            if (info == null) {
                return;
            }
            TaskResultNotifyForm notifyForm = successFlag
                    ? genSuccessNotify(info, tmpFilePath(session))
                    : genFailNotify(info, tmpFilePath(session));
            Result<?> result = taskFeignClient.notify(notifyForm);
            if (result == null || !result.isSuccess()) {
                throw new ServiceException(String.format("task end notify failed, params:%s, result:%s",
                        JSON.toJSONString(notifyForm), JSON.toJSONString(result)));
            }
        } catch (Exception e) {
            log.error("task end notify failed", e);
        }
    }

    private void uploadReplayIfPresent(Session session) {
        if (StringUtils.isBlank(cachePath)) {
            return;
        }
        Long scenarioId = WsUtil.getLongQueryParam(session, "scenarioId", true);
        Long userId = WsUtil.getLongQueryParam(session, "userId", true);
        Boolean saveToMinio = WsUtil.getBoolQueryParam(session, "saveToMinio", false);
        String outPutDir = getOutPutDir();
        File outputDir = new File(cachePath, outPutDir);
        if (!outputDir.exists() || outputDir.isFile()) {
            log.info("replay output directory does not exist: {}", outputDir);
            return;
        }
        try {
            String scenarioName = WsUtil.getStringQueryParam(session, "scenarioName", true);
            String name = scenarioName + "_" + scenarioId + "_" + System.currentTimeMillis();

            Integer replayRecordType = getReplayRecordType(session);

            ReplayRecordEmptyAddReq emptyAddReq = new ReplayRecordEmptyAddReq();
            emptyAddReq.setName(name);
            emptyAddReq.setSourceId(scenarioId);
            emptyAddReq.setDescribed("");
            emptyAddReq.setUserId(userId);
            emptyAddReq.setType(replayRecordType);
            replayRecordService.emptyAddReplayRecord(emptyAddReq, 0L);

            ReplayRecordAddReq req = new ReplayRecordAddReq();
            long fileSize = -1;
            if (saveToMinio == null || saveToMinio) {
                File zipFile = new File(cachePath, "output-" + UUID.fastUUID().toString(true) + ".zip");
                ZipUtil.zip(outputDir.getAbsolutePath(), zipFile.getAbsolutePath(), false);
                fileSize = zipFile.length();
                req.setFile(Collections.singletonList(new InputStreamMultipartFile("file", zipFile)));
            } else {
                req.setOutputLocalPath(outputDir.getAbsolutePath());
            }
            req.setName(name);
            req.setSourceId(scenarioId);
            req.setDescribed("");
            req.setUserId(userId);
            req.setFileSize(fileSize);


            req.setType(replayRecordType);

            replayRecordService.addReplayFileForScenario(req, 0L);
        } catch (Exception e) {
            log.warn("upload replay failed", e);
        }
    }

    private Integer getReplayRecordType(Session session) {
        String scenarioEditId = WsUtil.getStringQueryParam(session, "scenarioEditId", true);

        ScenarioCacheUtil.OpenScenarioInfo cacheInfo = ScenarioCacheUtil.getCacheInfo(scenarioEditId);
        Boolean isMonteCarlo = cacheInfo.getIsMonteCarlo();
        return isMonteCarlo ? ReplayRecordTypeEnum.MONTE_CARLO.getType() : ReplayRecordTypeEnum.SIMULATION_RUN.getType();
    }

    private void cleanScenarioCache(Session session) {
        try {
            Boolean saveToMinio = WsUtil.getBoolQueryParam(session, "saveToMinio", false);
            if (StringUtils.isNotBlank(cachePath) && (saveToMinio == null || saveToMinio)) {
                ScenarioCacheUtil.safeCleanCache(cachePath);
            }
        } catch (Exception e) {
            log.warn("clean quick simulation cache failed", e);
        }
    }

    private void cleanTempLog(Session session) {
        try {
            FileUtil.del(FileUtil.getParent(tmpFilePath(session), 1));
        } catch (Exception ignored) {
        }
    }

    private String getOutPutDir() {
        List<String> listFileDirNew = listFileDir(cachePath);
        String outPutDir = "output";
        for (String dir : listFileDirNew) {
            List<String> fileNames = FileUtil.listFileNames(new File(cachePath, dir).getAbsolutePath());
            boolean match = fileNames.stream().anyMatch(n -> n.toLowerCase().endsWith(".aer"));
            if (match) {
                outPutDir = dir;
            }
        }
        return outPutDir;
    }

    private List<String> listFileDir(String path) {
        File[] files = new File(path).listFiles(File::isDirectory);
        if (files != null) {
            return Arrays.stream(files).map(File::getName).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    private void heartBeatTask() {
        boolean stop = false;
        while (!stop) {
            NodeHeartBeatForm nodeHeartBeatForm = new NodeHeartBeatForm();
            nodeHeartBeatForm.setId(NODE_ID);
            nodeHeartBeatForm.setStatus(STATUS);
            nodeHeartBeatForm.setType(TYPE);
            if (inetUtils != null) {
                nodeHeartBeatForm.setHttpEndpoint(String.format("http://%s:%s", inetUtils.findFirstNonLoopbackHostInfo().getIpAddress(), port));
            }
            nodeHeartBeatForm.setTaskInfos(new ArrayList<>(taskInfos.values()));
            try {
                Result<?> heartbeat = taskFeignClient.heartbeat(nodeHeartBeatForm);
                if (heartbeat == null || !heartbeat.isSuccess()) {
                    throw new ServiceException(String.format("heartbeat failed, params:%s, result:%s",
                            JSON.toJSONString(nodeHeartBeatForm), JSON.toJSONString(heartbeat)));
                }
            } catch (Exception e) {
                log.error("heartbeat failed, {}", e.getMessage());
            }
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                stop = true;
                log.error("heartbeat thread interrupted");
            }
        }
    }

    private String convertRunMode(int runMode) {
        switch (runMode) {
            case RUN_MODE_FRAME_STEP:
                return "-fs";
            case RUN_MODE_REALTIME_FRAME_STEP:
                return "-rt";
            default:
                return "-es";
        }
    }

    private NodeHeartBeatForm.TaskHeartBeatInfo genTaskInfo(Session session) {
        NodeHeartBeatForm.TaskHeartBeatInfo info = new NodeHeartBeatForm.TaskHeartBeatInfo();
        info.setId(UUID.fastUUID().toString(true));
        info.setType(TYPE);
        info.setStatus(1);
        info.setScenarioName(WsUtil.getStringQueryParam(session, "scenarioName", true));
        info.setStartupFileName(WsUtil.getStringQueryParam(session, "startUpFile", true));
        return info;
    }

    private static TaskResultNotifyForm genStartNotify(NodeHeartBeatForm.TaskHeartBeatInfo info) {
        TaskResultNotifyForm notifyForm = new TaskResultNotifyForm();
        notifyForm.setTaskId(info.getId());
        notifyForm.setType(info.getType());
        notifyForm.setStatus(info.getStatus());
        notifyForm.setScenarioName(info.getScenarioName());
        notifyForm.setStartupFileName(info.getStartupFileName());
        notifyForm.setNodeId(NODE_ID);
        return notifyForm;
    }

    private static TaskResultNotifyForm genSuccessNotify(NodeHeartBeatForm.TaskHeartBeatInfo info, String tmpFile) {
        TaskResultNotifyForm notifyForm = baseEndNotify(info, 3);
        if (FileUtil.exist(tmpFile)) {
            notifyForm.setMessage(FileUtil.readUtf8String(tmpFile));
        }
        return notifyForm;
    }

    private static TaskResultNotifyForm genFailNotify(NodeHeartBeatForm.TaskHeartBeatInfo info, String tmpFile) {
        TaskResultNotifyForm notifyForm = baseEndNotify(info, 4);
        if (FileUtil.exist(tmpFile)) {
            notifyForm.setMessage(FileUtil.readUtf8String(tmpFile));
        }
        return notifyForm;
    }

    private static TaskResultNotifyForm baseEndNotify(NodeHeartBeatForm.TaskHeartBeatInfo info, int status) {
        TaskResultNotifyForm notifyForm = new TaskResultNotifyForm();
        notifyForm.setTaskId(info.getId());
        notifyForm.setType(info.getType());
        notifyForm.setStatus(status);
        notifyForm.setScenarioName(info.getScenarioName());
        notifyForm.setStartupFileName(info.getStartupFileName());
        notifyForm.setNodeId(NODE_ID);
        return notifyForm;
    }

    private static String tmpFilePath(Session session) {
        return tmpFilePath(session.getId());
    }

    private static String tmpFilePath(String sessionId) {
        return Paths.get(FileUtil.getTmpDirPath(), "TaskCache", sessionId, "task.log").toAbsolutePath().toString();
    }

    private static String dealLogLine(String lineLog) {
        return lineLog.replaceAll("\\d+-", "");
    }

    private static int exitCode(Process process) {
        try {
            if (process.isAlive()) {
                process.waitFor();
            }
            return process.exitValue();
        } catch (Exception e) {
            return -1;
        }
    }

    private static synchronized void initDebugSessionManager() {
        if (debugSessionManager != null) {
            return;
        }
        String bridgePath = StringUtils.defaultIfBlank(debugBridgePath, Paths.get(ewxBinPath, "afsim_xio_bridge.exe").toString());
        DebugMissionLauncher launcher = new DebugMissionLauncher(
                ewxBinPath,
                debugLogServerHost,
                debugLogServerPort == null ? 18888 : debugLogServerPort);
        DebugBridgeFactory bridgeFactory = new NativeXioBridgeFactory(
                bridgePath,
                ewxBinPath,
                debugBridgeRequestTimeoutMs == null ? 30000L : debugBridgeRequestTimeoutMs);
        debugSessionManager = new DebugSessionManager(launcher, bridgeFactory);
    }

    private void deleteXIO(String sessionId) {
        ScenarioCache scenarioCache = SCENARIO_MAP.get(sessionId);
        String result = ScenarioNativeUtil.getInstance().DeleteTempXIOInfo(ScenarioCacheUtil.getNativeId(scenarioCache.getScenarioEditId()),cachePath,startupFile);
    }

    public static void notifyRunnerScenarioSuccess(String scenarioEditId) {
        Session session = RUNNER_SCENARIO_MAP.get(scenarioEditId);
        if (ObjectUtil.isNull(session)) {
            log.info("session为空，通知前端人在回路仿真完成失败");
            return;
        }
        HashMap<String, Object> msgMap = new HashMap<>();
        msgMap.put("type","SIMULATION_COMPLETED");
        msgMap.put("msg",true);
        WsUtil.sendMessage(session,JacksonUtil.toJsonStr(msgMap));
    }
}
