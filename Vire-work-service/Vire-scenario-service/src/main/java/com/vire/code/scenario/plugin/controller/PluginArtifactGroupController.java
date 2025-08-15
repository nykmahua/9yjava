package com.vire.code.scenario.plugin.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactGroupCreateRequest;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactGroupModifyRequest;
import com.vire.code.scenario.plugin.service.IPluginArtifactGroupService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/plugin-artifact-group")
@Api(value = "插件制品分组", tags = "插件制品分组")
public class PluginArtifactGroupController {

    @Autowired
    private IPluginArtifactGroupService pluginArtifactGroupService;

    @ApiOperation(value = "创建分组")
    @PostMapping()
    public Result<Long> create(@Valid @RequestBody PluginArtifactGroupCreateRequest request) {
        long groupId = pluginArtifactGroupService.create(request);
        return Result.success(groupId);
    }

    @ApiOperation(value = "修改分组")
    @PutMapping("/{id}")
    public Result<Void> modify(@PathVariable Long id, @Valid @RequestBody PluginArtifactGroupModifyRequest request) {
        pluginArtifactGroupService.modify(id, request);
        return Result.success();
    }

    @ApiOperation(value = "删除分组")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        pluginArtifactGroupService.remove(id);
        return Result.success();
    }

}
