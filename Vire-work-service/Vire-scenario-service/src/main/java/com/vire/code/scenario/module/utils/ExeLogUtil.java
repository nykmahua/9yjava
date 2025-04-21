package com.vire.code.scenario.module.utils;

import com.vire.code.base.utils.SignalUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.nio.file.Paths;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/11 9:39
 */
@Slf4j
public class ExeLogUtil {

    public static void log(Process process) {
        try {
            log.debug("程序正常输出:{}",  read(process.getInputStream()));
            log.debug("程序异常输出:{}", read(process.getErrorStream()));
        } catch (Exception e) {
            log.debug("获取调用程序输出信息异常", e);
        }
    }

    private static String read(InputStream inputStream) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder builder = new StringBuilder();
        String a;
        while((a = reader.readLine()) != null) {
            builder.append(a).append("\n");
        }
        return builder.toString();
    }

    /**
     * 测试Java拉起的子进程是否会随Java进程关闭而关闭
     *
     * @param args
     * @throws IOException
     * @throws InterruptedException
     */
    public static void main(String[] args) throws IOException, InterruptedException {
        Runtime rt = Runtime.getRuntime();
        String[] cmdArray = new String[]{"D:\\workspace_lhr\\circle.bat"};
        Process childProcess = new ProcessBuilder(cmdArray).start();
        System.out.println(ManagementFactory.getRuntimeMXBean().getName());
        rt.addShutdownHook(new Thread() {
            @Override
            public void run() {
                System.out.println("shutdownHook被调用");
                childProcess.destroy();
            }
        });
        SignalUtil.addTerminalSignalHandler(childProcess);
        // 终止时间
        long terminalMillis = System.currentTimeMillis() + 10 * 60 * 1000;
        while (System.currentTimeMillis() < terminalMillis) {
            Thread.sleep(1000);
            System.out.println("sleep");
        }

//        System.out.println(Paths.get("D:\\EWX-v3.5.0-Dev\\EWX\\bin", "EWVisualization").toAbsolutePath());
    }
}
