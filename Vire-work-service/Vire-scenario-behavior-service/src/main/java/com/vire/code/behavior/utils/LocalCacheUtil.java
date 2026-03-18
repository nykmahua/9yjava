package com.vire.code.behavior.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import com.vire.code.behavior.utils.FileUtils;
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
     * 临时目录
     */
    private static final String PLATFORM_CACHE_TMP_PATH = Paths.get(FileUtils.getTmpDirPath(), "PlatformCache").toAbsolutePath().toString();
    public static final String MODEL_LIBRARY_CACHE_TMP_PATH = Paths.get(FileUtils.getTmpDirPath(), "ModelLibraryCache").toAbsolutePath().toString();
    public static final String MODEL_ACTION_CACHE_TMP_PATH = Paths.get(FileUtils.getTmpDirPath(), "ModelActionCache").toAbsolutePath().toString();

    public static final String BEHAVIOR_CACHE_TMP_PATH = Paths.get(FileUtils.getTmpDirPath(), "BehaviorCache").toAbsolutePath().toString();

    /**
     * 创建一个临时目录，存放指定平台的编辑缓存
     * 将模型库目录中的指定文件拷贝至模型缓存目录
     *
     * @param modelLibraryLocalPath
     * @param sourceFile
     * @return
     */
    public static String genPlatformLocalCache(String randomId,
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
            log.warn(String.format("清理平台本地缓存出现异常, 目录:%s", PLATFORM_CACHE_TMP_PATH), e);
        }
    }


    public static String obtainModelLibraryCacheRandomPath() {
        String uuid = UUID.fastUUID().toString(true);
        return Paths.get(MODEL_LIBRARY_CACHE_TMP_PATH, uuid).toAbsolutePath().toString();
    }

    public static String obtainBehaviorCacheRandomPath() {
        String uuid = UUID.fastUUID().toString(true);
        return Paths.get(BEHAVIOR_CACHE_TMP_PATH, uuid).toAbsolutePath().toString();
    }



    public static String actionLocalCachePath() {
        return MODEL_ACTION_CACHE_TMP_PATH;
    }

    public static String obtainRandomActionLocalCachePath() {
        String uuid = UUID.fastUUID().toString(true);
        return Paths.get(MODEL_ACTION_CACHE_TMP_PATH, uuid).toAbsolutePath().toString();
    }


    public static void main(String[] args) {
        System.out.println(new File("").exists());
    }
}
