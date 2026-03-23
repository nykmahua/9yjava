package com.vire.code.minio.init;

import com.vire.code.base.automigration.SchemaHistoryManager;
import com.vire.code.base.automigration.entity.SchemaHistory;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.config.MinioConfig;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipFile;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Component
@Slf4j
public class InitFiles {

    @Autowired
    private SchemaHistoryManager historyManager;

    @Value("${init_files_archive:}")
    private String initFilesArchive;

    public static MinioClient minioClient = MinioConfig.minioClient();

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        if (StringUtils.isBlank(initFilesArchive)) {
            return;
        }

        log.info("导入初始化文件...");

        //使用默认的管理员账户
        LoginUtil.cacheUser(CommonConstants.ADMIN_USER_ID);
        SchemaHistory history = new SchemaHistory();
        history.setVersion("");

        history.setDescription("导入初始化文件");
        history.setInstalledBy("system");
        history.setScript("初始化文件");

        historyManager.checkScriptThenRunAndSaveHistory(history, () -> {
            try {
                uploadFiles();
            } catch (Exception e) {
                log.error("导入初始化文件失败", e);
                throw new RuntimeException(e);
            }
        });

        log.info("导入初始化文件完成");
    }

    private void uploadFiles() throws IOException {
        ExecutorService executor = Executors.newFixedThreadPool(16);

        try (ZipFile zipFile = new ZipFile(initFilesArchive)) {
            Enumeration<ZipArchiveEntry> entries = zipFile.getEntries();
            Set<String> existBuckets = new HashSet<>();
            List<Future<?>> futures = new ArrayList<>();

            while (entries.hasMoreElements()) {
                ZipArchiveEntry entry = entries.nextElement();
                String name = entry.getName();
                if (name.endsWith("/")) {
                    continue;
                }

                String[] nameParts = StringUtils.split(name, "/");
                String bucket = nameParts[0];
                String fileName = nameParts[nameParts.length - 1];
                if (!existBuckets.contains(bucket) && !bucketExists(bucket)) {
                    createBucket(bucket);
                    existBuckets.add(bucket);
                }

                Future<?> future = executor.submit(() -> {
                    try {
                        uploadFile(zipFile, entry, bucket, name, fileName);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
                futures.add(future);
            }

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException | ExecutionException e) {
                    throw new RuntimeException(e);
                }
            }
        } finally {
            executor.shutdown();
        }
    }

    private void uploadFile(ZipFile zipFile, ZipArchiveEntry entry, String bucket, String name, String fileName) throws IOException {
        try (InputStream input = new BufferedInputStream(zipFile.getInputStream(entry))) {
            PutObjectArgs.Builder builder = PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(fileName)
                    .stream(input, entry.getSize(), -1);
            minioClient.putObject(builder.build());
            log.info("文件{}上传成功", name);
        } catch (Exception e) {
            log.error("文件{}上传失败", name, e);
            throw new RuntimeException("文件 " + name + " 上传失败");
        }
    }

    private boolean bucketExists(String bucket) {
        try {
            return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void createBucket(String bucket) {
        try {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
