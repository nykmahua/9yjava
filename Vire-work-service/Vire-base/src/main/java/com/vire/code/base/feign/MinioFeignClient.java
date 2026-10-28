package com.vire.code.base.feign;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.InputStreamResource;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.components.ApplicationContext;
import com.vire.code.base.components.MinioFeignClientCallback;
import com.vire.code.base.config.FeignInterceptor;
import com.vire.code.base.feign.entity.form.MinioFileCopyRequest;
import com.vire.code.base.feign.entity.form.UrlQueryRequest;
import com.vire.code.base.feign.entity.para.MinioFileCreateRequest;
import com.vire.code.base.feign.entity.para.MinioFileInfoGetRequest;
import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import feign.Response;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.rmi.ServerException;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/21 10:24
 */
@FeignClient(value = "minio-service",
        fallback = MinioFeignClientCallback.class,
        configuration = FeignInterceptor.class)
public interface MinioFeignClient {

    /**
     * 查询模型文件表url
     */
    @GetMapping("/minio-file-common/info/{id}")
    Result<MinioFileCommonVo> get(@PathVariable Long id);

    /**
     * 查询模型文件表url
     */
    @GetMapping("/minio-file-common/url/{fileId}")
    Result<String> getFileUrl(@PathVariable Long fileId);

    /**
     * 查询模型文件表url
     */
    @GetMapping("/minio-file-common/urls")
    Result<Map<String, String>> getFileUrlBatch(@RequestParam String ids);


    /**
     * path获取代理url
     */
    @GetMapping("/minio-file-common/proxyUrl")
    Result<String> getProxyUrl(@RequestParam String path);

    /**
     * 复制文件
     */
    @PostMapping(value = "/minio-file-common/copy", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<MinioFileCommonVo> copy(MinioFileCopyRequest request);

    /**
     * 创建文件信息
     */
    @PostMapping(value = "/minio-file-common/create", produces = MediaType.APPLICATION_JSON_VALUE)
    Result<MinioFileCommonVo> create(MinioFileCreateRequest request);

    /**
     * 上传文件
     */
    @SneakyThrows
    default Result<MinioFileCommonVo> addFile(@RequestPart String bucket, @RequestPart(name = "file") MultipartFile file) {
        LoadBalancerClient client = ApplicationContext.getBean(LoadBalancerClient.class);
        ServiceInstance instance = client.choose("minio-service");
        if (instance == null) {
            throw new ServiceException("minio服务不可用");
        }
        HttpRequest request = HttpUtil.createPost(instance.getUri().toString() + "/minio-file-common/add");
        request.setChunkedStreamingMode(8 * 1024);
        InputStreamResource resource = new InputStreamResource(file.getInputStream(), file.getOriginalFilename());
        request.form("file", resource);
        request.form("bucket", bucket);
        try (HttpResponse response = request.execute()) {
            String body = response.body();
            return JacksonUtil.readValue(body, new TypeReference<Result<MinioFileCommonVo>>() {
            });
        }
    }

    default Result<MinioFileCommonVo> addFileWithFileName(String bucket, String customerFileName, InputStream inputStream) {
        LoadBalancerClient client = ApplicationContext.getBean(LoadBalancerClient.class);
        ServiceInstance instance = client.choose("minio-service");
        if (instance == null) {
            throw new ServiceException("minio服务不可用");
        }
        HttpRequest request = HttpUtil.createPost(instance.getUri().toString() + "/minio-file-common/addWithFileName");
        request.setChunkedStreamingMode(8 * 1024);
        InputStreamResource resource = new InputStreamResource(inputStream, customerFileName);
        request.form("bucket", bucket);
        request.form("customerFileName", customerFileName);
        request.form("file", resource);
        try (HttpResponse response = request.execute()) {
            String body = response.body();
            return JacksonUtil.readValue(body, new TypeReference<Result<MinioFileCommonVo>>() {
            });
        }
    }


    @PostMapping(value = "/minio-file-common/updateFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<MinioFileCommonVo> updateFile(@RequestParam("fileId") Long fileId, @RequestPart(name = "file") MultipartFile file);

    /**
     * 下载文件
     */
    @SneakyThrows
    default InputStream downloadFile(@PathVariable Long id) {
        Response response = this.downloadFileResponse(id);
        if (response.status() != 200) {
            throw new ServerException("下载失败");
        }
        Collection<String> collection = response.headers().get("Content-Type");
        boolean isJson = collection.stream().anyMatch(e -> e.toLowerCase().contains("json"));
        InputStream inputStream = response.body().asInputStream();
        if (isJson) {
            String s = IoUtil.readUtf8(inputStream);
            Result<JsonNode> result = JacksonUtil.readValue(s, new TypeReference<Result<JsonNode>>() {
            });
            if (result.isFail()) {
                throw new ServiceException(result.getMsg());
            } else {
                throw new ServiceException("服务未知错误");
            }
        }
        return inputStream;
    }

    @GetMapping(value = "/minio-file-common/downloadFile/{id}", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    Response downloadFileResponse(@PathVariable Long id);

    @GetMapping(value = "/minio-file-common//download-batch", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    Response downloadBatch(@RequestParam String ids, @RequestParam String name);

    /**
     * 批量id查询文件信息
     */
    @PostMapping(value = "/minio-file-common/fileInfo")
    Result<JsonNode> infos(@RequestBody MinioFileInfoGetRequest request);

    /**
     * 批量id查询文件信息
     */
    @PostMapping(value = "/minio-file-common/fileInfo")
    Result<List<MinioFileCommonVo>> infos2(@RequestBody MinioFileInfoGetRequest request);

    /**PostMapping
     * 批量根据id获取url
     */
    @Deprecated
    @GetMapping(value = "/minio-file-common/urls")
    Result<Map<String, String>> urls(@RequestParam String ids);

    /**
     * 批量根据id获取url(新)
     */
    @GetMapping(value = "/minio-file-common/query-urls")
    Result<Map<Long, String>> queryUrls(@org.springframework.web.bind.annotation.RequestBody UrlQueryRequest request);

    @PostMapping(value = "/minio-file-common/deleteBatch/{ids}")
    Result<String> deleteBatch(@PathVariable String ids);

    /**
     * 删除指定的文件
     */
    @PostMapping(value = "/minio-file-common/delete/{id}")
    Result<String> delete(@PathVariable Long id);

    /**
     * 删除指定的文件
     */
    @PostMapping(value = "/minio-file-common/deleteByFullPath")
    Result<String> deleteByFullPath(@RequestParam String fullPath);


    /**
     * 获取文件流
     *
     * @param fileName 文件名称
     * @param bucket   桶
     * @return
     */
    @GetMapping(value = "/minio-file-common/get-image")
    Response getImage(@RequestParam(value = "fileName") String fileName, @RequestParam(value = "bucket") String bucket);

    @GetMapping("/minio-file-common/file/url")
    @ApiOperation(value = "获取文件临时访问地址")
    Result<String> getFileTempUrl(@RequestParam(value = "fileName") String fileName, @RequestParam(value = "bucket") String bucket);

    /**
     * 下载文件
     */
    @SneakyThrows
    default InputStream getImageInputStream(String fileName, String bucket) {
        Response response = this.getImage(fileName, bucket);
        if (response.status() != 200) {
            throw new ServerException("获取文件失败");
        }
        return response.body().asInputStream();
    }
}
