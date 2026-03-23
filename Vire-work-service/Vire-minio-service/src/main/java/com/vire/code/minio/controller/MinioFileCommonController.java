package com.vire.code.minio.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64Decoder;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.minio.entity.form.MinioFileCopyRequest;
import com.vire.code.minio.entity.form.MinioFileCreateRequest;
import com.vire.code.minio.entity.form.MinioFileInfoGetRequest;
import com.vire.code.minio.entity.form.UrlQueryRequest;
import com.vire.code.minio.entity.model.MinioFileCommon;
import com.vire.code.minio.entity.vo.MinioFileCommonVo;
import com.vire.code.minio.service.IMinioFileCommonService;
import com.vire.code.utils.StringUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 15:03
 */
@RestController
@RequestMapping("/minio-file-common")
@Api(value = "通用文件服务", tags = "通用文件服务")
@Slf4j
public class MinioFileCommonController {
    @Autowired
    private IMinioFileCommonService fileCommonService;

    /**
     * 指定文件夹添加文件
     */
    @ApiOperation(value = "添加文件")
    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<MinioFileCommonVo> add(@RequestParam String bucket,
                                         @RequestPart(name = "file") MultipartFile file) {
        MinioFileCommonVo fileCommonVo = fileCommonService.add(bucket, null, file);
        return Result.success(fileCommonVo);
    }

    /**
     * 创建文件记录(不上传文件，仅创建文件记录)
     */
    @ApiOperation(value = "创建文件记录")
    @PostMapping(value = "/create", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Result<MinioFileCommonVo> create(@RequestBody MinioFileCreateRequest request) {
        String bucket = request.getBucket();
        String path = request.getPath();
        String name = request.getName();
        long size = request.getSize();

        MinioFileCommonVo fileCommonVo = fileCommonService.create(bucket, path, name, size);

        return Result.success(fileCommonVo);
    }

    @ApiOperation(value = "复制文件")
    @PostMapping(value = "/copy", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Result<MinioFileCommonVo> copy(@RequestBody MinioFileCopyRequest request) {
        MinioFileCommonVo copiedFile = fileCommonService.copy(request.getFileId(), request.getBucket(), request.getFileName());
        return Result.success(copiedFile);
    }

    @ApiOperation(value = "添加文件自定义名称")
    @PostMapping(value = "/addWithFileName", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<MinioFileCommonVo> add(@RequestParam String bucket,
                                         @RequestParam("customerFileName") String customerFileName,
                                         @RequestPart(name = "file") MultipartFile file) {
        MinioFileCommonVo fileCommonVo = fileCommonService.add(bucket, customerFileName, file);
        return Result.success(fileCommonVo);
    }

    @ApiOperation(value = "上传文件流")
    @PostMapping(value = "/addWithInputStream", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public Result<MinioFileCommonVo> addWithInputStream(@RequestHeader("bucket") String bucket,
                                                        @RequestHeader("customerFileName") String customerFileName,
                                                        @RequestHeader("fileSize") String fileSize,
                                                        @RequestHeader("contentType") String contentType,
                                                        HttpServletRequest request) {
        try {
            MinioFileCommonVo fileCommonVo = fileCommonService.addWithInputStream(Base64Decoder.decodeStr(bucket),
                    Base64Decoder.decodeStr(customerFileName), Long.parseLong(Base64Decoder.decodeStr(fileSize)), Base64Decoder.decodeStr(contentType),
                    request.getInputStream());
            return Result.success(fileCommonVo);
        } catch (IOException e) {
            log.error("文件上传异常", e);
            throw new ServiceException("文件上传异常" + e.getMessage());
        }
    }

    @ApiOperation(value = "更新文件")
    @PostMapping(value = "/updateFile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<MinioFileCommonVo> updateFile(@RequestParam("fileId") Long fileId, @RequestPart(name = "file") MultipartFile file) {
        MinioFileCommonVo fileCommonVo = fileCommonService.updateFile(fileId, file);
        return Result.success(fileCommonVo);
    }


    /**
     * 根据id查询文件信息
     */
    @ApiOperation(value = "通过id下载文件")
    @GetMapping(value = "/downloadFile/{id}")
    public void downloadFile(@PathVariable Long id, HttpServletRequest request, HttpServletResponse response) throws IOException {
        MinioFileCommon minioFileCommon = fileCommonService.getById(id);
        if (minioFileCommon == null) {
            throw new ServiceException("文件不存在");
        }
        String[] split = minioFileCommon.getFullPath().split("/");
        String fileName = StringUtils.isNotEmpty(minioFileCommon.getOriginalName())
                ? minioFileCommon.getOriginalName()
                : split[split.length - 1];
        fileCommonService.downloadFile(minioFileCommon.getBucketName(), minioFileCommon.getMinioPath(), fileName, request, response);
    }

    /**
     * 根据id查询文件信息
     */
    @ApiOperation(value = "通过多个id下载文件压缩包")
    @GetMapping(value = "/downloadZipFile")
    public void downloadZipFile(@RequestParam String ids, HttpServletRequest request, HttpServletResponse response) throws IOException {
        String[] idsArr = ids.split(",");
        List<Long> idsList;
        try {
            idsList = Arrays.stream(idsArr).map(Long::parseLong).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ServiceException("ids格式错误");
        }

        fileCommonService.downloadZipFileByIds(idsList, request, response);
    }

    /**
     * 批量下载文件
     */
    @ApiOperation(value = "批量下载文件")
    @GetMapping(value = "/download-batch")
    public void downloadBatch(@RequestParam String ids, @RequestParam String name, HttpServletResponse response) throws IOException {
        String[] idsArr = ids.split(",");
        List<Long> idsList;
        try {
            idsList = Arrays.stream(idsArr).map(Long::parseLong).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ServiceException("ids格式错误");
        }
        fileCommonService.downloadBatch(idsList, name, response);
    }

    /**
     * 根据id查询文件信息
     */
    @ApiOperation(value = "查询文件信息")
    @GetMapping(value = "/info/{id}")
    public Result<MinioFileCommonVo> info(@PathVariable Long id) {
        MinioFileCommon minioFileCommon = fileCommonService.getById(id);
        MinioFileCommonVo fileCommonVo = BeanUtil.copyProperties(minioFileCommon, MinioFileCommonVo.class);
        return Result.success(fileCommonVo);
    }

    /**
     * 根据id批量查询文件信息(废弃)
     */
    @Deprecated
    @ApiOperation(value = "查询文件信息")
    @GetMapping(value = "/infos")
    public Result<List<MinioFileCommonVo>> infos(@RequestParam String ids) {
        List<String> fileIdStrList = Arrays.stream(ids.split(",")).collect(Collectors.toList());
        if (fileIdStrList.isEmpty()) {
            Result.success(new ArrayList<>());
        }

        List<Long> fileIdList = new ArrayList<>();
        for (String fileIdStr : fileIdStrList) {
            fileIdList.add(Long.parseLong(fileIdStr));
        }

        List<MinioFileCommonVo> commonVos = getFileInfo(fileIdList);
        return Result.success(commonVos);
    }

    /**
     * 根据id批量查询文件信息
     */
    @ApiOperation(value = "查询文件信息")
    @PostMapping(value = "/fileInfo")
    public Result<List<MinioFileCommonVo>> getFileInfo(@RequestBody MinioFileInfoGetRequest request) {
        List<Long> ids = request.getIds();
        List<MinioFileCommonVo> commonVos = getFileInfo(ids);
        return Result.success(commonVos);
    }

    private List<MinioFileCommonVo> getFileInfo(List<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return new ArrayList<>();
        }

        List<MinioFileCommon> fileInfoList = fileCommonService.listByIds(ids);
        List<MinioFileCommonVo> fileInfoVoList = BeanUtil.copyToList(fileInfoList, MinioFileCommonVo.class);
        for (MinioFileCommonVo fileInfoVo : fileInfoVoList) {
            String url = fileCommonService.getProxyUrl(fileInfoVo.getFullPath());
            fileInfoVo.setFileUrl(url);
        }

        return fileInfoVoList;
    }


    /**
     * 根据id获取url
     */
    @ApiOperation(value = "id查询文件url")
    @GetMapping(value = "/url/{id}")
    public Result<String> url(@PathVariable Long id) {
        String url = fileCommonService.getUrl(id);
        return Result.success(url);
    }


    /**
     * 批量根据id获取url
     */
    @Deprecated
    @ApiOperation(value = "ids批量查询文件url")
    @GetMapping(value = "/urls")
    public Result<Map<String, String>> urls(@RequestParam String ids) {
        String[] split = ids.split(",");
        List<String> collect = Arrays.stream(split).collect(Collectors.toList());
        Map<String, String> map = fileCommonService.list(
                Wrappers.<MinioFileCommon>lambdaQuery()
                        .in(MinioFileCommon::getId, collect)
                        .select(MinioFileCommon::getId, MinioFileCommon::getFullPath)
        ).stream().collect(Collectors.toMap(
                f -> f.getId().toString(),
                f -> fileCommonService.getProxyUrl(f.getFullPath())));
        return Result.success(map);
    }

    /**
     * 批量根据id获取url(new)
     */
    @ApiOperation(value = "ids批量查询文件url")
    @PostMapping(value = "/query-urls")
    public Result<Map<Long, String>> queryUrls(@RequestBody UrlQueryRequest request) {
        return Result.success(fileCommonService.getUrls(request.getFileIds()));
    }


    /**
     * 根据路径查询文件url
     */
    @ApiOperation(value = "查询文件代理url")
    @GetMapping(value = "/proxyUrl")
    public Result<String> proxyUrl(@RequestParam String path) {
        String proxyUrl = fileCommonService.getProxyUrl(path);
        return Result.success(proxyUrl);
    }


    @ApiOperation(value = "删除文件")
    @PostMapping(value = "/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        fileCommonService.delete(id);
        return Result.success("删除成功");
    }

    @ApiOperation(value = "批量删除文件")
    @PostMapping(value = "/deleteBatch/{ids}")
    public Result<String> deleteBatch(@PathVariable String ids) {
        fileCommonService.deleteBatch(ids);
        return Result.success("删除成功");
    }


    @ApiOperation(value = "通过全路径删除文件")
    @PostMapping(value = "/deleteByFullPath")
    public Result<String> deleteByFullPath(@RequestParam String fullPath) {
        fileCommonService.deleteByFullPath(fullPath);
        return Result.success("删除成功");
    }

    @ApiOperation(value = "通过全路径删除文件")
    @GetMapping(value = "/get-image")
    public void getImageInputStream(@RequestParam(value = "fileName") String fileName, @RequestParam(value = "bucket") String bucket, HttpServletResponse response) {
        fileCommonService.getImageInputStream(fileName, bucket, response);
    }

    @GetMapping("/file/url")
    @ApiOperation(value = "获取文件临时访问地址")
    public Result<String> getFileTempUrl(@RequestParam(value = "fileName") String fileName, @RequestParam(value = "bucket") String bucket) {
        return Result.success(fileCommonService.getFileTempUrl(fileName, bucket));
    }

}
