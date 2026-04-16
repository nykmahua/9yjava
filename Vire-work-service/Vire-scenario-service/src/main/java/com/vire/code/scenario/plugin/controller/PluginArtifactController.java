package com.vire.code.scenario.plugin.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.common.entity.form.MultiDimRatingSaveRequest;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactInfoModifyRequest;
import com.vire.code.scenario.plugin.entity.form.PluginArtifactUploadRequest;
import com.vire.code.scenario.plugin.entity.vo.*;
import com.vire.code.scenario.plugin.service.IPluginArtifactService;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.security.PermitAll;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;

@RestController
@RequestMapping("/plugin-artifact")
@Api(value = "插件制品", tags = "插件制品")
public class PluginArtifactController {

    @Autowired
    private IPluginArtifactService pluginArtifactService;

    @ApiOperation(value = "获取插件(组)")
    @GetMapping("/withGroup")
    @HasPermission(permission = PermissionConstants.PLUGIN_ARTIFACT)
    public Result<PluginArtifactWithGroupGetResponse> getPluginArtifacts(@RequestParam(required = false) String keyword) {
        PluginArtifactWithGroupGetResponse response = pluginArtifactService.getArtifactsWithGroup(keyword);
        return Result.success(response);
    }

    @ApiOperation(value = "获取插件")
    @GetMapping("/{id}")
    public Result<PluginArtifactVo> getArtifact(@PathVariable Long id) {
        PluginArtifactVo artifact = pluginArtifactService.getArtifactById(id);
        return Result.success(artifact);
    }

    @ApiOperation(value = "获取README")
    @GetMapping("/{id}/readme")
    public Result<PluginArtifactReadmeGetResponse> getReadme(@PathVariable Long id) throws IOException {
        PluginArtifactReadmeGetResponse response = pluginArtifactService.getReadme(id);
        return Result.success(response);
    }


    @ApiOperation(value = "获取README图片")
    @NoLogin
    @PermitAll
    @GetMapping("/{id}/readme/image")
    public void getReadmeImages(@PathVariable Long id, @RequestParam String path, HttpServletResponse response) throws IOException {
        ServletOutputStream os = response.getOutputStream();
        response.setHeader("Content-Type", "image/png");
        pluginArtifactService.getReadmeImages(id, path, os);
        os.flush();
    }

    @ApiOperation(value = "修改插件信息")
    @PutMapping("/{id}")
    public Result<Void> modify(@PathVariable long id, @RequestBody PluginArtifactInfoModifyRequest request) {
        pluginArtifactService.modifyArtifactInfo(id, request);
        return Result.success();
    }

    @ApiOperation(value = "删除插件")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable long id) {
        pluginArtifactService.removeArtifact(id);
        return Result.success();
    }

    @ApiOperation(value = "上传插件")
    @PostMapping("/upload")
    @HasPermission(permission = PermissionConstants.PLUGIN_UPLOAD)
    public Result<PluginArtifactUploadResponse> upload(PluginArtifactUploadRequest pluginArtifactUploadRequest) {
        PluginArtifactUploadResponse response = pluginArtifactService.upload(pluginArtifactUploadRequest);
        return Result.success(response);
    }

    @ApiOperation(value = "下载插件")
    @GetMapping("/{id}/download")
    public void download(@PathVariable Long id, @RequestParam(required = false) Long versionId, HttpServletResponse response) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        String fileName = pluginArtifactService.download(id, versionId, bos);
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
        ServletOutputStream out = response.getOutputStream();
        out.write(bos.toByteArray());
    }

    @ApiOperation(value = "保存评分")
    @PostMapping("/{id}/rating")
    public Result<Integer> saveRating(@PathVariable Long id, @RequestBody MultiDimRatingSaveRequest request) {
        int avgRating = pluginArtifactService.saveRatings(id, request);
        return Result.success(avgRating);
    }

    @ApiOperation(value = "安装插件")
    @PostMapping("/{id}/install")
    public Result<Void> install(@PathVariable Long id, @RequestParam(required = false) Long versionId) {
        pluginArtifactService.install(id, versionId);
        return Result.success();
    }

    @ApiOperation(value = "卸载插件")
    @PostMapping("/{id}/uninstall")
    public Result<Void> install(@PathVariable Long id) {
        pluginArtifactService.uninstall(id);
        return Result.success();
    }

    @ApiOperation(value = "查看引擎插件文件(wsf_plugins)")
    @GetMapping("/plugin-files")
    public Result<PluginFilesGetResponse> getPluginFiles() {
        PluginFilesGetResponse resp = pluginArtifactService.getPluginFiles();
        return Result.success(resp);
    }

    @ApiOperation(value = "重启引擎")
    @GetMapping("/restart-engine")
    public Result<Void> restartEngine() {
        pluginArtifactService.restartEngine();
        return Result.success();
    }

}
