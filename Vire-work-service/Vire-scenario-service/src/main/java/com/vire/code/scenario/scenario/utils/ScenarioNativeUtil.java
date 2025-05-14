package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.date.StopWatch;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.rmi.IScenarioNative;
import com.vire.code.scenario.scenario.rmi.RemoteLibrary;
import com.vire.code.scenario.scenario.rmi.RmiScenarioNativeUtil;
import com.vire.code.scenario.scenario.rmi.RmiUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.DependsOn;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.File;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.rmi.registry.LocateRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author limeijin@vire.cn
 */
@Slf4j
@Component
@DependsOn(value = "rmiUtil")
public class ScenarioNativeUtil implements ApplicationRunner {

    public static volatile boolean starting = true;

    public static IScenarioNative instance;

    @SneakyThrows
    public static IScenarioNative getInstance() {
        while (instance == null) {
            if (defaultServerInfo == null && !starting) {
                throw new ServiceException("编辑器进程启动失败");
            }
            Thread.sleep(10);
        }
        return instance;
    }

    @Value("${rmiRegistryPort:31099}")
    private Integer rmiRegistryPort = 31099;

    private static RmiUtil.ServerInfo defaultServerInfo = null;
    // scenarioEditId --> editorServerInstanceId
    private final static Map<String, String> editorIdToinstanceIdMap = new HashMap<>();
    // editorServerInstanceId --> RmiUtil.ServerInfo
    private final static Map<String, RmiUtil.ServerInfo> instanceIdToServerInfoMap = new HashMap<>();

    public static void putEditorIdWithInstanceId(String scenarioEditId, String editorServerInstanceId) {
        editorIdToinstanceIdMap.put(scenarioEditId, editorServerInstanceId);
    }

    public static String getEditorIdWithInstanceId(String scenarioEditId) {
        return editorIdToinstanceIdMap.get(scenarioEditId);
    }

    public static void removeEditorIdWithInstanceId(String scenarioEditId) {
        editorIdToinstanceIdMap.remove(scenarioEditId);
    }

    public static void cacheInstanceServerInfo(String editorServerInstanceId, RmiUtil.ServerInfo serverInfo) {
        instanceIdToServerInfoMap.put(editorServerInstanceId, serverInfo);
    }

    public static List<RmiUtil.ServerInfo> getAllInstanceServerInfo() {
        return new ArrayList<>(instanceIdToServerInfoMap.values());
    }

    public static void stopDefaultEditorProcess() {
        defaultServerInfo.stop();
    }

    public static void restartDefaultEditorProcess() {
        defaultServerInfo.restart();
    }

    public static <T extends RemoteLibrary> T getInstance(Class<T> clazz) {
        RmiUtil.ServerInfo serverInfo = getServerInfo();
        return serverInfo.getRemoteInstance(clazz);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        //创建注册中心
        LocateRegistry.createRegistry(rmiRegistryPort);
        defaultServerInfo = startServer("default");
        instanceIdToServerInfoMap.put("default", defaultServerInfo);
        proxyLib();
        starting = false;
    }

    public RmiUtil.ServerInfo startServer(String serverName) {
        try {
            return RmiUtil.runServer(rmiRegistryPort, serverName);
        } catch (Exception e) {
            log.error("想定编辑rmi进程启动失败", e);
        }
        return null;
    }

    private static RmiUtil.ServerInfo getServerInfo() {
        String serverInstanceId = ServerInstanceUtil.getServerInstanceId();
        //找不到时使用默认的服务执行
        RmiUtil.ServerInfo serverInfo = instanceIdToServerInfoMap.get(serverInstanceId);
        if (serverInfo == null) {
            if (serverInstanceId != null) {
                throw new ServiceException("指定服务不存在");
            }
            if (defaultServerInfo == null) {
                throw new ServiceException("编辑器进程启动失败");
            }
            serverInfo = defaultServerInfo;
        }
        return serverInfo;
    }

    private void proxyLib() {
        InvocationHandler newHandler = (proxy, method, args) -> {
            RmiUtil.ServerInfo serverInfo = getServerInfo();
            //执行前，检查子进程是否存在
            ensureServerStart(serverInfo);
            try {
                return method.invoke(serverInfo.getInstance(), args);
            } catch (RuntimeException e) {
                String out = RmiScenarioNativeUtil.getParamsStr(args);
                log.error("想定编辑rmi调用异常,方法: {}({})", method.getName(), out, e);
                throw new ServiceException("调用异常");
            } catch (InvocationTargetException e) {
                Throwable targetException = e.getTargetException();
                if (targetException instanceof ServiceException) {
                    throw targetException;
                }
                String out = RmiScenarioNativeUtil.getParamsStr(args);
                log.error("想定编辑rmi调用异常,方法: {}({})", method.getName(), out, e.getTargetException());
                throw new ServiceException("调用异常");
            } catch (Throwable e) {
                String out = RmiScenarioNativeUtil.getParamsStr(args);
                log.error("想定编辑rmi调用异常,方法: {}({})", method.getName(), out, e);
                throw new ServiceException("系统异常");
            }
        };
        instance = (IScenarioNative) Proxy.newProxyInstance(IScenarioNative.class.getClassLoader(),
                new Class[]{IScenarioNative.class}, newHandler);

    }

    /**
     * 每秒检查子进程是否存在
     */
    @Scheduled(fixedRate = 1_000)
    public void ensureDefaultServerStart() {
        ensureServerStart(defaultServerInfo);
    }

    @SuppressWarnings("SynchronizationOnLocalVariableOrMethodParameter")
    private void ensureServerStart(RmiUtil.ServerInfo serverInfo) {
        if (serverInfo == null) {
            return;
        }
        if (defaultServerInfo.getServerState() == RmiUtil.ServerState.STOPPED) {
            return;
        }
        boolean alive = serverInfo.getProcess().isAlive();
        if (!alive) {
            synchronized (serverInfo) {
                alive = serverInfo.getProcess().isAlive();
                if (!alive) {
                    log.info("想定编辑进程已停止，重新启动");
                    serverInfo.restart();
                    List<ScenarioCacheUtil.OpenScenarioInfo> infoList = ScenarioCacheUtil.getCacheInfoList();
                    log.info("正在重新加载所有想定");
                    StopWatch stopWatch = new StopWatch();
                    stopWatch.start();
                    ExecutorService stealingPool = Executors.newWorkStealingPool(Runtime.getRuntime().availableProcessors());
                    ArrayList<Callable<Void>> list = new ArrayList<>();
                    for (ScenarioCacheUtil.OpenScenarioInfo info : infoList) {
                        String fullPath = new File(info.getLocalPath(), info.getStartUpFile()).getAbsolutePath();
                        list.add(() -> {
                            getInstance().SetWorkPath(info.getNativeId(), info.getScenarioName(), fullPath);
                            return null;
                        });
                    }
                    try {
                        stealingPool.invokeAll(list);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                    stopWatch.stop();
                    log.info("重新加载所有想定,耗时:{}s", stopWatch.getTotalTimeSeconds());
                }
            }
        }
    }

}
