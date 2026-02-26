package com.vire.code.scenario.scenario.utils;

import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * 监听对象的剩余生命周期
 *
 * @author limeijin@vire.cn
 * @since 2024/9/14 14:38
 */
@Slf4j
public class TtlListener<T> {
    private final static TtlListenerThreadFactory factory = new TtlListenerThreadFactory();

    private final ConcurrentHashMap<T, Long> ttlMap = new ConcurrentHashMap<>();
    private final int defaultTtl;
    private final Consumer<T> handleFunction;

    public TtlListener(int defaultTtl, int period, Consumer<T> handleFunction) {
        this.defaultTtl = defaultTtl;
        this.handleFunction = handleFunction;
        //初始化一个线程扫描想定保存时间
        ScheduledExecutorService service = Executors.newSingleThreadScheduledExecutor(factory);
        service.scheduleAtFixedRate(() -> {
            long currentTimeSec = getCurrentTimeSec();
            for (Map.Entry<T, Long> entry : ttlMap.entrySet()) {
                T k = entry.getKey();
                Long v = entry.getValue();
                log.debug("当前监听值, k:{}, time:{}, 当前时间:{}", k, DateUtil.format(new Date(v * 1000), "yyyy-MM-dd HH:mm:ss"),
                        DateUtil.format(new Date(currentTimeSec * 1000), "yyyy-MM-dd HH:mm:ss"));
                if (v <= currentTimeSec) {
                    //到期，通知处理
                    try {
                        handleFunction.accept(k);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    remove(k);
                }
            }
        }, period, period, TimeUnit.SECONDS);
        //添加关闭清理钩子
        addShutDownHook();
    }

    public static long getCurrentTimeSec() {
        return System.currentTimeMillis() / 1000;
    }

    public void add(T k) {
        long currentTimeSec = getCurrentTimeSec();
        ttlMap.put(k, defaultTtl + currentTimeSec);
    }

    public void remove(T k) {
        ttlMap.remove(k);
    }

    public void refreshTtl(T k) {
        long currentTimeSec = getCurrentTimeSec();
        ttlMap.computeIfPresent(k, (key, value) -> defaultTtl + currentTimeSec);
    }

    private void addShutDownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("程序即将关闭，所有值均进行过期清理：{}", ttlMap);
            for (Map.Entry<T, Long> entry : ttlMap.entrySet()) {
                T k = entry.getKey();
                try {
                    handleFunction.accept(k);
                    remove(k);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }));
    }

    static class TtlListenerThreadFactory implements ThreadFactory {
        private final AtomicInteger num = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable r) {
            Thread thread = new Thread(r, "Daemon-TtlListener-" + num.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        }
    }
}

