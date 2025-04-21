package com.vire.code.scenario.scenario.rmi;

import cn.hutool.cache.impl.LRUCache;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

/**
 * @author limeijin@vire.cn
 */
@SuppressWarnings("unchecked")
@Slf4j
public class RmiScenarioNativeUtil {

    public static <T extends RemoteLibrary> T loadLib(Class<T> clazz) {
        LoadLib loadLib = clazz.getAnnotation(LoadLib.class);
        if (loadLib == null) {
            throw new ServiceException(clazz.getName() + "没有使用LoadLib注解");
        }
        String libName = loadLib.libName();
        T instance;
        try {
            Native.setProtected(true);
            instance = Native.load(libName, clazz);
            if (loadLib.logTime()) {
                instance = logExecTime(instance, clazz, libName);
            }
            if (loadLib.syncLib()) {
                instance = synchronizedLib(instance, clazz, libName);
            }
        } catch (Throwable e) {
            log.error("加载动态库失败：{}", libName, e);
            instance = synchronizedLib(null, clazz, libName);
        }
        return instance;
    }

    private static final int LOCK_CAPABILITY = 10_000;
    private static final LRUCache<Integer, Object> lock = new LRUCache<>(LOCK_CAPABILITY);


    private static <T extends RemoteLibrary> T logExecTime(final Library library, Class<T> cls, String libName) {
        if (library == null) {
            InvocationHandler newHandler = (proxy, method, args) -> {
                throw new ServiceException("本地库加载失败，请联系管理员");
            };
            return (T) Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls}, newHandler);
        }
        InvocationHandler newHandler = (proxy, method, args) -> {
            long start = System.currentTimeMillis();
            try {
                return method.invoke(library, args);
            } finally {
                long end = System.currentTimeMillis();
                long cost = end - start;
                String out = getParamsStr(args);
                log.info("执行本地方法耗时：{}ms, {}.{}({})", cost, libName, method.getName(), out);
            }
        };
        Class<? extends Library> libCls = library.getClass();
        return (T) Proxy.newProxyInstance(libCls.getClassLoader(), libCls.getInterfaces(), newHandler);
    }

    private static <T extends RemoteLibrary> T synchronizedLib(final Library library, Class<T> cls, String libName) {
        if (library == null) {
            InvocationHandler newHandler = (proxy, method, args) -> {
                throw new ServiceException("本地库加载失败，请联系管理员");
            };
            return (T) Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls}, newHandler);
        }
        InvocationHandler newHandler = (proxy, method, args) -> {
            try {
                ScenarioEditor annotation = method.getAnnotation(ScenarioEditor.class);
                if (annotation != null) {
                    if (annotation.removeNativeCache()) {
                        lock.remove((Integer) args[0]);
                    }
                    if (annotation.sync()) {
                        synchronized (library) {
                            return method.invoke(library, args);
                        }
                    }
                }

                if (args == null || args.length == 0 || !(args[0] instanceof Integer)) {
                    return method.invoke(library, args);
                }
                Object lockObj = lock.get((Integer) args[0], true, Object::new);
                synchronized (lockObj) {
                    return method.invoke(library, args);
                }
            } catch (Throwable e) {
                log.error("本地库({}.{})出现意外错误", libName, method.getName(), e);
                throw new ServiceException("本地库出现意外错误");
            }
        };
        Class<? extends Library> libCls = library.getClass();
        return (T) Proxy.newProxyInstance(libCls.getClassLoader(), libCls.getInterfaces(), newHandler);
    }

    public static String getParamsStr(Object[] args) {
        final int maxArgsLength = 200;
        String s = args == null ? "[]" : JacksonUtil.toJsonStr(args);
        String argsStr = s.substring(1, s.length() - 1);
        String out = argsStr;
        if (argsStr.length() > maxArgsLength) {
            out = argsStr.substring(0, maxArgsLength) + "...";
        }
        return out;
    }

}
