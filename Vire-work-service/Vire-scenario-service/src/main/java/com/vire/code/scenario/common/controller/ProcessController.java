package com.vire.code.scenario.common.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.common.entity.form.StartProcessForm;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@Api(tags = "进程控制")
@RestController
@RequestMapping(value = "/process")
@Slf4j
public class ProcessController {

    @ApiOperation(value = "启动指定进程")
    @PostMapping("/start")
    @NoLogin
    public Result<?> startProcess(@RequestBody @Validated StartProcessForm startProcessForm) {
        try {
            Runtime.getRuntime().exec(startProcessForm.getExecPath());
            return Result.success();
        } catch (IOException e) {
            log.error("启动程序异常", e);
            throw new ServiceException("启动程序异常");
        }
    }
}

