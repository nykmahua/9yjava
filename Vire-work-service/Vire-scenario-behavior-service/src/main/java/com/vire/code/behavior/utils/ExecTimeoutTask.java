package com.vire.code.behavior.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/24 8:22
 */
public class ExecTimeoutTask extends TimerTask {

    private static final Logger log = LoggerFactory.getLogger(ExecTimeoutTask.class);

    private final Thread invokeThread;
    private final AtomicReference<Integer> result;

    private final String commandName;

    public ExecTimeoutTask(Thread invokeThread, AtomicReference<Integer> result, String commandName) {
        this.invokeThread = invokeThread;
        this.result = result;
        this.commandName = commandName;
    }

    @Override
    public void run() {
        if (Objects.isNull(result.get())) {
            log.error(String.format("%s, 当前线程超时, 进行中断处理", commandName));
            invokeThread.interrupt();
        }
    }
}
