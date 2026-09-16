package com.vire.code.scenario.common.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.common.service.IGlobalConfigService;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "故障特情显隐配置接口")
@RestController
@RequestMapping("/malfunction-visibility")
public class MalfunctionVisibilityController {

    private static final String CONFIG_KEY = "visibility";
    private static final String CONFIG_TYPE = "malfunction";

    @Autowired
    private IGlobalConfigService globalConfigService;

    @ApiOperation("保存故障特情显隐配置")
    @PostMapping
    @HasPermission(permission = PermissionConstants.GLOBAL_CONFIG_ADD)
    public Result<Void> save(@RequestBody JsonNode config) {
        globalConfigService.setConfig(CONFIG_KEY, CONFIG_TYPE, config.toString());
        return Result.success();
    }

    @ApiOperation("查询故障特情显隐配置")
    @NoLogin
    @GetMapping
    public Result<JsonNode> get() {
        String config = globalConfigService.getConfig(CONFIG_KEY, CONFIG_TYPE);
        return Result.success(config == null ? null : JsonObjectUtil.readTree(config));
    }
}
