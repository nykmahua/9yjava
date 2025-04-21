package com.vire.code.scenario.scenario.utils;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/17 15:18
 */
public class ServerInstanceUtil {
    private static final ThreadLocal<String> SERVER_INSTANCE_ID = new ThreadLocal<>();

    public static String getServerInstanceId() {
        return SERVER_INSTANCE_ID.get();
    }

    public static void setServerInstanceId(String serverInstanceId) {
        SERVER_INSTANCE_ID.set(serverInstanceId);
    }

    public static void remove() {
        SERVER_INSTANCE_ID.remove();
    }

}
