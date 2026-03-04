package com.vire.code.minio.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.minio.entity.model.MinioFileCommon;
import com.vire.code.minio.entity.vo.MinioFileCommonVo;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 15:04
 */
public interface IMinioFileCommonService extends IService<MinioFileCommon> {


    /**
     * 上传文件到minio管理表
     *
     * @param bucket 存储桶
     * @param file   文件
     */
    MinioFileCommonVo add(String bucket, String customerFileName, MultipartFile file);

    MinioFileCommonVo create(String bucket, String path, String name, long size);

    MinioFileCommonVo copy(long id, String bucket, String fileName);

    MinioFileCommonVo addWithInputStream(String bucket,
                                         String customerFileName, long fileSize, String contentType,
                                         InputStream inputStream);

    MinioFileCommonVo updateFile(Long fileId, MultipartFile file);


    /**
     * 删除文件
     *
     * @param id 文件id
     */
    void delete(Long id);

    void deleteBatch(String ids);

    void deleteByFullPath(String fullPath);

    String getUrl(Long id);

    Map<Long, String> getUrls(List<Long> ids);

    String getProxyUrl(String path);

    /**
     * 下载文件
     */
    void downloadFile(String bucketName, String filePath, String newFileName, HttpServletRequest request, HttpServletResponse response) throws IOException;

    void downloadZipFileByIds(List<Long> ids, HttpServletRequest request, HttpServletResponse response) throws IOException;

    void downloadBatch(List<Long> ids, String name, HttpServletResponse response) throws IOException;

    /**
     * 根据 URL 获取图片
     *
     * @param fileName 文件名称
     * @param bucket   桶
     */
    void getImageInputStream(String fileName, String bucket, HttpServletResponse response);

    /**
     * 获取文件临时访问地址
     *
     * @param fileName 文件名称
     * @param bucket   桶
     * @return 文件临时访问地址
     */
    String getFileTempUrl(String fileName, String bucket);
}
