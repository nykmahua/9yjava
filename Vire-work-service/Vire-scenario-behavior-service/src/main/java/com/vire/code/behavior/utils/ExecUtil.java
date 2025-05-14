package com.vire.code.behavior.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.vire.code.exception.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.Objects;
import java.util.StringTokenizer;
import java.util.Timer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 关于执行Process的工具类
 *
 * @author luohuanran@vire.cn
 * @date 2024/9/13 8:22
 */
public class ExecUtil {

    private static final Logger log = LoggerFactory.getLogger(ExecUtil.class);

    private static final ExecutorService processLogTaskExecutor;
    private static final Timer processTimeoutTimer;

    static {
        // 进行线程池初始化
        // 拒绝策略为调用线程自己执行该方法
        processLogTaskExecutor = new ThreadPoolExecutor(10, 10, 5, TimeUnit.SECONDS,
                new SynchronousQueue<>(), new ThreadPoolExecutor.CallerRunsPolicy());
        processTimeoutTimer = new Timer();
    }


    public static int exec(String command, Map<String, String> envMap, File dir, int timeout,
                           String commandName, StringBuilder stringBuilder) throws IOException {
        StringTokenizer st = new StringTokenizer(command);
        String[] cmdarray = new String[st.countTokens()];
        for (int i = 0; st.hasMoreTokens(); i++)
            cmdarray[i] = st.nextToken();
        return exec(cmdarray, envMap, dir, timeout, commandName, stringBuilder);
    }

    /**
     * @param cmdArray
     * @param envMap
     * @param dir
     * @param timeout       超时时间, 秒
     * @param commandName   执行指令的名称，如[雷达探测性能、模型库解析]
     * @param stringBuilder 程序日志输出
     * @return
     */
    public static int exec(String[] cmdArray, Map<String, String> envMap, File dir, int timeout,
                           String commandName, StringBuilder stringBuilder) throws IOException {
        ProcessBuilder processBuilder = new ProcessBuilder();
        processBuilder.command(cmdArray);
        processBuilder.directory(dir);
        if (CollectionUtil.isNotEmpty(envMap)) {
            Map<String, String> environment = processBuilder.environment();
            environment.putAll(envMap);
        }
        // 重定向错误输出流至正常输出流
        processBuilder.redirectErrorStream(true);
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        Process subProcess;
        try {
            subProcess = processBuilder.start();
        } catch (IOException e) {
            log.error(String.format("%s调用异常", commandName), e);
            throw e;
        }
        AtomicReference<Integer> result = new AtomicReference<Integer>();
        // 超时时间后进行线程中断处理
        processTimeoutTimer.schedule(new ExecTimeoutTask(Thread.currentThread(), result, commandName),
                timeout * 1000L);
        try {
            // 监听JVM进程退出(正常/异常)
            SignalUtil.addTerminalSignalHandler(subProcess);
            // 子进程日志处理
            processLogTaskExecutor.submit(new ProcessLogTask(subProcess, commandName, stringBuilder));
            int code = subProcess.waitFor();
            stopWatch.stop();
            log.info("{}, 程序执行耗时:{}", commandName, stopWatch.getTotalTimeSeconds());
            // 无实际意义, 只是表示子进程执行完成
            result.set(code);
            return code;
        } catch (InterruptedException interruptedException) {
            log.error(String.format("%s, 当前线程被中断", commandName), interruptedException);
            throw new ServiceException(String.format("%s进程执行超时", commandName));
        } finally {
            try {
                if (subProcess.isAlive()) {
                    subProcess.destroy();
                }
            } catch (Exception e) {
                log.error(String.format("%s, 子进程关闭异常", commandName), e);
            }
        }
    }

    private static class ProcessLogTask implements Runnable {

        private final Process process;

        private final String commandName;

        private final StringBuilder stringBuilder;

        public ProcessLogTask(Process process, String commandName, StringBuilder stringBuilder) {
            this.process = process;
            this.commandName = commandName;
            this.stringBuilder = stringBuilder;
        }

        @Override
        public void run() {
            try {
//                StringBuilder tmpBuilder = new StringBuilder();
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String message;
                while ((message = reader.readLine()) != null) {
                    if (StringUtils.isNotBlank(message)) {
                        message = message.trim();
//                        tmpBuilder.append(message).append("\n");
                        log.debug("{}, 输出结果:{}", commandName, message);
                        if (Objects.nonNull(stringBuilder)) {
                            stringBuilder.append(message).append("\n");
                        }
                    }
                }
            } catch (Exception e) {
                log.error(String.format("%s, 读取输入流异常", commandName), e);
            }
        }
    }
}
