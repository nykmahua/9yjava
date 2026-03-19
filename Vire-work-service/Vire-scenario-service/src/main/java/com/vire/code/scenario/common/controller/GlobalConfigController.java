package com.vire.code.scenario.common.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.common.entity.form.GlobalConfigSetRequest;
import com.vire.code.scenario.common.service.IGlobalConfigService;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Api(tags = "全局配置接口")
@RestController
@RequestMapping("/global-config")
public class GlobalConfigController {

    @Autowired
    private IGlobalConfigService globalConfigService;

    @ApiOperation("设置配置")
    @PostMapping
    @HasPermission(permission = PermissionConstants.GLOBAL_CONFIG_ADD)
    public Result<Void> setConfig(@RequestBody @Validated GlobalConfigSetRequest request) {
        globalConfigService.setConfig(request.getKey(), request.getType(), request.getConfig());
        return Result.success();
    }

    @ApiOperation("获取配置")
    @NoLogin
    @GetMapping
    @HasPermission(permission = PermissionConstants.GLOBAL_CONFIG)
    public Result<String> getConfig(@ApiParam(name = "key", value = "配置项", required = true)
                                    @RequestParam("key") String key,
                                    @ApiParam(name = "type", value = "配置类型", required = true)
                                    @RequestParam("type") String type) {
        String config = globalConfigService.getConfig(key, type);
        return Result.success(config);
    }

}
