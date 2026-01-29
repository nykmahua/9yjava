package com.vire.code.scenario.module.controller;

import cn.hutool.core.util.URLUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.ModelCreateFromTplRequest;
import com.vire.code.scenario.module.entity.form.ModelCreateRequest;
import com.vire.code.scenario.module.entity.form.ModelModifyRequest;
import com.vire.code.scenario.module.entity.vo.ModelVo;
import com.vire.code.scenario.module.service.IModelService;
import com.vire.code.scenario.module.service.IScriptGenerateService;
import com.vire.code.scenario.scenario.entity.vo.ModelTreeVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@RestController
@Api(tags = "模型管理（新）-组件模型", value = "模型管理（新）-组件模型")
@RequestMapping("/model")
public class ModelController {

    @Resource
    private IModelService modelService;

    @Resource
    private IScriptGenerateService scriptGenerateService;

    @ApiOperation("获取组件模型列表")
    @GetMapping
    public Result<List<ModelVo>> getList(
            @ApiParam(name = "modelTypeId", value = "模型类型ID") @RequestParam(value = "modelTypeId", required = false) Long modelTypeId,
            @ApiParam(name = "type", value = "类型") @RequestParam(value = "type", required = false) String type,
            @ApiParam(name = "templateType") @RequestParam(value = "templateType", required = false) Boolean templateType,
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword) {
        List<ModelVo> models = modelService.getList(modelTypeId, type, templateType, keyword);
        return Result.success(models);
    }

    @ApiOperation("获取组件模型树")
    @GetMapping("/tree")
    public Result<List<ModelTreeVo>> geTree(
            @ApiParam(value = "搜索关键字") @RequestParam(required = false) String keyword) {
        List<ModelTreeVo> models = modelService.getTree(keyword);
        return Result.success(models);
    }

    @ApiOperation("获取组件模型")
    @GetMapping("/{id}")
    public Result<ModelVo> get(
            @ApiParam(name = "id", value = "模型ID", required = true) @PathVariable Long id) {
        ModelVo model = modelService.get(id);
        return Result.success(model);
    }

    @ApiOperation("获取组件模型(根据名称和类型)")
    @GetMapping("/get-by-name-type")
    public Result<ModelVo> getModel(
            @ApiParam(value = "名称") @RequestParam(required = false) String name,
            @ApiParam(value = "类型") @RequestParam(required = false) String type
    ) {
        ModelVo model = modelService.getModelByNameAndType(name, type);
        return Result.success(model);
    }


    @ApiOperation("新增组件模型")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated ModelCreateRequest request) {
        long id = modelService.create(request);
        return Result.success(id);
    }

    @ApiOperation("新增组件模型(从模板创建)")
    @PostMapping("/create-from-template")
    public Result<Long> createFromTemplate(@RequestBody @Validated ModelCreateFromTplRequest request) {
        long id = modelService.createFromTemplate(request);
        return Result.success(id);
    }

    @ApiOperation("更新组件模型")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "模型ID", required = true) @PathVariable Long id,
            @RequestBody @Validated ModelModifyRequest request) {
        modelService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除组件模型")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "模型ID", required = true) @PathVariable Long id) {
        modelService.remove(id);
        return Result.success();
    }

    @ApiOperation("生成组件模型脚本")
    @GetMapping("/{id}/generate-script")
    public Result<String> generateScript(
            @ApiParam(name = "id", value = "模型ID", required = true) @PathVariable Long id) {
        String script = scriptGenerateService.genComponentScript(id);
        return Result.success(script);
    }

    @ApiOperation("下载组件模型脚本")
    @GetMapping("/{id}/download-script")
    public void downloadScript(
            @ApiParam(name = "id", value = "模型ID", required = true) @PathVariable Long id,
            HttpServletResponse response) throws IOException {

        ByteArrayOutputStream bOut = new ByteArrayOutputStream();
        String archiveName = scriptGenerateService.genComponentArchive(id, bOut);

        ContentDisposition disposition = ContentDisposition.builder("attachment")
                .filename(URLUtil.encodeAll(archiveName))
                .build();
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, disposition.toString());

        ServletOutputStream output = response.getOutputStream();
        output.write(bOut.toByteArray());
    }

    @ApiOperation("校验组件模型脚本")
    @PostMapping("/{id}/validate")
    public Result<String> validate(
            @ApiParam(name = "id", value = "模型ID", required = true) @PathVariable Long id
    ) {
        String msg = scriptGenerateService.validateComponent(id);
        return Result.success(msg);
    }

}
