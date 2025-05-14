package com.vire.code.behavior.controller.model;

import cn.hutool.core.io.FileUtil;
import com.vire.code.behavior.entity.dto.model.MinioPath;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URL;
import java.nio.charset.Charset;

@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {

    @PostMapping("/parseMinioFile")
    public Result<?> getMinioContent(@RequestBody MinioPath minioPath) {
        try {
            URL url = new URL(minioPath.getMinioPath());
            String content = FileUtil.readString(url, Charset.defaultCharset());
            return Result.success(content);
        } catch (Exception e) {
            log.error("找不到对应的minio文件, ", e);
            throw new ServiceException("找不到对应的minio文件:{}" + e.getMessage());
        }
    }
}
