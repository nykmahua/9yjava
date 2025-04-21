package com.vire.code.scenario.scenario.ws;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSON;
import com.vire.code.base.common.InputStreamMultipartFile;
import com.vire.code.base.entity.form.NodeHeartBeatForm;
import com.vire.code.base.entity.form.TaskResultNotifyForm;
import com.vire.code.base.feign.TaskFeignClient;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.config.FileConfig;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordAddReq;
import com.vire.code.scenario.scenario.entity.form.ReplayRecordEmptyAddReq;
import com.vire.code.scenario.scenario.service.IReplayRecordService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.WsUtil;
import com.vire.code.utils.SpringContextUtils;
import lombok.experimental.ExtensionMethod;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.commons.util.InetUtils;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/2 17:57
 */
@Slf4j
@ExtensionMethod(WsUtil.class)
@ServerEndpoint("/ws/quickSimulation/")
@Component
public class QuickSimulationWs {

    private static String ewxBinPath = "";
    private static Integer port;
    private static InetUtils inetUtils;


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

    private static IReplayRecordService replayRecordService;

    private static TaskFeignClient taskFeignClient;

    @Autowired
    public void setReplayRecordService(IReplayRecordService replayRecordService) {
        QuickSimulationWs.replayRecordService = replayRecordService;
    }

    @Autowired
    public void setTaskFeignClient(TaskFeignClient taskFeignClient) {
        QuickSimulationWs.taskFeignClient = taskFeignClient;
    }

    private static final String NODE_ID = UUID.fastUUID().toString(true);
    // 0空闲 1任务运行中 2任务饱和
    private static final Integer STATUS = 0;
    // 0 样本仿真任务 1 人在回路任务 2 快速仿真任务
    private static final Integer TYPE = 2;

    private final static ConcurrentHashMap<String, Process> processMap = new ConcurrentHashMap<>();
    private final static ConcurrentHashMap<String, NodeHeartBeatForm.TaskHeartBeatInfo> taskInfos = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        log.info("-----------------------ws初始化---------------------");
        // 进行心跳维护
        Thread heartBeatThread = new Thread(this::heartBeatTask);
        heartBeatThread.setDaemon(true);
        heartBeatThread.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("想定服务关闭，强制停止所有运行的快速仿真");
            processMap.forEach((k, v) -> v.destroyForcibly());
            // 进行通知
            try {
                for (Map.Entry<String, NodeHeartBeatForm.TaskHeartBeatInfo> entry : taskInfos.entrySet()) {
                    taskFeignClient.notify(genFailNotify(entry.getValue(), tmpFilePath(entry.getKey())));
                }
            } catch (Exception e) {
                // 服务关闭，努力通知失败
            }
            taskInfos.clear();
        }));
    }

    //----------------------连接内变量--------------------------

    private String cachePath;

    @OnOpen
    public void onOpen(Session session) {
        String scenarioEditId = session.getStringQueryParam("scenarioEditId", true);
        long scenarioId = session.getLongQueryParam("scenarioId", true);
        String startUpFile = session.getStringQueryParam("startUpFile", true);
        Long runMode = session.getLongQueryParam("runMode", false);
        log.info("建立一个快速仿真websocket连接,sessionId:{}, scenarioEditId:{}, scenarioId:{},startUpFile:{},runMode:{}",
                session.getId(), scenarioEditId, scenarioId, startUpFile, runMode);
        startQuickSimulation(session, scenarioEditId, startUpFile, runMode);
    }

    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        log.info("一个快速仿真websocket连接已关闭，sessionId: {}, reason:{}", session.getId(), closeReason);
        Process process = processMap.remove(session.getId());
        if (Objects.nonNull(process) && process.isAlive()) {
            try {
                process.destroyForcibly().waitFor();
            } catch (InterruptedException e) {
                log.error("等待快速仿真进程停止错误", e);
            }
        }

        boolean successFlag = process.exitValue() == 0;

        // end notify
        try {

            TaskResultNotifyForm notifyForm;
            if (successFlag) {
                notifyForm = genSuccessNotify(taskInfos.get(session.getId()), tmpFilePath(session));
            } else {
                notifyForm = genFailNotify(taskInfos.get(session.getId()), tmpFilePath(session));
            }
            Result<?> result = taskFeignClient.notify(notifyForm);
            if (Objects.isNull(result) || !result.isSuccess()) {
                throw new ServiceException(String.format("任务结束通知异常, params:%s, result:%s", JSON.toJSONString(notifyForm), JSON.toJSONString(result)));
            }
        } catch (Exception e) {
            log.error("任务结束通知异常", e);
        }
        taskInfos.remove(session.getId());

        try {
            // 清除缓存日志文件的目录
            FileUtil.del(FileUtil.getParent(tmpFilePath(session), 1));
        } catch (Exception ignore) {

        }

        Long scenarioId = session.getLongQueryParam("scenarioId", true);
        Long userId = session.getLongQueryParam("userId", true);

        String outPutDir = getOutPutDir();
        File outputDir = new File(cachePath, outPutDir);
        boolean outputDirExist = outputDir.exists() && outputDir.isDirectory() && Objects.requireNonNull(outputDir.listFiles()).length > 0;
        //上传回放文件
        if (!outputDirExist) {
            log.info("回放文件夹不存在：{}", outputDir);
        } else {
            try {
                String scenarioName = session.getStringQueryParam("scenarioName", true);
                String name = scenarioName + "_" + scenarioId + "_" + System.currentTimeMillis();

                ReplayRecordEmptyAddReq emptyAddReq = new ReplayRecordEmptyAddReq();
                emptyAddReq.setName(name);
                emptyAddReq.setSourceId(scenarioId);
                emptyAddReq.setDescribed("");
                emptyAddReq.setUserId(userId);
                //设置一个空的回放文件状态
                replayRecordService.emptyAddReplayRecord(emptyAddReq, 0L);

                FileConfig fileConfig = SpringContextUtils.getBean(FileConfig.class);

                //上传回放文件
                ReplayRecordAddReq req = new ReplayRecordAddReq();
                req.setName(name);
                req.setSourceId(scenarioId);
                req.setDescribed("");
                if (fileConfig.isLocalModel()) {
                    req.setLocalOutputDir(outputDir.getAbsolutePath());
                } else {
                    File zipFile = new File(cachePath, "output-" + UUID.fastUUID().toString(true) + ".zip");
                    log.info("压缩回放文件:{}", zipFile);
                    ZipUtil.zip(outputDir.getAbsolutePath(), zipFile.getAbsolutePath(), false);
                    req.setFile(Collections.singletonList(new InputStreamMultipartFile("file", zipFile)));
                }
                req.setUserId(userId);
                replayRecordService.addReplayFileForScenario(req, 0L);
            } catch (Exception e) {
                log.warn("上传回放文件失败", e);
            }
        }
        // 清除缓存目录
        try {
            ScenarioCacheUtil.safeCleanCache(cachePath);
        } catch (Exception e) {
            log.warn("清除快速仿真缓存目录失败", e);
        }
    }

    /**
     * 发送结束消息
     */
    private void sendCompleteMsg(boolean successFlag, Session session) {
        if (!session.isOpen()) {
            return;
        }
        HashMap<String, Object> msgMap = new HashMap<>();
        msgMap.put("type", "SIMULATION_COMPLETED");
        msgMap.put("msg", successFlag);
        //上传回放文件
        String outPutDir = getOutPutDir();
        File outputDir = new File(cachePath, outPutDir);
        boolean outputDirExist = outputDir.exists() && outputDir.isDirectory() && Objects.requireNonNull(outputDir.listFiles()).length > 0;
        if (successFlag && !outputDirExist) {
            msgMap.put("showMsg", "当前想定可能未配置回放记录，请检查");
        }
        session.sendMessage(JacksonUtil.toJsonStr(msgMap));
    }

    /**
     * 获取回放文件夹目录
     */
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

    @OnError
    public void onError(Session session, Throwable throwable) {
        log.error("一个快速仿真websocket连接出现错误，session: {}", session, throwable);
        try {
            session.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void startQuickSimulation(Session session, String scenarioEditId, String startUpFile, Long runMode) {
        ProcessBuilder builder = new ProcessBuilder();
        Path path = Paths.get(ewxBinPath, "DASIM.Mission");
        String localPath = ScenarioCacheUtil.getScenarioLocalCopy(scenarioEditId);
        cachePath = localPath;
        builder.directory(new File(localPath));
        if (Objects.equals(runMode, 1L)) {
            builder.command(path.toAbsolutePath().toString(), "-fs", new File(localPath, startUpFile).getAbsolutePath());
        } else if (Objects.equals(runMode, 2L)) {
            builder.command(path.toAbsolutePath().toString(), "-rt", new File(localPath, startUpFile).getAbsolutePath());
        } else {
            builder.command(path.toAbsolutePath().toString(), new File(localPath, startUpFile).getAbsolutePath());
        }
        builder.redirectErrorStream(true);
        // 先清空日志文件
        try {
            FileUtil.del(FileUtil.getParent(tmpFilePath(session), 1));
        } catch (Exception ignore) {

        }

        Process process;
        try {
            process = builder.start();
        } catch (IOException e) {
            log.error("启动服务失败");
            throw new RuntimeException(e);
        }
        processMap.put(session.getId(), process);

        taskInfos.put(session.getId(), genTaskInfo(session));

        InputStream inputStream = process.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        new Thread(() -> {
            try {
                String replacedLocalPath = localPath.replace("\\", "/");
                String line;
                while (session.isOpen() && (line = reader.readLine()) != null) {
                    String replace = line.replace("\\", "/")
                            .replace(replacedLocalPath + "/", "");
                    replace = dealLogLine(replace);

                    HashMap<String, Object> msgMap = new HashMap<>();
                    msgMap.put("type", "SIMULATION_LOG");
                    msgMap.put("msg", replace + "\n");
                    log.debug("读取的日志:{}", replace);
                    String message = JacksonUtil.toJsonStr(msgMap);
                    session.sendMessage(message);

                    // 进行日志文件写入
                    String logFilePath = tmpFilePath(session);
                    FileUtil.appendString(replace + "\n", logFilePath, StandardCharsets.UTF_8);
                }

                if (session.isOpen()) {
                    if (process.isAlive()) {
                        try {
                            Thread.sleep(100);
                            if (process.isAlive()) {
                                process.destroyForcibly().waitFor();
                            }
                        } catch (InterruptedException e) {
                            log.error("等待快速仿真进程停止错误", e);
                        }
                    }
                    sendCompleteMsg(process.exitValue() == 0, session);
                    //进程结束，关闭连接
                    session.close();
                }
            } catch (IOException e) {
                log.error("日志回写线程异常", e);
            }
        }, "quick-simulation-" + session.getId()).start();

        new Thread(() -> {
            int count = 0;
            while (true) {
                try {
                    Thread.sleep(6000);
                    HashMap<String, Object> msgMap = new HashMap<>();
                    msgMap.put("type", "SIMULATION_PING");
                    msgMap.put("msg", "ping");
                    String message = JacksonUtil.toJsonStr(msgMap);
                    if (session.isOpen() && count <= 100) {
                        session.sendMessage(message);
                    } else {
                        break;
                    }
                    count++;
                } catch (Exception e) {
                    log.error("ping线程异常", e);
                    break;
                }
            }
        }, "quick-simulation-ping-" + session.getId()).start();

        // start notify
        try {
            NodeHeartBeatForm.TaskHeartBeatInfo info = taskInfos.get(session.getId());
            if (Objects.nonNull(info)) {
                TaskResultNotifyForm notifyForm = genStartNotify(info);
                Result<?> notify = taskFeignClient.notify(notifyForm);
                if (Objects.isNull(notify) || !notify.isSuccess()) {
                    throw new ServiceException(String.format("任务开始通知异常, params:%s, result:%s", JSON.toJSONString(notifyForm), JSON.toJSONString(notify)));
                }
            } else {
                throw new ServiceException("任务开始通知异常, 无法获取到任务");
            }
        } catch (Exception e) {
            log.error("任务开始通知异常", e);
        }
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
            log.debug("维护心跳请求");
            NodeHeartBeatForm nodeHeartBeatForm = new NodeHeartBeatForm();
            nodeHeartBeatForm.setId(NODE_ID);
            nodeHeartBeatForm.setStatus(STATUS);
            nodeHeartBeatForm.setType(TYPE);
            String ipAddress = inetUtils.findFirstNonLoopbackHostInfo().getIpAddress();
            Integer port = QuickSimulationWs.port;
            nodeHeartBeatForm.setHttpEndpoint(String.format("http://%s:%s", ipAddress, port));

            // 获取任务信息
            List<NodeHeartBeatForm.TaskHeartBeatInfo> values = new ArrayList<>(taskInfos.values());
            nodeHeartBeatForm.setTaskInfos(values);
            try {
                Result<?> heartbeat = taskFeignClient.heartbeat(nodeHeartBeatForm);
                if (Objects.isNull(heartbeat) || !heartbeat.isSuccess()) {
                    throw new ServiceException(String.format("心跳请求异常, params:%s, result:%s", JSON.toJSONString(nodeHeartBeatForm), JSON.toJSONString(heartbeat)));
                }
            } catch (Exception e) {
                log.error("心跳请求异常, {}", e.getMessage());
            }
            try {
                // 10秒一次心跳
                Thread.sleep(10_000);
            } catch (InterruptedException e) {
                stop = true;
                log.error("心跳线程中断异常");
            }
        }
    }

    private NodeHeartBeatForm.TaskHeartBeatInfo genTaskInfo(Session session) {
        NodeHeartBeatForm.TaskHeartBeatInfo info = new NodeHeartBeatForm.TaskHeartBeatInfo();
        info.setId(UUID.fastUUID().toString(true));
        info.setType(TYPE);
        // 进行中
        info.setStatus(1);
        long scenarioId = session.getLongQueryParam("scenarioId", true);
        info.setScenarioId(scenarioId);
        String scenarioName = WsUtil.getStringQueryParam(session, "scenarioName", true);
        info.setScenarioName(scenarioName);
        info.setStartupFileName(WsUtil.getStringQueryParam(session, "startUpFile", true));
        info.setUserId(session.getLongQueryParam("userId", true));
        return info;
    }

    private TaskResultNotifyForm genStartNotify(NodeHeartBeatForm.TaskHeartBeatInfo info) {
        TaskResultNotifyForm notifyForm = new TaskResultNotifyForm();
        notifyForm.setTaskId(info.getId());
        notifyForm.setType(info.getType());
        notifyForm.setStatus(info.getStatus());
        notifyForm.setScenarioId(info.getScenarioId());
        notifyForm.setScenarioName(info.getScenarioName());
        notifyForm.setStartupFileName(info.getStartupFileName());
        notifyForm.setNodeId(NODE_ID);
        notifyForm.setUserId(info.getUserId());
        return notifyForm;
    }

    private TaskResultNotifyForm genSuccessNotify(NodeHeartBeatForm.TaskHeartBeatInfo info, String tmpFile) {
        TaskResultNotifyForm notifyForm = new TaskResultNotifyForm();
        notifyForm.setTaskId(info.getId());
        notifyForm.setType(info.getType());
        notifyForm.setStatus(3);
        notifyForm.setScenarioId(info.getScenarioId());
        notifyForm.setScenarioName(info.getScenarioName());
        notifyForm.setStartupFileName(info.getStartupFileName());
        notifyForm.setNodeId(NODE_ID);
        notifyForm.setUserId(info.getUserId());
        // 从日志中读取日志
        if (FileUtil.exist(tmpFile)) {
            notifyForm.setMessage(FileUtil.readUtf8String(tmpFile));
        }
        return notifyForm;
    }

    private TaskResultNotifyForm genFailNotify(NodeHeartBeatForm.TaskHeartBeatInfo info, String tmpFile) {
        TaskResultNotifyForm notifyForm = new TaskResultNotifyForm();
        notifyForm.setTaskId(info.getId());
        notifyForm.setType(info.getType());
        notifyForm.setStatus(4);
        notifyForm.setScenarioName(info.getScenarioName());
        notifyForm.setStartupFileName(info.getStartupFileName());
        notifyForm.setNodeId(NODE_ID);
        notifyForm.setUserId(info.getUserId());
        // 从日志中读取日志
        if (FileUtil.exist(tmpFile)) {
            notifyForm.setMessage(FileUtil.readUtf8String(tmpFile));
        }
        return notifyForm;
    }

    private String tmpFilePath(Session session) {
        return Paths.get(FileUtil.getTmpDirPath(), "TaskCache", session.getId(), "task.log").toAbsolutePath().toString();
    }

    private String tmpFilePath(String sessionId) {
        return Paths.get(FileUtil.getTmpDirPath(), "TaskCache", sessionId, "task.log").toAbsolutePath().toString();
    }

    /**
     * 处理日志中的以数字+[-]出现的文本
     */
    private static String dealLogLine(String lineLog) {
        return lineLog.replaceAll("\\d+-", "");
    }

}
