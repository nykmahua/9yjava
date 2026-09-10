package com.vire.code.base.utils;

import java.nio.file.Paths;
import java.util.Locale;

/**
 * 本地动态库路径工具。
 */
public final class NativeLibraryPathUtil {

    private NativeLibraryPathUtil() {
    }

    /**
     * 根据当前操作系统生成动态库名称，并与配置的动态库目录拼接。
     *
     * @param libraryDirectory 动态库目录，为空时交给 JNA 按库名查找
     * @param libraryName      不包含前缀和扩展名的动态库名称
     * @return JNA 可加载的动态库路径或库名
     */
    public static String resolve(String libraryDirectory, String libraryName) {
        if (libraryDirectory == null || libraryDirectory.trim().isEmpty()) {
            return libraryName;
        }
        return Paths.get(libraryDirectory, System.mapLibraryName(libraryName))
                .toAbsolutePath()
                .normalize()
                .toString();
    }

    /**
     * 判断文件是否为当前操作系统使用的动态库文件。
     */
    public static boolean isCurrentPlatformLibrary(String fileName) {
        if (fileName == null) {
            return false;
        }
        String mappedName = System.mapLibraryName("library");
        int extensionIndex = mappedName.lastIndexOf('.');
        if (extensionIndex < 0) {
            return false;
        }
        String extension = mappedName.substring(extensionIndex).toLowerCase(Locale.ROOT);
        return fileName.toLowerCase(Locale.ROOT).endsWith(extension);
    }
}
