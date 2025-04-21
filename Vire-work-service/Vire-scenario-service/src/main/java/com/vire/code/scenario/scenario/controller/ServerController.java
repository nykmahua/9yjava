package com.vire.code.scenario.scenario.controller;

import com.vire.code.base.config.GlobalConst;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.StartWithPluginReq;
import com.vire.code.scenario.scenario.entity.vo.EditorServerInstanceVo;
import com.vire.code.scenario.scenario.service.IEditorServerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/17 12:03
 */
@RestController
@Api(tags = "服务管理", value = "服务管理")
@RequestMapping("/editorServer")
public class ServerController {

    @Autowired
    private IEditorServerService editorServerService;

    @ApiOperation(value = "带插件启动", notes = "带插件启动")
    @PostMapping("/startWithPlugin")
    public Result<EditorServerInstanceVo> startWithPlugin(@Validated @RequestBody StartWithPluginReq req, HttpServletResponse response) {
        EditorServerInstanceVo editorServerInstanceVo = editorServerService.startWithPlugin(req);
        response.setHeader(GlobalConst.ROUTE_RANDOM_ID, editorServerInstanceVo.getInstanceId());
        return Result.success(editorServerInstanceVo);
    }

    @ApiOperation(value = "停止运行默认编辑器进程", notes = "停止运行默认编辑器进程")
    @PostMapping("/stopDefaultEditorProcess")
    public Result<String> stopDefaultEditorProcess() {
        editorServerService.stopDefaultEditorProcess();
        return Result.success("ok");
    }

    @ApiOperation(value = "重启启动默认编辑器进程", notes = "重启启动默认编辑器进程")
    @PostMapping("/restartDefaultEditorProcess")
    public Result<String> restartDefaultEditorProcess() {
        editorServerService.restartDefaultEditorProcess();
        return Result.success("ok");
    }

    @ApiOperation(value = "查询想定编辑的所有服务子进程状态", notes = "查询想定编辑的所有服务子进程状态")
    @PostMapping("/listEditors")
    public Result<List<EditorServerInstanceVo>> listEditors() {
        List<EditorServerInstanceVo> editorServerInstanceVo = editorServerService.listEditors();
        return Result.success(editorServerInstanceVo);
    }

    @ApiOperation(value = "查询自己的子进程状态", notes = "查询自己的子进程状态")
    @PostMapping("/listSelfEditors")
    public Result<List<EditorServerInstanceVo>> listSelfEditors() {
        List<EditorServerInstanceVo> editorServerInstanceVo = editorServerService.listSelfEditors();
        return Result.success(editorServerInstanceVo);
    }

    @ApiOperation(value = "查询自己的子进程状态(ServiceInstance返回)", notes = "以SpringCloud ServiceInstance返回结果")
    @PostMapping("/listSelfEditorsWithInstance")
    public Result<List<ServiceInstance>> listSelfEditorsWithInstance() {
        List<ServiceInstance> instanceList = editorServerService.listSelfEditorsWithInstance();
        return Result.success(instanceList);
    }


}
