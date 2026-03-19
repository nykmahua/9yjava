package com.vire.code.task.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.task.entity.form.RestartDefaultWithPluginReq;
import com.vire.code.task.entity.form.ServiceInstanceControlReq;
import com.vire.code.task.entity.form.StartNewServiceWithPluginReq;
import com.vire.code.task.service.IServiceManage;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/18 9:28
 */
@RestController
@RequestMapping("/service")
@Slf4j
@Api(value = "服务管理", tags = "服务管理")
public class ServiceController {

    @Autowired
    private IServiceManage serviceManage;

    @ApiOperation(value = "服务列表")
    @PostMapping("/list")
    @HasPermission(permission = PermissionConstants.SERVICE_LIST)
    public Result<List<ServiceListVo>> list() {
        List<ServiceListVo> list = serviceManage.list();
        return Result.success(list);
    }

    @ApiOperation(value = "带插件重新启动服务启动", notes = "带插件重新启动服务启动")
    @PostMapping("/restartDefaultWithPlugin")
    @HasPermission(permission = PermissionConstants.SERVICE_RESTART)
    public Result<String> restartDefaultWithPlugin(@Validated @RequestBody RestartDefaultWithPluginReq req) {
        serviceManage.restartDefaultWithPlugin(req);
        return Result.success("成功");
    }

    @ApiOperation(value = "带插件启动新服务", notes = "带插件启动新服务")
    @PostMapping("/startNewServiceWithPlugin")
    public Result<String> startNewServiceWithPlugin(@Validated @RequestBody StartNewServiceWithPluginReq req) {
        serviceManage.startNewServiceWithPlugin(req);
        return Result.success("成功");
    }

    @ApiOperation(value = "服务控制", notes = "服务控制")
    @PostMapping("/serviceInstanceControl")
    @HasPermission(permission = PermissionConstants.SERVICE_CONTROL)
    public Result<String> serviceInstanceControl(@Validated @RequestBody ServiceInstanceControlReq req) {
        serviceManage.restartServiceInstance(req);
        return Result.success("成功");
    }

    @ApiOperation(value = "启动所有服务", notes = "启动所有服务")
    @PostMapping("/startAll")
    public Result<String> startAll() {
        serviceManage.startAll();
        return Result.success("成功");
    }

    @ApiOperation(value = "关闭所有服务", notes = "关闭所有服务")
    @PostMapping("/stopAll")
    public Result<String> stopAll() {
        serviceManage.stopAll();
        return Result.success("成功");
    }


}
