package com.vire.code.scenario.common.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.service.IResourceLayerExchangeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@Api(tags = "资源图层导入导出接口", value = "资源图层导入导出接口")
@RequestMapping("/resource-layer-exchange")
public class ResourceLayerExchangeController {

    @Resource
    private IResourceLayerExchangeService resourceLayerExchangeService;

    @ApiOperation("资源图层导出接口")
    @PostMapping("/export")
    public void exportLayers(HttpServletResponse response) throws IOException {
        ServletOutputStream out = response.getOutputStream();
        String name = "ResourceLayer-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".zip";
        response.setHeader("Content-Disposition", "attachment; filename=" + name);
        response.setHeader("Content-Type", "application/octet-stream");
        resourceLayerExchangeService.exportLayers(out);
    }

    @ApiOperation("资源图层导入接口")
    @PostMapping("/import")
    public Result<Void> importLayers(@RequestPart("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ServiceException("文件不存在");
        } else if (!StringUtils.endsWith(file.getOriginalFilename(), ".zip")) {
            throw new ServiceException("仅支持zip格式");
        }

        Path dir = Files.createTempFile("resource-layer", "zip");
        file.transferTo(dir.toFile());
        resourceLayerExchangeService.importLayers(dir.toFile());
        if (dir.toFile().exists()) {
            FileUtils.deleteQuietly(dir.toFile());
        }
        return Result.success();
    }


}
