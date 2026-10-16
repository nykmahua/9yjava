package com.vire.code.scenario.plugin.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.plugin.entity.form.WebPluginUploadRequest;
import com.vire.code.scenario.plugin.entity.vo.WebPluginVO;
import com.vire.code.scenario.plugin.service.IWebPluginService;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 想定编辑网页插件管理。
 */
@RestController
@Validated
@Api(tags = "想定编辑网页插件管理", value = "想定编辑网页插件管理")
@RequestMapping("/web-plugin")
public class WebPluginController {

    @Resource
    private IWebPluginService webPluginService;

    @GetMapping
    @ApiOperation("查询网页插件列表")
    public Result<List<WebPluginVO>> list() {
        return Result.success(webPluginService.listAll());
    }

    @GetMapping("/enabled")
    @ApiOperation("查询已加载的网页插件")
    public Result<List<WebPluginVO>> listEnabled() {
        return Result.success(webPluginService.listEnabled());
    }

    @PostMapping
    @ApiOperation("上传网页插件")
    @HasPermission(permission = PermissionConstants.PLUGIN_UPLOAD)
    public Result<WebPluginVO> upload(@Valid WebPluginUploadRequest request) {
        return Result.success(webPluginService.upload(request));
    }

    @PostMapping("/{id}/enable")
    @ApiOperation("加载网页插件")
    @HasPermission(permission = PermissionConstants.PLUGIN_UPLOAD)
    public Result<?> enable(@PathVariable Long id) {
        webPluginService.enable(id);
        return Result.success();
    }

    @PutMapping("/{id}/visible/{visible}")
    @ApiOperation("修改网页插件显示状态")
    @HasPermission(permission = PermissionConstants.PLUGIN_UPLOAD)
    public Result<?> updateVisible(@PathVariable Long id, @PathVariable Integer visible) {
        webPluginService.updateVisible(id, visible);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除网页插件")
    @HasPermission(permission = PermissionConstants.PLUGIN_UPLOAD)
    public Result<?> delete(@PathVariable Long id) {
        webPluginService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}/content")
    @ApiOperation("读取网页插件内容")
    public Result<String> getContent(@PathVariable Long id) {
        return Result.success(webPluginService.getContent(id));
    }
}
