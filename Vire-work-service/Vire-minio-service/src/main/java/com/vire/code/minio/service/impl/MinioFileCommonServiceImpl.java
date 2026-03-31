package com.vire.code.minio.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ZipUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.io.ByteStreams;
import com.vire.code.base.timelog.TimeLog;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.config.MinioConfig;
import com.vire.code.exception.ServiceException;
import com.vire.code.minio.config.MinioParamConfig;
import com.vire.code.minio.entity.model.MinioFileCommon;
import com.vire.code.minio.entity.vo.MinioFileCommonVo;
import com.vire.code.minio.mapper.MinioFileCommonMapper;
import com.vire.code.minio.service.IMinioFileCommonService;
import com.vire.code.utils.BaseUtils;
import com.vire.code.utils.MinioUtils;
import com.vire.code.utils.RegexUtils;
import com.vire.code.utils.StringUtils;
import io.minio.*;
import io.minio.errors.InvalidResponseException;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Headers;
import org.apache.catalina.connector.ClientAbortException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.archivers.zip.ZipArchiveEntry;
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.channels.WritableByteChannel;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.zip.Deflater;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 15:05
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class MinioFileCommonServiceImpl extends ServiceImpl<MinioFileCommonMapper, MinioFileCommon> implements IMinioFileCommonService {

    private static final Logger logger = LoggerFactory.getLogger(MinioFileCommonServiceImpl.class);

    public static MinioClient minioClient = MinioConfig.minioClient();

    private final Map<String, Boolean> BUCKET_MAP = new ConcurrentHashMap<>();

    @Override
    public MinioFileCommonVo add(String bucket, String customerFileName, MultipartFile file) {        //校验参数
        if (Objects.isNull(file)) {
            throw new ServiceException("上传的文件无效");
        }
        BaseUtils.checkNotNull(bucket, "桶名称为空");

        String targetFileName = file.getOriginalFilename();
        if (StringUtils.isNotBlank(customerFileName)) {
            targetFileName = customerFileName;
        }

        String suffix = FileUtil.getSuffix(file.getOriginalFilename());
        String realFileName = StringUtils.getUUID() + "." + suffix;

        RegexUtils.checkMinioBucketName(bucket);
        boolean exists = MinioUtils.bucketExists(bucket);
        if (!exists) {
            synchronized (this) {
                MinioUtils.createBucket(bucket);
            }
        }
        try {
            PutObjectArgs.Builder builder = PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(realFileName)
                    .stream(file.getInputStream(), file.getSize(), 5242880L)
                    .contentType(file.getContentType());
            minioClient.putObject(builder.build());
        } catch (Exception var5) {
            logger.error("", var5);
            BaseUtils.throwException("上传文件失败:{}", var5.getMessage());
        }

        MinioFileCommon fileCommon = new MinioFileCommon();
        fileCommon.setExtension(suffix);
        fileCommon.setSize(file.getSize());
        fileCommon.setBucketName(bucket);
        fileCommon.setMinioPath(realFileName);
        fileCommon.setOriginalName(targetFileName);
        String fullPath = bucket + "/" + realFileName;
        fileCommon.setFullPath(fullPath);
        save(fileCommon);

        return BeanUtil.copyProperties(fileCommon, MinioFileCommonVo.class);
    }

    @Override
    public MinioFileCommonVo create(String bucket, String path, String name, long size) {
        if (StringUtils.isBlank(bucket)) {
            throw new ServiceException("bucket 不可为空");
        }
        if (StringUtils.isBlank(path)) {
            throw new ServiceException("path 不可为空");
        }
        if (StringUtils.isBlank(name)) {
            throw new ServiceException("fileName 不可为空");
        }

        RegexUtils.checkMinioBucketName(bucket);
        synchronized (this) {
            if (!BUCKET_MAP.getOrDefault(bucket, false)) {
                if (!MinioUtils.bucketExists(bucket)) {
                    MinioUtils.createBucket(bucket);
                    BUCKET_MAP.put(bucket, true);
                }
            }
        }

        String suffix = FileUtil.getSuffix(name);
        String fullPath = bucket + "/" + path;

        MinioFileCommon fileCommon = new MinioFileCommon();
        fileCommon.setExtension(suffix);
        fileCommon.setSize(size);
        fileCommon.setBucketName(bucket);
        fileCommon.setMinioPath(path);
        fileCommon.setOriginalName(name);
        fileCommon.setFullPath(fullPath);
        save(fileCommon);

        return BeanUtil.copyProperties(fileCommon, MinioFileCommonVo.class);
    }

    @Override
    public MinioFileCommonVo copy(long id, String bucket, String fileName) {
        MinioFileCommon originalFile = baseMapper.selectById(id);
        if (Objects.isNull(originalFile)) {
            throw new ServiceException("拷贝文件失败，源文件不存在");
        }

        ensureBucketExists(bucket);

        String suffix = originalFile.getExtension();
        String realFileName = StringUtils.getUUID() + "." + suffix;

        CopyObjectArgs args = CopyObjectArgs.builder().
                source(CopySource.builder().bucket(originalFile.getBucketName()).object(originalFile.getMinioPath()).build()).
                bucket(bucket).object(realFileName).build();
        try {
            minioClient.copyObject(args);
        } catch (Exception e) {
            log.error("拷贝文件失败", e);
            throw new ServiceException("拷贝文件失败，minio调用失败");
        }

        MinioFileCommon fileCommon = new MinioFileCommon();
        fileCommon.setExtension(originalFile.getExtension());
        fileCommon.setSize(originalFile.getSize());
        fileCommon.setBucketName(bucket);
        fileCommon.setMinioPath(realFileName);
        fileCommon.setOriginalName(fileName);
        String fullPath = bucket + "/" + realFileName;
        fileCommon.setFullPath(fullPath);
        save(fileCommon);

        return BeanUtil.copyProperties(fileCommon, MinioFileCommonVo.class);
    }

    private void ensureBucketExists(String bucket) {
        RegexUtils.checkMinioBucketName(bucket);
        boolean exists = MinioUtils.bucketExists(bucket);
        if (!exists) {
            synchronized (this) {
                MinioUtils.createBucket(bucket);
            }
        }
    }

    @Override
    public MinioFileCommonVo addWithInputStream(String bucket,
                                                String customerFileName, long fileSize, String contentType,
                                                InputStream inputStream) {        //校验参数
        BaseUtils.checkNotNull(bucket, "桶名称为空");
        String targetFileName = customerFileName;
        String suffix = FileUtil.getSuffix(customerFileName);
        String realFileName = StringUtils.getUUID() + "." + suffix;

        RegexUtils.checkMinioBucketName(bucket);
        boolean exists = MinioUtils.bucketExists(bucket);
        if (!exists) {
            synchronized (this) {
                MinioUtils.createBucket(bucket);
            }
        }
        try {
            PutObjectArgs.Builder builder = PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(realFileName)
                    .stream(inputStream, fileSize, 5242880L)
                    .contentType(contentType);
            minioClient.putObject(builder.build());
        } catch (Exception var5) {
            logger.error("", var5);
            BaseUtils.throwException("上传文件失败:{}", var5.getMessage());
        }

        MinioFileCommon fileCommon = new MinioFileCommon();
        fileCommon.setExtension(suffix);
        fileCommon.setSize(fileSize);
        fileCommon.setBucketName(bucket);
        fileCommon.setMinioPath(realFileName);
        fileCommon.setOriginalName(targetFileName);
        String fullPath = bucket + "/" + realFileName;
        fileCommon.setFullPath(fullPath);
        save(fileCommon);

        return BeanUtil.copyProperties(fileCommon, MinioFileCommonVo.class);
    }

    @Override
    public MinioFileCommonVo updateFile(Long fileId, MultipartFile file) {
        MinioFileCommon oldFile = getById(fileId);
        if (Objects.isNull(oldFile)) {
            throw new ServiceException("未找到对应的文件记录");
        }
        MinioUtils.uploadFile(file, oldFile.getBucketName(), oldFile.getMinioPath());
        //更新文件记录
        MinioFileCommon newFile = new MinioFileCommon();
        newFile.setId(oldFile.getId());
        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isNotBlank(originalFilename)) {
            newFile.setOriginalName(originalFilename);
        }
        newFile.setSize(file.getSize());
        updateById(oldFile);
        MinioFileCommonVo vo = BeanUtil.copyProperties(oldFile, MinioFileCommonVo.class);
        BeanUtil.copyProperties(newFile, vo, CopyOptions.create().ignoreNullValue());
        return vo;
    }

    @Override
    public void delete(Long id) {
        MinioFileCommon fileCommon = getById(id);
        MinioUtils.deleteObject(fileCommon.getBucketName(), fileCommon.getMinioPath());
        removeById(id);
    }

    @Override
    public void deleteBatch(String ids) {
        String[] idStr = ids.split(",");
        if (ids.length() > 0) {
            for (String id : idStr) {
                Long idL = Long.parseLong(id);
                MinioFileCommon fileCommon = getById(idL);
                MinioUtils.deleteObject(fileCommon.getBucketName(), fileCommon.getMinioPath());
                removeById(idL);
            }
        }
    }

    @Override
    public void deleteByFullPath(String fullPath) {
        List<MinioFileCommon> list = lambdaQuery()
                .eq(MinioFileCommon::getFullPath, fullPath)
                .list();
        for (MinioFileCommon fileCommon : list) {
            MinioUtils.deleteObject(fileCommon.getBucketName(), fileCommon.getMinioPath());
            removeById(fileCommon.getId());
        }
    }

    @Override
    public String getUrl(Long id) {
        MinioFileCommon fileCommon = getById(id);
        BaseUtils.checkNotNull(fileCommon, "文件不存在");
        return getProxyUrl(fileCommon.getFullPath());
    }

    @Override
    public Map<Long, String> getUrls(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        return baseMapper.selectList(Wrappers.<MinioFileCommon>lambdaQuery()
                        .in(MinioFileCommon::getId, ids)
                        .select(MinioFileCommon::getId, MinioFileCommon::getFullPath)
                )
                .stream()
                .collect(Collectors.toMap(MinioFileCommon::getId, f -> getProxyUrl(f.getFullPath())));
    }

    @Override
    public String getProxyUrl(String path) {
        String url;
        // 开启nginx代理时，直接拼接代理地址，否则拼接对外地址（都需要设置bucket可读）
        boolean startsWith = path.startsWith("/");
        String splitStr = startsWith ? "" : "/";
        if (MinioParamConfig.proxyEnable) {
            url = MinioParamConfig.proxyAddress + splitStr + path;
        } else {
            url = MinioParamConfig.realmAddress + splitStr + path;
        }
        return url;
    }

    /**
     * @param bucketName  minio bucket名称
     * @param filePath    minio 文件路径
     * @param newFileName
     * @param request
     * @param response
     * @throws IOException
     */
    @Override
    public void downloadFile(String bucketName, String filePath, String newFileName, HttpServletRequest request, HttpServletResponse response) throws IOException {
        BaseUtils.checkNotNull(filePath, "文件路径不能为空");
        BaseUtils.checkNotNull(bucketName, "bucket不能为空");
        BaseUtils.checkNotNull(newFileName, "文件名称不能为空");
        RegexUtils.checkMinioBucketName(bucketName);
        String fileNameEncode = URLEncoder.encode(newFileName, "utf-8");
        HashMap<String, String> headersMap = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            if (name.equalsIgnoreCase("if-modified-since")
                    || name.equalsIgnoreCase("if-none-match")) {
                String value = request.getHeader(name);
                headersMap.put(name, value);
            }
        }
        try (GetObjectResponse is = minioClient.getObject(GetObjectArgs.builder().extraHeaders(headersMap).bucket(bucketName).object(filePath).build());
             ServletOutputStream os = response.getOutputStream()) {
            Headers headers = is.headers();
            for (int i = 0; i < headers.size(); i++) {
                response.setHeader(headers.name(i), headers.value(i));
            }
            response.setHeader("Content-Type", MediaType.APPLICATION_OCTET_STREAM_VALUE);
            response.setHeader("Content-Disposition", "attachment;filename=" + fileNameEncode);
            ByteStreams.copy(is, os);
            os.flush();
        } catch (InvalidResponseException e) {
            if (e.getMessage().contains("Response code: 304")) {
                response.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
            } else {
                logger.error("下载文件异常", e);
                BaseUtils.throwException("下载失败:{}", e.getMessage());
            }
        } catch (Exception e) {
            logger.error("下载文件异常", e);
            BaseUtils.throwException("下载失败:{}", e.getMessage());
        }
    }

    @Override
    public void downloadZipFileByIds(List<Long> ids, HttpServletRequest request, HttpServletResponse response) throws IOException {
        CommonUtil.setHeaderFileName(response, "batch_" + DateUtil.now() + ".zip");
        ServletOutputStream outputStream = response.getOutputStream();
        ArrayList<String> names = new ArrayList<>();
        ArrayList<InputStream> inputStreams = new ArrayList<>();
        for (Long id : ids) {
            MinioFileCommon file = getById(id);
            if (file == null) {
                continue;
            }
            String bucketName = file.getBucketName();
            String minioPath = file.getMinioPath();
            try {
                GetObjectResponse inputStream = minioClient.getObject(GetObjectArgs.builder().bucket(bucketName).object(minioPath).build());
                if (!names.contains(file.getOriginalName())) {
                    names.add(file.getOriginalName());
                } else {
                    String originalName = file.getOriginalName();
                    String prefix = FileUtil.getPrefix(originalName);
                    String newName = prefix + "_" + UUID.fastUUID().toString(true) + "." + FileUtil.getSuffix(originalName);
                    names.add(newName);
                }
                inputStreams.add(inputStream);
            } catch (Exception e) {
                logger.error("下载文件异常", e);
                BaseUtils.throwException("下载失败:{}", e.getMessage());
            }
        }
        ZipUtil.zip(outputStream, names.toArray(new String[ids.size()]), inputStreams.toArray(new InputStream[ids.size()]));

    }

    @TimeLog
    @Override
    public void downloadBatch(List<Long> ids, String name, HttpServletResponse response) throws IOException {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        ServletOutputStream os = response.getOutputStream();
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name, "UTF-8"));
        response.setContentType("application/zip");
        response.setHeader("Transfer-Encoding", "chunked");

        List<MinioFileCommon> minioFiles = baseMapper.selectBatchIds(ids);
        try (ZipArchiveOutputStream zos = new ZipArchiveOutputStream(os)) {
            zos.setLevel(Deflater.NO_COMPRESSION);
            for (MinioFileCommon minioFile : minioFiles) {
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
                log.info("文件[{}]下载取消", StringUtils.join(ids));
            } else {
                log.error("文件[{}]下载失败", StringUtils.join(ids), e);
                throw new ServiceException("文件下载失败");
            }
        }
    }

    @Override
    public void getImageInputStream(String fileName, String bucket, HttpServletResponse response) {
        try (InputStream inputStream = minioClient.getObject(GetObjectArgs.builder().bucket(bucket).object(fileName).build())) {
            byte[] buffer = new byte[4096];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                response.getOutputStream().write(buffer, 0, len);
            }
        } catch (Exception e) {
            throw new ServiceException("文件不存在");
        }
    }

    @Override
    public String getFileTempUrl(String fileName, String bucket) {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(bucket)
                            .object(fileName)
                            .method(Method.GET)
                            .expiry(3600).build()
            );
        } catch (Exception e) {
            throw new ServiceException("获取文件路径失败");
        }
    }

}
