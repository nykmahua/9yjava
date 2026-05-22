package com.vire.code.base.utils;

import cn.hutool.core.io.FileUtil;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PathUtil {

    public static void createPath(Path path) {
        if (!FileUtil.exist(path.toAbsolutePath().toString())) {
            FileUtil.touch(path.toAbsolutePath().toString());
        }
    }

    public static Path joinPath(Path rootPath, Path currFilePath, String pathStr) {
        // 拼接路径为空直接返回当前文件父目录
        if (StrUtils.isBlank(pathStr)) {
            return currFilePath.getParent() != null ? currFilePath.getParent() : rootPath;
        }
        // 1. ./ ../ 开头：当前文件目录为基准
        if (pathStr.startsWith("./") || pathStr.startsWith("../")) {
            Path base = currFilePath.getParent() == null ? rootPath : currFilePath.getParent();
            return normalize(base.resolve(pathStr));
        }

        // 2. 纯文件名（无任何分隔符）：文件，放当前同级
        if (!pathStr.contains("/") && !pathStr.contains("\\")) {
            Path base = currFilePath.getParent() == null ? rootPath : currFilePath.getParent();
            return normalize(base.resolve(pathStr));
        }

        // 3. 不以 . 开头 + 带层级路径 -> 根目录下相对路径
        return normalize(rootPath.resolve(pathStr));
    }

    private static Path normalize(Path path) {
        try {
            return path.toRealPath();
        }catch (IOException e) {
            return path.normalize();
        }
    }
}
