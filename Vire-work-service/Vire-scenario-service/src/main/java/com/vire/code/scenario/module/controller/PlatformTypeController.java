package com.vire.code.scenario.module.controller;

import cn.hutool.core.util.URLUtil;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.entity.vo.PlatTypeTreeVo;
import com.vire.code.scenario.module.entity.vo.PlatTypeVo;
import com.vire.code.scenario.module.entity.vo.PlatformTypeManageInfoVO;
import com.vire.code.scenario.module.entity.vo.core.PlatformTypeInfoVO;
import com.vire.code.scenario.module.entity.vo.core.PlatformTypeVO;
import com.vire.code.scenario.module.service.IPlatComponentService;
import com.vire.code.scenario.module.service.IPlatTypeService;
import com.vire.code.scenario.module.service.IScriptGenerateService;
import com.vire.code.scenario.module.utils.script.ScriptTreeNode;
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
@Api(tags = "模型管理（新）-平台类型", value = "模型管理（新）-平台类型")
@RequestMapping("/platform-type")
public class PlatformTypeController {

    @Resource
    private IPlatTypeService platTypeService;

    @Resource
    private IScriptGenerateService scriptGenerateService;

    @Resource
    private IPlatComponentService platComponentService;

    @ApiOperation("获取平台类型列表")
    @GetMapping
    public Result<List<PlatTypeVo>> getList(
            @ApiParam(name = "keyword", value = "搜索关键字") @RequestParam(value = "keyword", required = false) String keyword,
            @ApiParam(name = "categoryLevel1", value = "一级分类") @RequestParam(value = "categoryLevel1", required = false) String categoryLevel1,
            @ApiParam(name = "categoryLevel2", value = "二级分类") @RequestParam(value = "categoryLevel2", required = false) String categoryLevel2
    ) {
        List<PlatTypeVo> platTypes = platTypeService.getList(categoryLevel1, categoryLevel2, keyword);
        return Result.success(platTypes);
    }

    @ApiOperation("获取平台类型树")
    @GetMapping("/tree")
    public Result<List<PlatTypeTreeVo>> getTree(
            @ApiParam(value = "阵营") @RequestParam(required = false) String side,
            @ApiParam(value = "搜索关键字") @RequestParam(required = false) String keyword
    ) {
        List<PlatTypeTreeVo> platTypes = platTypeService.getTree(side, keyword);
        return Result.success(platTypes);
    }

    @ApiOperation("获取平台类型")
    @GetMapping("/{id}")
    public Result<PlatTypeVo> get(
            @ApiParam(value = "平台类型ID", required = true) @PathVariable Long id,
            @ApiParam(value = "是否获取模板", required = false) @RequestParam(defaultValue = "true") boolean withTemplate
    ) {
        PlatTypeVo platType = platTypeService.get(id, withTemplate);
        return Result.success(platType);
    }

    @ApiOperation("获取全部阵营")
    @GetMapping("/all-sides")
    public Result<List<String>> getAllSides() {
        List<String> sides = platTypeService.getAllSides();
        return Result.success(sides);
    }

    @ApiOperation("新增平台类型")
    @PostMapping()
    public Result<Long> create(@RequestBody @Validated PlatTypeCreateRequest request) {
        long id = platTypeService.create(request);
        return Result.success(id);
    }

    @ApiOperation("新增平台类型(从模板创建)")
    @PostMapping("/create-from-template")
    public Result<Long> createFromTemplate(@RequestBody @Validated PlatTypeCreateFromTplRequest request) {
        long id = platTypeService.createFromTemplate(request);
        return Result.success(id);
    }

    @ApiOperation("更新平台类型")
    @PutMapping("/{id}")
    public Result<Void> modify(
            @ApiParam(name = "id", value = "平台类型ID", required = true) @PathVariable Long id,
            @RequestBody @Validated PlatTypeModifyRequest request) {
        platTypeService.modify(id, request);
        return Result.success();
    }

    @ApiOperation("删除平台类型")
    @DeleteMapping("/{id}")
    public Result<Void> delete(
            @ApiParam(name = "id", value = "平台类型ID", required = true) @PathVariable Long id) {
        platTypeService.remove(id);
        return Result.success();
    }

    @ApiOperation("新增组件")
    @PostMapping("/{id}/component")
    public Result<Long> createComponent(
            @ApiParam(name = "id", value = "平台类型ID", required = true) @PathVariable Long id,
            @RequestBody @Validated PlatComponentCreateRequest request) {
        request.setPlatTypeId(id);
        long componentId = platComponentService.create(request);
        return Result.success(componentId);
    }

    @ApiOperation("修改组件")
    @PutMapping("/{id}/component/{componentId}")
    public Result<?> modifyComponent(
            @ApiParam(value = "平台类型ID", required = true) @PathVariable Long id,
            @ApiParam(value = "平台组件ID", required = true) @PathVariable Long componentId,
            @RequestBody @Validated PlatComponentModifyRequest request) {
        platComponentService.modify(componentId, request);
        return Result.success();
    }

    @ApiOperation("删除组件")
    @DeleteMapping("/{id}/component/{componentId}")
    public Result<Void> removeComponent(
            @ApiParam(value = "平台类型ID", required = true) @PathVariable Long id,
            @ApiParam(value = "平台组件ID", required = true) @PathVariable Long componentId
    ) {
        platComponentService.remove(componentId);
        return Result.success();
    }

    @ApiOperation("生成平台脚本树")
    @GetMapping("/{id}/generate-script-tree")
    public Result<List<ScriptTreeNode>> generateScript(
            @ApiParam(name = "id", value = "平台类型ID", required = true) @PathVariable Long id) {
        List<ScriptTreeNode> tree = scriptGenerateService.genPlatformTypeScriptTree(id);
        return Result.success(tree);
    }

    @ApiOperation("下载平台类型脚本")
    @GetMapping("/{id}/download-script")
    public void downloadScript(
            @ApiParam(name = "id", value = "模型ID", required = true) @PathVariable Long id,
            HttpServletResponse response) throws IOException {

        ByteArrayOutputStream bOut = new ByteArrayOutputStream();
        String archiveName = scriptGenerateService.genPlatformTypeArchive(id, bOut);

        ContentDisposition disposition = ContentDisposition.builder("attachment")
                .filename(URLUtil.encodeAll(archiveName))
                .build();
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, disposition.toString());

        ServletOutputStream output = response.getOutputStream();
        output.write(bOut.toByteArray());
    }

    @ApiOperation("校验平台类型脚本")
    @PostMapping("/{id}/validate")
    public Result<String> validate(
            @ApiParam(name = "id", value = "模型ID", required = true) @PathVariable Long id
    ) {
        String msg = scriptGenerateService.validatePlatformType(id);
        return Result.success(msg);
    }

    @ApiOperation("获取模型库平台类型列表")
    @GetMapping("/get-platform-type")
    public Result<List<PlatformTypeVO>> getPlatformTypeList(@RequestParam(value = "name",required = false) String name) {
        List<PlatformTypeVO> platformTypeList = platTypeService.getPlatformTypeList(name);
        return Result.success(platformTypeList);
    }

    @ApiOperation("获取模型库平台类型详情-想定使用")
    @GetMapping("/get-platform-type-info")
    public Result<PlatformTypeInfoVO> getPlatformTypeInfo(@RequestParam(value = "id")Long id) {
        return Result.success(platTypeService.getPlatformTypeInfo(id));
    }

    @ApiOperation("获取模型库平台类型详情")
    @GetMapping("/get-platform-type-manage-info")
    public Result<PlatformTypeManageInfoVO> getPlatformTypeManageInfo(@RequestParam(value = "id",required = false)Long id) {
        return Result.success(platTypeService.getPlatformTypeManageInfo(id));
    }

    @ApiOperation("获取模型库平台类型以及父类型")
    @GetMapping("/get-platform-type-parent")
    public Result<List<PlatformTypeVO>> getPlatformTypeParent(@RequestParam(value = "id",required = false)Long id,@RequestParam(value = "isSelf",defaultValue = "0")String isSelf) {
        return Result.success(platTypeService.getPlatformTypeParent(id,isSelf));
    }
}
