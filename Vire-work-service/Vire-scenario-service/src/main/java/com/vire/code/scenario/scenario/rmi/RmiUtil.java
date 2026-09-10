package com.vire.code.scenario.scenario.rmi;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import com.sun.jna.Platform;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.exception.ServiceException;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.BindException;
import java.net.ServerSocket;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/26 15:25
 */
@Slf4j
@Component
public class RmiUtil implements ApplicationRunner {

    private static String classpath = "";
    private static String curServerPort = "30003";
    private static final String SERVER_NAME_PREFIX = "scenarioRmi-";
    private static final String JAVA_OPTS = "-Xms10M -XX:NewRatio=1 -XX:MaxTenuringThreshold=5 -XX:MinHeapFreeRatio=0 -XX:MaxHeapFreeRatio=20 -XX:+UseSerialGC -Dfile.encoding=UTF-8";
    private static final String JAVA_OPTS_DEBUG = "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=";
    private static boolean remoteDebug = true;
    private static int rmiRemoteDebugPort = 32123;

    private static String jarFilePath = "";
    private static String logFilePath = "logs";
    private static String ewxBinPath = "";
    private static final String host = "127.0.0.1";

    @Value("${rmiRemoteDebug:true}")
    public void setRemoteDebug(boolean remoteDebug) {
        RmiUtil.remoteDebug = remoteDebug;
    }

    @Value("${rmiRemoteDebugPort:32123}")
    public void setRmiRemoteDebugPort(int rmiRemoteDebugPort) {
        RmiUtil.rmiRemoteDebugPort = rmiRemoteDebugPort;
    }

    @Value("${ewx.bin-path:}")
    public void setEwxBinPath(String ewxBinPath) {
        RmiUtil.ewxBinPath = ewxBinPath;
    }

    @Autowired
    private Environment environment;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        init();
    }

    public void init() throws URISyntaxException, IOException {
        org.springframework.context.ApplicationContext context = ApplicationContext.getContext();
        if (context instanceof ServletWebServerApplicationContext) {
            curServerPort = ((ServletWebServerApplicationContext) context).getWebServer().getPort() + "";
        }

        String url = RmiUtil.class.getProtectionDomain().getCodeSource().getLocation().toString();
        if (log.isDebugEnabled()) {
            log.debug("url:{}", url);
        }
        String jarPrefix = "jar:";
        if (url.startsWith(jarPrefix)) {
            File file = new File(new URL(url.substring(jarPrefix.length(), url.indexOf("!"))).toURI());
            jarFilePath = file.getAbsolutePath();
            if (log.isDebugEnabled()) {
                log.debug("jar包路径:{}", jarFilePath);
            }
        } else {
            classpath = System.getProperty("java.class.path");
        }

        if (environment != null) {
            String logPath = environment.getProperty("logging.file.path");
            if (StringUtils.isEmpty(logPath)) {
                String logFile = environment.getProperty("logging.file.name");
                if (logFile != null) {
                    logPath = Paths.get(logFile).getParent().toString();
                } else {
                    logPath = "";
                }
            }

            logFilePath = logPath;
            log.info("rmi日志路径：{}", logPath);
        }
    }


    public static boolean isPortInUse(int port) {
        try (ServerSocket ignored = new ServerSocket(port)) {
            return false;
        } catch (BindException e) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @SneakyThrows
    public static ServerInfo runServer(int registryPort, String serverName) {
        ProcessBuilder builder = new ProcessBuilder();
        String javaHome = System.getProperty("java.home");
        String userDir = System.getProperty("user.dir");
        String loaderPath = System.getProperty("loader.path", "");
        builder.directory(new File(userDir));
        String javaBinPath = Paths.get(javaHome, "bin", "java").toAbsolutePath().toString();
        if (StringUtils.isEmpty(serverName)) {
            serverName = SERVER_NAME_PREFIX + UUID.fastUUID().toString(true);
        }

        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath*:rmi/load-libs.txt");
        ArrayList<String> classPaths = new ArrayList<>();
        for (Resource resource : resources) {
            try (InputStream inputStream = resource.getInputStream()){
                IoUtil.readUtf8Lines(inputStream, classPaths);
            }
        }
        String classPathParam = classPaths.stream().distinct().collect(Collectors.joining(","));


        builder.environment().put("LOG_PATH", logFilePath);
        String nativeLibraryPath = StringUtils.isBlank(ewxBinPath)
                ? ""
                : Paths.get(ewxBinPath).toAbsolutePath().normalize().toString();
        if (Platform.isLinux() && StringUtils.isNotBlank(nativeLibraryPath)) {
            String currentLibraryPath = builder.environment().get("LD_LIBRARY_PATH");
            builder.environment().put("LD_LIBRARY_PATH", StringUtils.isBlank(currentLibraryPath)
                    ? nativeLibraryPath
                    : nativeLibraryPath + File.pathSeparator + currentLibraryPath);
        }

        List<String> command = new ArrayList<>();
        command.add(javaBinPath);
        if (StringUtils.isNotBlank(nativeLibraryPath)) {
            command.add("-Djna.library.path=" + nativeLibraryPath);
        }
        if (StringUtils.isNotEmpty(jarFilePath)) {
            builder.environment().put("JAVA_TOOL_OPTIONS", JAVA_OPTS);
            command.add("-Dloader.path=" + loaderPath);
            command.add("-jar");
            command.add(jarFilePath);
            command.add("rmi");
        } else {
            builder.environment().put("JAVA_TOOL_OPTIONS", JAVA_OPTS + (remoteDebug ? " " + JAVA_OPTS_DEBUG + rmiRemoteDebugPort : ""));
            command.add("-cp");
            command.add(classpath);
            command.add(RmiServer.class.getName());
        }
        command.add(serverName);
        command.add(registryPort + "");
        command.add(curServerPort);
        command.add(classPathParam);
        builder.command(command);

        builder.inheritIO();

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        //清除之前的注册值
        Registry registry = LocateRegistry.getRegistry(host, registryPort);
        try {
            try {
                registry.unbind(serverName);
            } catch (Exception ignored) {
            }
            for (String classPath : classPaths) {
                try {
                    registry.unbind(getRemoteName(serverName, classPath));
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }

        //启动服务
        Process process = builder.start();

        //查找远程对象
        IScenarioNative instance = (IScenarioNative) getRemoteInstance(registry, serverName);
        //其他远程对象
        HashMap<String, RemoteLibrary> map = new HashMap<>();
        for (String classPath : classPaths) {
            RemoteLibrary remoteInstance = getRemoteInstance(registry, getRemoteName(serverName, classPath));
            map.put(classPath, remoteInstance);
        }

        String initPath = Platform.isWindows() || StringUtils.isBlank(nativeLibraryPath)
                ? userDir
                : nativeLibraryPath;
        instance.InitLib(initPath);

        ServerInfo info = new ServerInfo();
        log.info("初始化完成");
        info.setServerState(ServerState.RUNNING);
        info.setServerName(serverName);
        info.setRegistryPort(registryPort);
        info.setProcess(process);
        info.setUrl("rmi://" + host + registryPort + "/" + serverName);
        info.setInstance(instance);
        map.forEach(info::putRemoteInstance);
        return info;
    }

    @SneakyThrows
    private static RemoteLibrary getRemoteInstance(Registry registry, String serverName) {
        RemoteLibrary instance = null;
        int max = 30;
        for (int i = 0; ; i++) {
            if (i >= max) {
                throw new ServiceException(serverName + "启动失败");
            }
            try {
                instance = (RemoteLibrary) registry.lookup(serverName);
            } catch (Exception ignored) {
            }
            if (instance != null) {
                break;
            }
            log.info("连接失败，1s后尝试重新连接...");
            Thread.sleep(1000);
        }
        return instance;
    }

    @SneakyThrows
    private static void destroyProcessForcibly(Process process) {
        if (process.isAlive()) {
            process.destroyForcibly().waitFor();
        }
    }

    private static String getRemoteName(String serverName, String classpath) {
        return serverName + "-" + classpath;
    }

    @Data
    @NoArgsConstructor
    public static class ServerInfo {
        private Process process;
        private int registryPort;
        private volatile ServerState serverState;
        private String url;
        private String serverName;
        private IScenarioNative instance;
        private Map<String, RemoteLibrary> map = new HashMap<>();

        @SuppressWarnings("unchecked")
        public <T extends RemoteLibrary> T getRemoteInstance(Class<T> clazz) {
            //约定使用服务名加类的全限定名称
            return (T) map.get(getRemoteName(serverName, clazz.getName()));
        }

        public void putRemoteInstance(String classpath, RemoteLibrary remoteInstance) {
            map.put(getRemoteName(serverName, classpath), remoteInstance);
        }

        public synchronized void stop() {
            serverState = ServerState.STOPPED;
            destroyProcessForcibly(process);
        }

        public synchronized void restart() {
            serverState = ServerState.STOPPED;
            destroyProcessForcibly(process);
            ServerInfo serverInfo = RmiUtil.runServer(registryPort, serverName);
            BeanUtil.copyProperties(serverInfo, this);
        }
    }

    public enum ServerState {
        RUNNING,
        STOPPED,
    }

    public void runTest(int port, String path) {
        ServerInfo info = runServer(port, null);
        info.getInstance().SetWorkPath(0, "xxx", path);
        System.out.println(info.getInstance().GetDirTreeStruct(0));
        System.out.println(info.getInstance().GetPlatformTypes(0));
    }

    public static void main(String[] args) throws IOException, InterruptedException, URISyntaxException {
        if (args.length > 0 && Objects.equals(args[0], "rmi")) {
            String[] rmiArgs = Arrays.copyOfRange(args, 1, args.length);
            RmiServer.main(rmiArgs);
            return;
        }
        remoteDebug = false;
        int port = 10999;
        //创建注册中心
        LocateRegistry.createRegistry(port);

        RmiUtil rmiUtil = new RmiUtil();
        curServerPort = port + "";
        rmiUtil.init();
        StopWatch watch = new StopWatch();
        watch.start();
        String path = "C:\\Users\\vire\\Desktop\\upload\\cases\\cyber\\Cyber_Script_Effect_Demo.txt";
        rmiUtil.runTest(port, path);
        watch.stop();
        System.out.println(watch.getTotalTimeSeconds());
    }

}
