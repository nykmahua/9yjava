package com.vire.code.base.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.lang.UUID;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/10 16:43
 */
@Slf4j
public class MinioUtil {

    /**
     * 插件资源存储bucket
     */
    public static final String PLUGIN_RESOURCE_BUCKET = "plugin-resource";

    /**
     * 想定文件存储bucket
     */
    public static final String SCENARIO_FILE_BUCKET = "scenario-file";

    /**
     * 脚本压缩包bucket
     */
    public static final String SCRIPT_ARCHIVE_BUCKET = "script-archive";

    private static File getTmpDir() {
        String uuid = UUID.fastUUID().toString(true);
        //优先使用设置的临时目录
        String property = FileUtil.getTmpDirPath();
        File tmp = new File(property, uuid);
        boolean ok = tmp.mkdirs();
        if (!ok) {
            throw new ServiceException("临时文件夹创建失败");
        }
        return tmp;
    }

    public static File downloadFile(Long fileId, String tmpDir) {
        MinioFeignClient feignClient = ApplicationContext.getBean(MinioFeignClient.class);
        InputStream inputStream = feignClient.downloadFile(fileId);
        String uuid = UUID.fastUUID().toString(true);
        File tmpDirFile = new File(tmpDir + "/" + uuid + ".tmp");
        tmpDirFile = FileUtil.writeFromStream(inputStream, tmpDirFile, true);
        if (FileUtil.isEmpty(tmpDirFile)) {
            log.info("下载文件为空，fileId:{}", fileId);
            throw new ServiceException("文件为空");
        }
        return tmpDirFile;
    }


    public static File downloadFile(Long fileId) {
        File tmpDir = getTmpDir();
        return downloadFile(fileId, tmpDir.getAbsolutePath());
    }

    @SneakyThrows
    public static File downloadAndUnzipFile(Long fileId, File destDir) {
        return downloadAndUnzipFile(fileId, destDir, true);
    }

    @SneakyThrows
    public static File downloadAndUnzipFile(Long fileId, File destDir, boolean parallel) {
        File file = downloadFile(fileId);
        File unzip;
        log.info("解压想定压缩文件, 当前模式:{}", parallel ? "并行" : "串行");
        if (parallel) {
            try {
                try {
                    unzip = ParallelUtil.unzip(file, destDir, StandardCharsets.UTF_8);
                } finally {
                    FileUtil.del(file.getParentFile());
                }
            } catch (Exception e) {
                Result<?> result = JacksonUtil.readValue(IoUtil.readUtf8(Files.newInputStream(file.toPath())), Result.class);
                throw new ServiceException(result.getMsg());
            }
        } else {
            try {
                try {
                    unzip = ZipUtil.unzip(file, destDir);
                } finally {
                    FileUtil.del(file.getParentFile());
                }
            } catch (Exception e) {
                log.error("文件解压失败", e);
                throw new ServiceException("文件解压失败");
            }
        }
        return unzip;
    }

    @SneakyThrows
    private static Long zipAndUploadFile(File srcFile, String bucket, String... ignoreFiles) {
        return zipAndUploadFile(srcFile, bucket, true, ignoreFiles);
    }

    @SneakyThrows
    private static Long zipAndUploadFile(File srcFile, String bucket, boolean parallel, String... ignoreFiles) {
        File zipFile = new File(srcFile.getParent(), srcFile.getName() + ".zip");

        log.info("压缩想定文件夹, 当前模式:{}", parallel ? "并行" : "串行");
        StopWatch watch = new StopWatch();
        watch.start();
        if (parallel) {
            ParallelUtil.zip(zipFile, StandardCharsets.UTF_8, true, pathname -> {
                String path = pathname.getAbsolutePath();
                return Arrays.stream(ignoreFiles).noneMatch(path::contains);
            }, srcFile);
        } else {
            cn.hutool.core.util.ZipUtil.zip(Files.newOutputStream(zipFile.toPath()), StandardCharsets.UTF_8, true, pathname -> {
                String path = pathname.getAbsolutePath();
                return Arrays.stream(ignoreFiles).noneMatch(path::contains);
            }, srcFile);
        }
        watch.stop();
        log.info("压缩想定文件夹, 耗时:{} s", watch.getTotalTimeSeconds());
        try {
            return uploadFile(bucket, zipFile);
        } finally {
            FileUtil.del(zipFile);
        }
    }

    private static Long uploadFile(String bucket, File file) {
        MinioFeignClient feignClient = ApplicationContext.getBean(MinioFeignClient.class);
        Result<MinioFileCommonVo> result = feignClient.addFileWithInputStream(bucket, file);
        if (result.isFail()) {
            throw new ServiceException("上传文件失败");
        }
        return result.getData().getId();
    }

    @SneakyThrows
    public static Long zipAndUploadScenarioIgnoreLib(File srcFile, List<String> libraryPaths) {
        return zipAndUploadScenarioIgnoreLib(srcFile, libraryPaths, true);
    }

    @SneakyThrows
    public static Long zipAndUploadScenarioIgnoreLib(File srcFile, List<String> libraryPaths, boolean parallel) {
        //根据是否关联模型库，忽略相关文件夹
        String[] pathsArray = libraryPaths == null ? new String[0] : libraryPaths.toArray(new String[0]);
        return zipAndUploadFile(srcFile, SCENARIO_FILE_BUCKET, parallel, pathsArray);
    }

    @SneakyThrows
    public static Long uploadScenario(File file) {
        return uploadFile(SCENARIO_FILE_BUCKET, file);
    }

    public static MinioFileCommonVo uploadPluginResource(File file) {
        MinioFeignClient feignClient = ApplicationContext.getBean(MinioFeignClient.class);
        Result<MinioFileCommonVo> result = feignClient.addFileWithInputStream(PLUGIN_RESOURCE_BUCKET, file);
        if (result.isFail()) {
            throw new ServiceException("上传文件失败");
        }
        return result.getData();

    }

    public static void delByFileID(long fileId) {
        MinioFeignClient feignClient = ApplicationContext.getBean(MinioFeignClient.class);
        Result<String> result = feignClient.delete(fileId);
        if (result.isFail()) {
            throw new ServiceException("删除文件失败");
        }
    }
}
