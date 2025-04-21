package com.vire.code.scenario.module.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.nio.file.Paths;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/25 10:24
 */
@Slf4j
public class LocalCacheUtil {
    /**
     * 平台的sourceFile拷贝缓存目录
     */
    private static final String PLATFORM_CACHE_TMP_PATH = Paths.get(FileUtil.getTmpDirPath(), "PlatformCache").toAbsolutePath().toString();
    /**
     * 模型库缓存目录
     */
    public static final String MODEL_LIBRARY_CACHE_TMP_PATH = Paths.get(FileUtil.getTmpDirPath(), "ModelLibraryCache").toAbsolutePath().toString();
    /**
     * 模型公共缓存目录
     */
    public static final String COMMON_CACHE_TMP_PATH = Paths.get(FileUtil.getTmpDirPath(), "ModelCommonCache").toAbsolutePath().toString();

    /**
     * 创建一个临时目录，存放指定平台的编辑缓存
     * 将模型库目录中的指定文件拷贝至模型缓存目录
     *
     * @param randomId              随机ID
     * @param modelLibraryLocalPath 模型库目录
     * @param sourceFile            模型库内文件相对路径
     * @return 复制sourceFile后的目标目录
     */
    public static String genLocalCache(String randomId,
                                       String modelLibraryLocalPath,
                                       String sourceFile) {
        String destDirPath = new File(Paths.get(PLATFORM_CACHE_TMP_PATH, randomId).toAbsolutePath().toString()).getAbsolutePath();
        String originFilePath = Paths.get(modelLibraryLocalPath, sourceFile).toAbsolutePath().toString();
        String targetFilePath = Paths.get(destDirPath, sourceFile).toAbsolutePath().toString();
        FileUtil.copy(originFilePath, targetFilePath, true);
        return destDirPath;
    }

    public static void clearLocalPlatformCache() {
        try {
            FileUtil.del(PLATFORM_CACHE_TMP_PATH);
        } catch (Exception e) {
            log.warn("清理平台本地缓存出现异常, 目录:{}", PLATFORM_CACHE_TMP_PATH, e);
        }
    }

    public static void clearCommonCache() {
        try {
            FileUtil.del(COMMON_CACHE_TMP_PATH);
        } catch (Exception e) {
            log.warn("清理平台本地缓存出现异常, 目录:{}", COMMON_CACHE_TMP_PATH, e);
        }
    }

    public static String obtainModelLibraryCacheRandomPath() {
        String uuid = UUID.fastUUID().toString(true);
        return Paths.get(MODEL_LIBRARY_CACHE_TMP_PATH, uuid).toAbsolutePath().toString();
    }

    public static String genModelCommonCacheRandomPath(String dir) {
        String uuid = UUID.fastUUID().toString(true);
        return Paths.get(COMMON_CACHE_TMP_PATH, dir, uuid).toAbsolutePath().toString();
    }

    public static String genModelCommonCacheRandomPath(String dir, String randomId) {
        return Paths.get(COMMON_CACHE_TMP_PATH, dir, randomId).toAbsolutePath().toString();
    }

    public static void main(String[] args) {
        System.out.println(new File("").exists());
    }
}
