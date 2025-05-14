package com.vire.code.behavior.utils;

import com.google.common.collect.Maps;

import java.util.Map;
import java.util.Optional;

/**
 * 用户上下文
 *
 * @author liuxuan
 */
public class UserContextHolder {

    private ThreadLocal<Map<String, String>> threadLocal;

    private UserContextHolder() {
        this.threadLocal = new ThreadLocal<>();
    }

    public static UserContextHolder getInstance() {
        return SingletonHolder.sInstance;
    }

    public static class SingletonHolder {
        private static final UserContextHolder sInstance = new UserContextHolder();
    }

    /**
     * 添加Map集合上下文
     *
     * @param map
     */
    public void setContext(Map<String, String> map) {
        this.threadLocal.set(map);
    }

    /**
     * 添加单个上下文
     *
     * @param key
     * @param value
     */
    public void setContext(String key, String value) {
        Map<String, String> mapValue = Maps.newHashMap();
        mapValue.put(key, value);
        this.threadLocal.set(mapValue);
    }

    /**
     * 获取用户信息
     *
     * @return 返回用户账号，如果没有则返回游客
     */
    public String getUserAccount() {
        return Optional.ofNullable(this.getContext("username")).orElse("guest");
    }

    /**
     * 获取用户ID
     *
     * @return 返回用户ID，如果没有则返回 0
     */
    public String getUserId() {
        String userId = this.getContext("userId");
        return userId != null ? userId : "1";
    }

    /**
     * 获取用户上下文信息
     *
     * @param key
     * @return
     */
    public String getContext(String key) {
        return Optional.ofNullable(threadLocal.get()).orElse(Maps.newHashMap()).get(key);
    }

    public void clear() {
        threadLocal.remove();
    }
}
