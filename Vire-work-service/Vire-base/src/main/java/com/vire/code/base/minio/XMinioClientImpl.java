/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.base.minio;

import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.XResult;
import com.vire.code.exception.ServiceException;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MinioClient;
import io.minio.StatObjectArgs;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
public class XMinioClientImpl implements XMinioClient {

    private final MinioClient minioClient;

    public XMinioClientImpl(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    @Override
    public GetObjectResponse get(Long fileId) {
        MinioFileCommonVo fileInfo = getFileInfo(fileId);
        String bucket = fileInfo.getBucketName();
        String object = fileInfo.getMinioPath();
        return get(bucket, object);
    }

    public GetObjectResponse get(String bucket, String object) {
        GetObjectArgs.Builder builder = GetObjectArgs.builder()
                .bucket(bucket)
                .object(object);
        try {
            return minioClient.getObject(builder.build());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void download(Long fileId, File dest) {
        MinioFileCommonVo fileInfo = getFileInfo(fileId);
        String bucket = fileInfo.getBucketName();
        String object = fileInfo.getMinioPath();
        download(bucket, object, dest);
    }

    private void download(String bucket, String object, File dest) {
        GetObjectArgs.Builder builder = GetObjectArgs.builder()
                .bucket(bucket)
                .object(object);
        try (GetObjectResponse resp = minioClient.getObject(builder.build());
             OutputStream output = Files.newOutputStream(dest.toPath())) {
            byte[] buffer = new byte[1024 * 32];
            int len;
            while ((len = resp.read(buffer)) != -1) {
                output.write(buffer, 0, len);
            }
        } catch (Exception e) {
            log.error("下载文件失败", e);
            throw new ServiceException("下载文件失败");
        }
    }

    // TODO: 实测速度更慢，待分析原因
    private void downloadChunked(String bucket, String object, File dest) {
        try (RandomAccessFile rFile = new RandomAccessFile(dest, "rw")) {
            StatObjectArgs.Builder builder = StatObjectArgs.builder()
                    .bucket(bucket)
                    .object(object);
            long fileSize = minioClient.statObject(builder.build()).size();
            long partSize = 100 * 1024 * 1024;
            int partCount = (int) Math.ceil((double) fileSize / partSize);

            rFile.setLength(fileSize);

            ExecutorService executorService = Executors.newFixedThreadPool(Math.min(partCount, 8));
            CountDownLatch latch = new CountDownLatch(partCount);
            AtomicReference<Exception> atomicOuterE = new AtomicReference<>();
            for (int i = 0; i < partCount; i++) {
                int finalI = i;
                executorService.submit(() -> {
                    long startByte = finalI * partSize;
                    try (GetObjectResponse resp = minioClient.getObject(GetObjectArgs.builder()
                            .bucket(bucket)
                            .object(object)
                            .offset(startByte)
                            .length(partSize)
                            .build());
                         RandomAccessFile rPartFile = new RandomAccessFile(dest, "rw")
                    ) {
                        rPartFile.seek(startByte);
                        byte[] buf = new byte[1024];
                        int len;
                        while ((len = resp.read(buf)) != -1) {
                            rPartFile.write(buf, 0, len);
                        }
                    } catch (Exception e) {
                        log.error("下载文件分片失败", e);
                        atomicOuterE.set(e);
                    } finally {
                        latch.countDown();
                    }
                });
            }
            latch.await();
            executorService.shutdown();

            Exception outerE = atomicOuterE.get();
            if (outerE != null) {
                throw outerE;
            }
        } catch (Exception e) {
            log.error("下载文件失败", e);
            throw new ServiceException("下载文件失败");
        }
    }

    private MinioFileCommonVo getFileInfo(Long fileId) {
        MinioFeignClient feignClient = ApplicationContext.getBean(MinioFeignClient.class);
        return XResult.unwrap(() -> feignClient.get(fileId), "获取文件信息失败");
    }

}
