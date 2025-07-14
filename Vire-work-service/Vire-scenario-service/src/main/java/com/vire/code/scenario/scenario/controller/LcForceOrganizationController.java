package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.service.ILcForceOrganizationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@Api(tags = "兵力编成", value = "部队编制")
@RequestMapping("/lc-force")
@Slf4j
public class LcForceOrganizationController {

    @Autowired
    private ILcForceOrganizationService lcForceOrganizationService;


    @ApiOperation(value = "实力统计表Word解析")
    @PostMapping(value = "/analysisWord")
    private Result<?> analysisWord(@RequestPart("file") MultipartFile file) {
        lcForceOrganizationService.analysisWord(file);
        return Result.success();
    }





}
