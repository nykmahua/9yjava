package com.vire.code.scenario.module.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.service.IModelExchangeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@Api(tags = "模型管理（新）-模型导入导出", value = "模型管理（新）-模型导入导出")
@RequestMapping("/model-exchange")
public class ModelExchangeServiceController {

    @Autowired
    private IModelExchangeService modelExchangeService;

    @ApiOperation("导出所有")
    @PostMapping("/export-all")
    public void exportAll(HttpServletResponse response) throws IOException {
        ServletOutputStream out = response.getOutputStream();
        String name = "ModelLibrary-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".zip";
        response.setHeader("Content-Disposition", "attachment; filename=" + name);
        response.setHeader("Content-Type", "application/octet-stream");
        modelExchangeService.exportAll(out);
    }

    @ApiOperation("导入所有")
    @PostMapping("/import-all")
    public Result<?> importAll(@RequestPart(value = "file") MultipartFile file) throws IOException {
        InputStream is = file.getInputStream();
        modelExchangeService.importAll(is);
        return Result.success();
    }

}
