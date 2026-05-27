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

import cn.hutool.core.io.FileUtil;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.para.MinioFileCreateRequest;
import com.vire.code.base.feign.entity.para.MinioFileInfoGetRequest;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.XResult;
import com.vire.code.exception.ServiceException;
import com.vire.code.utils.StringUtils;
import io.minio.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.ClientAbortException;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.Deflater;

@Slf4j
public class XMinioClientImpl implements XMinioClient {

    private final MinioClient minioClient;

    private final Map<String, Boolean> BUCKET_MAP = new ConcurrentHashMap<>();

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

    @Override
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
    public void getArchive(OutputStream output, Long... fileIds) {
        if (fileIds == null || fileIds.length == 0) {
            return;
        }

        List<MinioFileCommonVo> minioFiles = getMultiFileInfo(Arrays.asList(fileIds));

        try (ZipArchiveOutputStream zos = new ZipArchiveOutputStream(output)) {
            zos.setLevel(Deflater.NO_COMPRESSION);
            for (MinioFileCommonVo minioFile : minioFiles) {
                String originalName = minioFile.getOriginalName();
                String bucketName = minioFile.getBucketName();
                String minioPath = minioFile.getMinioPath();

                GetObjectArgs arg = GetObjectArgs.builder().bucket(bucketName).object(minioPath).build();
                GetObjectResponse obj = minioClient.getObject(arg);

                ZipArchiveEntry entry = new ZipArchiveEntry(originalName);
                entry.setMethod(ZipArchiveEntry.DEFLATED);
                entry.setSize(obj.available());
                zos.putArchiveEntry(entry);
                try (ReadableByteChannel in = Channels.newChannel(obj)) {
                    ByteBuffer buffer = ByteBuffer.allocate(1024 * 1024 * 8);
                    while (in.read(buffer) != -1) {
                        buffer.flip();
                        WritableByteChannel out = Channels.newChannel(zos);
                        out.write(buffer);
                        buffer.clear();
                    }
                }
                zos.closeArchiveEntry();
            }
        } catch (Exception e) {
            if (e instanceof ClientAbortException) {
                log.info("文件[{}]下载取消", StringUtils.join(fileIds));
            } else {
                log.error("文件[{}]下载失败", StringUtils.join(fileIds), e);
                throw new ServiceException("文件下载失败");
            }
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

    @Override
    public MinioFileCommonVo getFileInfo(Long fileId) {
        MinioFeignClient feignClient = ApplicationContext.getBean(MinioFeignClient.class);
        return XResult.unwrap(() -> feignClient.get(fileId), "获取文件信息失败");
    }

    private List<MinioFileCommonVo> getMultiFileInfo(List<Long> fileIds) {
        if (fileIds == null || fileIds.isEmpty()) {
            return new ArrayList<>();
        }
        MinioFeignClient feignClient = ApplicationContext.getBean(MinioFeignClient.class);

        MinioFileInfoGetRequest fileInfoGetRequest = new MinioFileInfoGetRequest();
        fileInfoGetRequest.setIds(fileIds);

        return XResult.unwrap(() -> feignClient.infos2(fileInfoGetRequest), "获取文件信息失败");
    }

    @Override
    public Map<Long, MinioFileCommonVo> getMultiFileInfoAsMap(List<Long> fileIds) {
        List<MinioFileCommonVo> infoList = getMultiFileInfo(fileIds);
        if (infoList == null || infoList.isEmpty()) {
            return new HashMap<>();
        }

        Map<Long, MinioFileCommonVo> map = new HashMap<>();
        for (MinioFileCommonVo info : infoList) {
            map.put(info.getId(), info);
        }

        return map;
    }

    @Override
    public MinioFileCommonVo upload(String bucket, File file) {
        try (InputStream input = Files.newInputStream(file.toPath())) {
            return upload(bucket, file.getName(), file.length(), MediaType.APPLICATION_OCTET_STREAM_VALUE, input);
        } catch (Exception e) {
            log.error("上传文件失败", e);
            throw new ServiceException("文件上传失败");
        }
    }

    @Override
    public MinioFileCommonVo upload(String bucket, MultipartFile file) {
        try (InputStream input = file.getInputStream()) {
            return upload(bucket, file.getOriginalFilename(), file.getSize(), input);
        } catch (Exception e) {
            log.error("上传文件失败", e);
            throw new ServiceException("文件上传失败");
        }
    }

    @Override
    public MinioFileCommonVo upload(String bucket, String name, Long size, InputStream input) {
        return upload(bucket, name, size, "application/octet-stream", input);
    }

    @Override
    public MinioFileCommonVo upload(String bucket, String name, InputStream input) {
        return upload(bucket,name,-1L,"application/octet-stream",input);
    }

    @Override
    public MinioFileCommonVo upload(String bucket, String name, Long size, String contentType, InputStream input) {
        if (StringUtils.isBlank(bucket)) {
            throw new RuntimeException("bucket 不可为空");
        }
        if (StringUtils.isBlank(name)) {
            throw new RuntimeException("name 不可为空");
        }
        if (StringUtils.isBlank(contentType)) {
            contentType = "application/octet-stream";
        }

        String suffix = FileUtil.getSuffix(name);
        String object = StringUtils.getUUID();
        if (StringUtils.isNotEmpty(suffix)) {
            object = object + "." + suffix;
        }

        try {
            BucketExistsArgs bucketExistsArgs = BucketExistsArgs.builder().bucket(bucket).build();
            synchronized (this) {
                if (!BUCKET_MAP.getOrDefault(bucket, false)) {
                    if (!minioClient.bucketExists(bucketExistsArgs)) {
                        minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                        BUCKET_MAP.put(bucket, true);
                    }
                }
            }

            PutObjectArgs.Builder builder = PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(object)
                    .stream(input, size, 5242880L)
                    .contentType(contentType);
            minioClient.putObject(builder.build());
            StatObjectResponse stat = minioClient.statObject(StatObjectArgs.builder().bucket(bucket).object(object).build());
            size = stat.size();
        } catch (Exception e) {
            log.error("上传文件失败", e);
            throw new ServiceException("文件上传失败");
        }

        return createFileInfo(bucket, object, name, size);
    }

    private MinioFileCommonVo createFileInfo(String bucket, String path, String name, Long size) {
        MinioFeignClient feignClient = ApplicationContext.getBean(MinioFeignClient.class);

        MinioFileCreateRequest request = new MinioFileCreateRequest();
        request.setBucket(bucket);
        request.setPath(path);
        request.setName(name);
        request.setSize(size);

        return XResult.unwrap(() -> feignClient.create(request), "创建文件信息失败");
    }

}
