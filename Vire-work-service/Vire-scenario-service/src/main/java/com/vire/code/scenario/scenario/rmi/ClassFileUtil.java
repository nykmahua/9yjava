package com.vire.code.scenario.scenario.rmi;

import com.sun.jna.NativeLibrary;
import com.vire.code.scenario.common.utils.NativeUtil;
import javassist.*;
import lombok.SneakyThrows;

import java.rmi.RemoteException;
import java.util.HashMap;

/**
 *
 * @author limeijin@vire.cn
 * @since 2025/3/27 10:43
 */
public class ClassFileUtil {

    private static final JnaInterfaceClassLoader loader = new JnaInterfaceClassLoader();
    private static final ClassLoader defaultClassLoader = ClassFileUtil.class.getClassLoader();
    private static final ClassPool pool;

    static {
        pool = ClassPool.getDefault();
        pool.appendClassPath(new LoaderClassPath(defaultClassLoader));
    }

    /**
     * 处理接口，让接口满足RMI要求
     */
    @SuppressWarnings("unchecked")
    @SneakyThrows
    public static Class<RemoteLibrary> handleRmiInterface(Class<?> clazz) {
        CtClass aClass = pool.get(clazz.getName());
        out:
        for (CtMethod method : aClass.getDeclaredMethods()) {
            CtClass[] exceptionTypes = method.getExceptionTypes();
            for (CtClass exceptionType : exceptionTypes) {
                if (exceptionType.getName().equals(RemoteException.class.getName())) {
                    continue out;
                }
            }
            CtClass[] newExceptions = new CtClass[exceptionTypes.length + 1];
            System.arraycopy(exceptionTypes, 0, newExceptions, 0, exceptionTypes.length);
            newExceptions[newExceptions.length - 1] = pool.get(RemoteException.class.getName());
            method.setExceptionTypes(newExceptions);
        }
        return (Class<RemoteLibrary>) aClass.toClass(loader, null);
    }

    public static class JnaInterfaceClassLoader extends ClassLoader {
        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            return defaultClassLoader.loadClass(name);
        }
    }
}
