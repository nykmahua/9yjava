package com.vire.code.behavior.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sun.misc.Signal;
import sun.misc.SignalHandler;

/**
 * 处理JVM关闭信号
 *
 * @author luohuanran@vire.cn
 * @date 2024/9/12 11:19
 */
public class SignalUtil {

    private static final Logger log = LoggerFactory.getLogger(SignalUtil.class);

    public static void addTerminalSignalHandler(Process process) {
        Runtime.getRuntime().addShutdownHook(new Thread() {
            @Override
            public void run() {
                try {
                    if (process.isAlive()) {
                        process.destroy();
                    }
                } catch (Exception e) {
                    log.error("JVM退出, 执行子进程关闭异常", e);
                }
            }
        });

        SignalHandler handler = signal -> {
            try {
                if (process.isAlive()) {
                    process.destroy();
                }
            } catch (Exception e) {
                log.error("JVM异常退出, 执行子进程关闭异常", e);
            }
        };
        // 尝试使用, 不一定有用
        Signal.handle(new Signal("TERM"), handler);
    }
}
