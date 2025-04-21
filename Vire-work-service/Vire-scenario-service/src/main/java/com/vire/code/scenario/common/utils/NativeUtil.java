package com.vire.code.scenario.common.utils;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.DoubleByReference;

/**
 * @author limeijin@vire.cn
 * @since 2025/1/6 11:28
 */
public class NativeUtil {
    public static Memory stringToMemory(String str) {
        Memory memory = new Memory(str.getBytes().length + 1);
        memory.setString(0, str);
        return memory;
    }

    public static double getAndFree(DoubleByReference reference) {
        double value = reference.getValue();
        Pointer pointer = reference.getPointer();
        Native.free(Pointer.nativeValue(pointer));
        Pointer.nativeValue(pointer, 0);
        return value;
    }

    public static String getStringAndFree(Pointer pointer) {
        String value = pointer.getString(0);
        Native.free(Pointer.nativeValue(pointer));
        Pointer.nativeValue(pointer, 0);
        return value;
    }

    public static String getString(Pointer pointer) {
        return pointer.getString(0);
    }

}
