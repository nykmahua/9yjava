package com.vire.code.scenario.scenario.controller;

import com.vire.code.base.entity.vo.PageResult;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.scenario.entity.form.SetPluginAutoLoadReq;
import com.vire.code.scenario.scenario.entity.form.UploadPluginResourceReq;
import com.vire.code.scenario.scenario.entity.vo.PluginResourceListVo;
import com.vire.code.scenario.scenario.service.PluginResourceService;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/17 17:32
 */
@RestController
@RequestMapping("/pluginResource")
@Api(value = "插件管理", tags = "插件管理")
public class PluginResourceController {

    @Autowired
    private PluginResourceService pluginResourceService;

    @GetMapping("/list")
    @ApiOperation(value = "获取插件资源列表", notes = "获取插件资源列表")
    @HasPermission(permission = PermissionConstants.SERVICE_PLUGIN)
    public Result<PageResult<PluginResourceListVo>> getList(@RequestParam(required = false) String searchKey,
                                                            @RequestParam(required = false, defaultValue = "1") Integer current,
                                                            @RequestParam(required = false, defaultValue = "100") Integer size) {
        PageResult<PluginResourceListVo> result = pluginResourceService.listAll(searchKey, current, size);
        return Result.success(result);
    }

    @GetMapping("/listByIds")
    @ApiOperation(value = "使用ids获取插件资源列表", notes = "使用ids获取插件资源列表")
    public Result<List<PluginResourceListVo>> listByIds(@RequestParam String ids) {
        List<PluginResourceListVo> result = pluginResourceService.listByIds(ids);
        return Result.success(result);
    }

    @GetMapping("/enabledList")
    @ApiOperation(value = "获取默认加载的插件资源列表", notes = "获取默认加载的插件资源列表")
    public Result<List<PluginResourceListVo>> getAllEnabledList() {
        List<PluginResourceListVo> result = pluginResourceService.getAllEnabledList();
        return Result.success(result);
    }


    @PostMapping("/upload")
    @ApiOperation(value = "上传插件资源", notes = "上传插件资源")
    public Result<String> upload(@Validated UploadPluginResourceReq req) {
        pluginResourceService.uploadPluginResource(req);
        return Result.success("成功");
    }


    @PostMapping("/del")
    @ApiOperation(value = "删除插件资源", notes = "删除插件资源")
    public Result<String> del(@RequestParam String ids) {
        String[] idsArr = ids.split(",");
        List<Long> idsList;
        try {
            idsList = Arrays.stream(idsArr).map(Long::parseLong).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ServiceException("ids格式错误");
        }
        pluginResourceService.del(idsList);
        return Result.success("成功");
    }

    @GetMapping("/download")
    @ApiOperation(value = "下载", notes = "下载")
    @NoLogin
    public void download(@RequestParam String ids,
                         @RequestParam(required = false, defaultValue = "0") Integer useZip,
                         HttpServletResponse response) {
        String[] idsArr = ids.split(",");
        List<Long> idsList;
        try {
            idsList = Arrays.stream(idsArr).map(Long::parseLong).collect(Collectors.toList());
        } catch (Exception e) {
            throw new ServiceException("ids格式错误");
        }
        pluginResourceService.download(response, idsList, useZip);
    }

    @PostMapping("/setPluginAutoLoad")
    @ApiOperation(value = "设置插件自动加载", notes = "设置插件自动加载")
    public Result<String> setPluginAutoLoad(@RequestBody @Validated SetPluginAutoLoadReq req) {
        pluginResourceService.setPluginAutoLoad(req);
        return Result.success("ok");
    }


}
