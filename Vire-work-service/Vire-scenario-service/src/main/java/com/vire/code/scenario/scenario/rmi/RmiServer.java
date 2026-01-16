package com.vire.code.scenario.scenario.rmi;


import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.util.FileSize;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.lang.management.ManagementFactory;
import java.nio.file.Paths;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/26 12:03
 */
@Slf4j
public class RmiServer {

    @SuppressWarnings("unchecked")
    @SneakyThrows
    public static void main(String[] args) {
        if (log.isDebugEnabled()) {
            log.debug("启动参数rmiArgs：{}", Arrays.toString(args));
        }
        String name = args[0];
        int port = Integer.parseInt(args[1]);
        int parentServerPort = Integer.parseInt(args[2]);
        List<String> classPaths = new ArrayList<>();
        if (args.length > 3) {
            classPaths = Arrays.asList(args[3].split(","));
        }

        setLog();
        //定期检查父进程是否存活
        ScheduledExecutorService service = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r);
            thread.setDaemon(true);
            return thread;
        });
        service.scheduleWithFixedDelay(() -> {
            boolean portInUse = RmiUtil.isPortInUse(parentServerPort);
            if (!portInUse) {
                System.out.println("父进程已经退出，自动退出当前进程: " + name);
                System.exit(1234);
            }
        }, 1, 1, TimeUnit.SECONDS);

        log.info("正在启动服务...");

        Registry registry = LocateRegistry.getRegistry(port);

        Class<RemoteLibrary> newClass = ClassFileUtil.handleRmiInterface(IScenarioNative.class);
        RemoteLibrary iScenarioNative = RmiScenarioNativeUtil.loadLib(newClass);
        UnicastRemoteObject.exportObject(iScenarioNative, 0);
        registry.rebind(name, iScenarioNative);

        //绑定其他动态库
        List<String> list = classPaths.stream().distinct().collect(Collectors.toList());
        log.info("加载额外动态库：{}", list);
        for (String classPath : list) {
            if (StringUtils.isBlank(classPath)) {
                continue;
            }
            log.info("加载额外动态库:{}", classPath);
            Class<RemoteLibrary> clz;
            try {
                clz = (Class<RemoteLibrary>) Class.forName(classPath);
            } catch (ClassNotFoundException e) {
                log.error("class not found:{}", classPath);
                continue;
            }
            if (!clz.isInterface()) {
                log.error("{}不是一个接口", classPath);
            }
            //绑定其他服务
            bindOtherInterface(registry, clz, name);
        }

        log.info("启动完成,服务名称:{}", name);
    }


    @SneakyThrows
    private static void bindOtherInterface(Registry registry, Class<? extends RemoteLibrary> clazz, String name) {
        Class<? extends RemoteLibrary> newClass = ClassFileUtil.handleRmiInterface(clazz);
        RemoteLibrary iNative = RmiScenarioNativeUtil.loadLib(newClass);
        UnicastRemoteObject.exportObject(iNative, 0);
        String iName = name + "-" + newClass.getName();
        registry.rebind(iName, iNative);
    }


    public static void setLog() {
        Logger logger = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.detachAndStopAllAppenders();

        String pid = ManagementFactory.getRuntimeMXBean().getName().split("@")[0];
        MDC.put("pid", pid);

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setPattern("%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %X{pid} %msg%n");
        encoder.setContext(logger.getLoggerContext());
        encoder.start();

        ConsoleAppender<ILoggingEvent> consoleAppender = new ConsoleAppender<>();
        consoleAppender.setName("Console");
        consoleAppender.setEncoder(encoder);
        consoleAppender.setContext(logger.getLoggerContext());
        consoleAppender.start();
        logger.addAppender(consoleAppender);

        RollingFileAppender<ILoggingEvent> fileAppender = new RollingFileAppender<>();
        String logFile = Paths.get(System.getenv("LOG_PATH"), "scenarioRmi.log").toString();
        fileAppender.setFile(logFile);
        fileAppender.setName("FileAppender");
        fileAppender.setContext(logger.getLoggerContext());

        fileAppender.setEncoder(encoder);
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setContext(logger.getLoggerContext());
        policy.setParent(fileAppender);
        policy.setFileNamePattern(logFile + ".%d{yyyy-MM-dd}.%i.gz");
        policy.setMaxFileSize(FileSize.valueOf("50MB"));
        policy.setMaxHistory(5);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(new SizeAndTimeBasedFNATP<>());
        policy.start();
        fileAppender.setRollingPolicy(policy);
        fileAppender.start();
        logger.addAppender(fileAppender);
    }
}

