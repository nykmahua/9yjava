package com.vire.code.base.utils;

import cn.hutool.core.io.FileUtil;

import java.nio.file.Path;

public class PathUtil {

    public static void createPath(Path path) {
        if (!FileUtil.exist(path.toAbsolutePath().toString())) {
            FileUtil.touch(path.toAbsolutePath().toString());
        }
    }
}
