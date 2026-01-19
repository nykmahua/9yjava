package com.vire.code.scenario.plugin.controller;


import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.plugin.entity.form.market.PluginMarketAddForm;
import com.vire.code.scenario.plugin.entity.form.market.PluginMarketEditForm;
import com.vire.code.scenario.plugin.entity.form.market.PluginMarketEditVisibleForm;
import com.vire.code.scenario.plugin.entity.form.market.PluginMarketSearchForm;
import com.vire.code.scenario.plugin.entity.vo.market.PluginMarketTreeVO;
import com.vire.code.scenario.plugin.entity.vo.market.PluginMarketVO;
import com.vire.code.scenario.plugin.service.IPluginMarketService;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.minio.GetObjectArgs;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.InputStream;
import java.util.List;


/**
 * <p>
 * 插件市场表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-14 10:23:39
 */
@RestController
@Api(tags = "插件市场表服务", value = "插件市场表服务")
@RequestMapping("/plugin-market")
@Validated
public class PluginMarketController {

    @Resource
    private IPluginMarketService pluginMarketService;

    @GetMapping
    @ApiOperation(value = "插件列表")
    public Result<List<PluginMarketVO>> list(@Valid PluginMarketSearchForm pluginMarketSearchForm) {
        return Result.success(pluginMarketService.list(pluginMarketSearchForm));
    }

    @GetMapping("/tree-list")
    @ApiOperation(value = "插件列表树")
    public Result<List<PluginMarketTreeVO>> treeList(PluginMarketSearchForm pluginMarketSearchForm) {
        return Result.success(pluginMarketService.selectTreeList(pluginMarketSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "新增插件")
    public Result<?> create(@Valid @RequestBody PluginMarketAddForm pluginMarketAddForm) {
        pluginMarketService.create(pluginMarketAddForm);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改插件")
    public Result<?> update(@Valid @RequestBody PluginMarketEditForm pluginMarketEditForm) {
        pluginMarketService.update(pluginMarketEditForm);
        return Result.success();
    }

    @PutMapping("/update-visible")
    @ApiOperation(value = "修改插件显示状态")
    public Result<?> updateVisible(@Valid @RequestBody PluginMarketEditVisibleForm pluginMarketEditForm) {
        pluginMarketService.updateVisible(pluginMarketEditForm);
        return Result.success();
    }

    @PostMapping("/upload")
    @ApiOperation(value = "上传图片")
    public Result<String> upload(@RequestParam(value = "file") MultipartFile file) {
        return Result.success(pluginMarketService.upload(file));
    }

    @GetMapping("/get-image/{path}")
    @ApiOperation(value = "获取图片")
    @NoLogin
    public void getImage(@PathVariable(value = "path") String path,HttpServletResponse response) {
        pluginMarketService.getImage(path,response);
    }



}
