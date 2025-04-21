package com.vire.code.scenario.common.core.sync;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.lock.LockInfo;
import com.baomidou.lock.LockTemplate;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.utils.SpringContextUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/17 9:38
 */
@Slf4j
@Component
public class SyncRemoteRepositoryManager {

    private static Map<String, SyncRemoteRepositoryExecutor> executorFactory;
    private static Map<String, Integer> currentTaskCount = new HashMap<>();
    private static Map<String, Long> currentTaskMaxId = new HashMap<>();
    private static Map<String, Integer> TASK_MAX_COUNT = new HashMap<>();

    static {
        TASK_MAX_COUNT.put(SyncRemoteRepositoryTypeEnum.MODEL_LIBRARY.name(), 200);
        TASK_MAX_COUNT.put(SyncRemoteRepositoryTypeEnum.SCENARIO.name(), 500);
    }

    private static Integer MAX_QUEUE_LENGTH = 1000;

    // 同步远程仓库的线程池
    private static final ThreadPoolExecutor SYNC_REMOTE_REPOSITORY_THREAD_POOL = new ThreadPoolExecutor(100, 150,
            0, TimeUnit.SECONDS, new LinkedBlockingQueue<>(MAX_QUEUE_LENGTH));

    @Autowired
    public SyncRemoteRepositoryManager(List<SyncRemoteRepositoryExecutor> executors) {
        if (CollectionUtil.isNotEmpty(executors)) {
            this.executorFactory = executors.stream().collect(Collectors.toMap(SyncRemoteRepositoryExecutor::getType, a -> a, (a1, a2) -> a2));
        }
    }

    public static Long getLatestSourceId(String type) {
        Long l = currentTaskMaxId.get(type);
        return Objects.isNull(l) ? 0 : l;
    }

    public static Integer getCanAddTaskNum(String type) {
        Integer i = currentTaskCount.get(type);
        Integer remain = Objects.isNull(i) ? 0 : i;
        return TASK_MAX_COUNT.get(type) - remain;
    }

    /**
     * 提交任务
     *
     * @param tasks
     * @return 是否当前任务已提交饱和
     */
    public static boolean addTask(List<SyncRemoteRepositoryTaskInfo> tasks) {
        if (CollectionUtil.isEmpty(tasks)) {
            return true;
        }
        String type = tasks.get(0).getType();
        AtomicBoolean full = new AtomicBoolean(false);
        // 与减少计数同步
        countLock(type, type1 -> {
            Integer currentTaskNum = currentTaskCount.get(type1);
            if (Objects.isNull(currentTaskNum)) {
                currentTaskNum = 0;
            }
            // 计算还能入的个数
            Integer maxCount = TASK_MAX_COUNT.get(type1);
            int remain = maxCount - currentTaskNum;
            if (remain <= 0) {
                full.set(true);
            } else {
                List<SyncRemoteRepositoryTaskInfo> tmp;
                if (remain <= tasks.size()) {
                    full.set(true);
                    currentTaskCount.put(type1, currentTaskNum + remain);
                    List<SyncRemoteRepositoryTaskInfo> sub = CollectionUtil.sub(tasks, 0, remain);
                    SyncRemoteRepositoryTaskInfo lastTaskInfo = sub.get(sub.size() - 1);
                    Long maxId = lastTaskInfo.getSourceId();
                    currentTaskMaxId.put(type1, maxId);
                    tmp = sub;
                } else {
                    full.set(false);
                    currentTaskCount.put(type1, currentTaskNum + tasks.size());
                    Long maxId = tasks.get(tasks.size() - 1).getSourceId();
                    currentTaskMaxId.put(type1, maxId);
                    tmp = tasks;
                }
                tmp.forEach(a -> {
                    SYNC_REMOTE_REPOSITORY_THREAD_POOL.submit(new SyncRemoteRepositoryTask(a));
                });
            }
        });
        return full.get();
    }

    public static boolean countLock(String type, Consumer<String> consumer) {
        LockTemplate lockTemplate = SpringContextUtils.getBean(LockTemplate.class);
        String key = "SyncRemoteRepository:count:" + type;
        LockInfo lock = lockTemplate.lock(key);
        if (Objects.nonNull(lock)) {
            try {
                consumer.accept(type);
            } finally {
                try {
                    lockTemplate.releaseLock(lock);
                } catch (Exception e) {
                    log.error("释放锁失败, {}", key, e);
                }
            }
            return true;
        }
        return false;
    }

    public static boolean execLock(String type, Long sourceId, Function<Long, Boolean> function) {
        LockTemplate lockTemplate = SpringContextUtils.getBean(LockTemplate.class);
        String key = "SyncRemoteRepository:exec:" + type + ":" + sourceId;
        LockInfo lock = lockTemplate.lock(key, 10 * 60 * 1000, 5 * 1000);
        Boolean apply = false;
        if (Objects.nonNull(lock)) {
            try {
                // 设置为进行中
                apply = function.apply(sourceId);
            } finally {
                try {
                    lockTemplate.releaseLock(lock);
                } catch (Exception e) {
                    log.error("释放锁失败, {}", key, e);
                }
            }
        }

        return Objects.nonNull(lock) && apply;
    }

    public static class SyncRemoteRepositoryTask implements Runnable {

        private SyncRemoteRepositoryTaskInfo taskInfo;

        public SyncRemoteRepositoryTask(SyncRemoteRepositoryTaskInfo taskInfo) {
            this.taskInfo = taskInfo;
        }

        @Override
        public void run() {
            LoginUtil.cacheUser(0L);
            try {
                // 直接进行执行
                String type = taskInfo.getType();
                SyncRemoteRepositoryExecutor syncRemoteRepositoryExecutor = executorFactory.get(type);
                if (Objects.isNull(syncRemoteRepositoryExecutor)) {
                    return;
                }

                // 执行实际的任务
                boolean b = execLock(type, taskInfo.getSourceId(), syncRemoteRepositoryExecutor::startSyncing);
                if (b) {
                    try {
                        syncRemoteRepositoryExecutor.execute(taskInfo.getSourceId());
                    } catch (Exception e) {
                        log.error("同步远程仓库异常, taskInfo:{}", JSON.toJSONString(taskInfo), e);
                    } finally {
                        syncRemoteRepositoryExecutor.endSyncing(taskInfo.getSourceId());
                    }
                }
                // 执行任务计数
                countLock(type, lockKey -> {
                    Integer i = currentTaskCount.get(lockKey);
                    if (Objects.nonNull(i)) {
                        currentTaskCount.put(lockKey, --i);
                    }
                });
            } finally {
                LoginUtil.remove();
            }
        }
    }
}
