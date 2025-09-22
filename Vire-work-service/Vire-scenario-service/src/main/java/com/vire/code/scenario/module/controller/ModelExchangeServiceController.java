package com.vire.code.scenario.module.controller;

import com.vire.code.scenario.module.service.IModelExchangeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@Api(tags = "模型管理（新）-模型导入导出", value = "模型管理（新）-模型导入导出")
@RequestMapping("/model-exchange")
public class ModelExchangeServiceController {

    @Autowired
    private IModelExchangeService modelExchangeService;

    @ApiOperation("导出所有")
    @PostMapping()
    public void exportAll(HttpServletResponse response) throws IOException {
        ServletOutputStream out = response.getOutputStream();
        String name = "ModelLibrary-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".zip";
        response.setHeader("Content-Disposition", "attachment; filename=" + name);
        response.setHeader("Content-Type", "application/octet-stream");
        modelExchangeService.exportAll(out);
    }

}
