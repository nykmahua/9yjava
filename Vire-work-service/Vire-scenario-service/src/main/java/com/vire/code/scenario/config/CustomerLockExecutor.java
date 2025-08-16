package com.vire.code.scenario.config;

import com.baomidou.lock.executor.LockExecutor;
import com.vire.code.scenario.scenario.utils.TtlListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author luohuanran@vire.cn
 * @date 2025/1/7 16:10
 */
@Component
@Slf4j
public class CustomerLockExecutor implements LockExecutor<Thread>, InitializingBean {
    public static final String MODEL_LIBRARY_LOCK = "ModelLibraryLock";
    public static final String SCENARIO_LOCK = "ScenarioLock";
    public static final String SCENARIO_EDIT_LOCK = "ScenarioEditLock";
    public static final String PLUGIN_LOCK = "PluginLock";

    private static final Map<String, Object> lock = new ConcurrentHashMap<>();

    private static TtlListener<String> ttlListener;

    @Override
    public void afterPropertiesSet() {
        // 在bean初始化后进行的调用, 初始化一个过期监听
        ttlListener = new TtlListener<>(30 * 60, 4, CustomerLockExecutor::consumer);
    }

    private static void consumer(String key) {
        lock.remove(key);
    }

    @Override
    public Thread acquire(String lockKey, String lockValue, long expire, long acquireTimeout) {
        Object o1 = lock.putIfAbsent(lockKey, lockValue);
        if (Objects.isNull(o1)) {
            ttlListener.add(lockKey);
            // 表示之前不存在
            return Thread.currentThread();
        }
        return null;
    }

    @Override
    public boolean releaseLock(String key, String value, Thread lockInstance) {
        synchronized (key.intern()) {
            Object o = lock.get(key);
            if (value.equals(o)) {
                lock.remove(key);
                ttlListener.remove(key);
                return true;
            } else {
                return false;
            }
        }
    }
}
