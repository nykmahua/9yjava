package com.vire.code.base.components;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.feign.MinioFeignClient;
import com.vire.code.base.feign.entity.form.MinioFileCopyRequest;
import com.vire.code.base.feign.entity.form.UrlQueryRequest;
import com.vire.code.base.feign.entity.para.MinioFileCreateRequest;
import com.vire.code.base.feign.entity.para.MinioFileInfoGetRequest;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import feign.Response;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/4 10:32
 */
@Configuration
public class MinioFeignClientCallback implements MinioFeignClient {

    public MinioFeignClientCallback() {
        System.out.println("---------------------MinioFeignClientCallback初始化-----------------------------------");
    }

    @Override
    public Result<MinioFileCommonVo> get(Long id) {
        throw new ServiceException("远程调用失败");
    }

    /**
     * 查询模型文件表url
     */
    @Override
    public Result<String> getFileUrl(Long fileId) {
        throw new ServiceException("远程调用失败");
    }

    /**
     * 查询模型文件表url
     */
    @Override
    public Result<Map<String, String>> getFileUrlBatch(String ids) {
        throw new ServiceException("远程调用失败");
    }

    /**
     * path获取代理url
     */
    @Override
    public Result<String> getProxyUrl(String path) {
        return Result.success("");
    }

    @Override
    public Result<MinioFileCommonVo> copy(MinioFileCopyRequest request) {
        throw new ServiceException("远程调用失败");
    }

    @Override
    public Result<MinioFileCommonVo> create(MinioFileCreateRequest request) {
        throw new ServiceException("远程调用失败");
    }

    /**
     * 上传文件
     */
    @Override
    public Result<MinioFileCommonVo> addFile(String bucket, MultipartFile file) {
        throw new ServiceException("远程调用失败");
    }


    @Override
    public Result<MinioFileCommonVo> updateFile(Long fileId, MultipartFile file) {
        throw new ServiceException("远程调用失败");
    }

    /**
     * 下载文件
     */
    @Override
    public InputStream downloadFile(Long id) {
        throw new ServiceException("远程调用失败");
    }

    @Override
    public Response downloadFileResponse(Long id) {
        throw new ServiceException("远程调用失败");
    }

    @Override
    public Response downloadBatch(String ids, String name) {
        throw new ServiceException("远程调用失败");
    }

    /**
     * 批量id查询文件信息
     */
    @Override
    public Result<JsonNode> infos(MinioFileInfoGetRequest request) {
        throw new ServiceException("远程调用失败");
    }

    @Override
    public Result<List<MinioFileCommonVo>> infos2(MinioFileInfoGetRequest request) {
        throw new ServiceException("远程调用失败");
    }

    /**
     * 批量根据id获取url
     */
    @Override
    public Result<Map<String, String>> urls(String ids) {
        return Result.success(new HashMap<>());
    }

    @Override
    public Result<Map<Long, String>> queryUrls(UrlQueryRequest request) {
        return Result.success(new HashMap<>());
    }

    @Override
    public Result<String> delete(Long id) {
        throw new ServiceException("远程调用失败");
    }

    @Override
    public Result<String> deleteByFullPath(String fullPath) {
        throw new ServiceException("远程调用失败");
    }

    @Override
    public Response getImage(String fileName, String bucket) {
        throw new ServiceException("远程调用失败");
    }

    @Override
    public Result<String> getFileTempUrl(String fileName, String bucket) {
        throw new ServiceException("远程调用失败");
    }


    @Override
    public Result<String> deleteBatch(String ids) {
        throw new ServiceException("远程调用失败");
    }
}
