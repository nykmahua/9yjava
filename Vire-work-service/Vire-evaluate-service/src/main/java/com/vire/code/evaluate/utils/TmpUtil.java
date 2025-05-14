package com.vire.code.evaluate.utils;

import cn.hutool.core.lang.UUID;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 14:16
 */
public class TmpUtil {
    public static Path getTmpDir() {
        return Paths.get(System.getProperty("java.io.tmpdir"));
    }

    public static Path getEvaluateTmpDir() {
        return getTmpDir().resolve("evaluate");
    }

    public static Path getEvaluateUuidDir() {
        return getEvaluateTmpDir().resolve(UUID.fastUUID().toString(true));
    }


}
