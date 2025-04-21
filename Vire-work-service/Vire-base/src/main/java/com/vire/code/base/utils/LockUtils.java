package com.vire.code.base.utils;

/**
 * @author luohuanran@vire.cn
 * @date 2024/8/30 15:55
 */
public class LockUtils {

    public static void sync(String lockKey, Runnable task) {
        String lockKeyInternal = lockKey.intern();
        synchronized (lockKeyInternal) {
            task.run();
        }
    }
}
