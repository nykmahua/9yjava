package com.vire.code.scenario.module.controller;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.lock.annotation.Lock4j;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.base.entity.vo.ResultPage;
import com.vire.code.base.exception.ServiceWarnException;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.base.utils.ValidationUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.config.CustomerLockExecutor;
import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.entity.form.para.ParaModuleAddForm;
import com.vire.code.scenario.module.entity.form.para.ParaModuleCopyForm;
import com.vire.code.scenario.module.entity.form.para.ParaModuleForm;
import com.vire.code.scenario.module.entity.form.para.ParaModuleInfoEditForm;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.ParaModuleJson;
import com.vire.code.scenario.module.entity.vo.*;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleInfoAggregationVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.scenario.module.enums.SubmodulesEnum;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.IParaModuleJsonService;
import com.vire.code.scenario.module.service.IParaModuleService;
import com.vire.code.scenario.module.service.PlatformCacheService;
import com.vire.code.scenario.module.utils.EnumUtils;
import com.vire.code.scenario.scenario.entity.dto.ModelLibraryConfig;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import com.vire.code.utils.StringUtils;
import io.swagger.annotations.*;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author
 * @create 2021-10-09 09:30:08
 * @describe 参数模型信息前端控制器
 */
@RestController
@Api(value = "模型管理接口", tags = "模型管理接口")
@RequestMapping("/para-module")
public class ParaModuleController {

    @Autowired
    private IParaModuleService paraModuleService;

    @Autowired
    private IParaModuleJsonService paraModuleJsonService;

    @Autowired
    private PlatformCacheService platformCacheService;

    @Autowired
    private IModelLibraryService modelLibraryService;

    @ApiOperation(value = "根据ID获取模型具体信息", notes = "根据ID获取模型具体信息")
    @ApiImplicitParam(required = true, name = "id", value = "实列化模型ID", dataType = "Long")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @GetMapping("/info/{id}")
    public Result<ParaModuleInfoAggregationVo> getParaModuleById(@PathVariable Long id) {
        return Result.success(paraModuleService.getParaModuleById(id, LoginUtil.currentUserId()));
    }

    @ApiOperation(value = "获取模型组件类型", notes = "获取模型组件类型")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @GetMapping("/para-type")
    public Result<Object> getParaType() {
        return Result.success(EnumUtils.getEnums(SubmodulesEnum.class));
    }

    /**
     * 平台模型保存
     *
     * @param paraModuleEditForm 保存模型的基本信息
     * @return
     */
    @ApiOperation(value = "保存模型", notes = "保存模型")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/savePara")
    public Result<?> savePara(@RequestBody @Valid ParaModuleInfoEditForm paraModuleEditForm) {
        ParaModuleForm paraModuleForm = paraModuleEditForm.getParaModuleForm();
        // 前置处理下
        Long imageId = paraModuleForm.getImageId();
        if (Objects.nonNull(imageId)) {
            paraModuleForm.setImage(String.valueOf(imageId));
        } else {
            paraModuleForm.setImage(null);
        }
        Long resources3dId = paraModuleForm.getResources3dId();
        if (Objects.nonNull(resources3dId)) {
            paraModuleForm.setResources3d(String.valueOf(resources3dId));
        } else {
            paraModuleForm.setResources3d(null);
        }
        paraModuleService.savePara(paraModuleEditForm.getRandomId(), paraModuleEditForm, LoginUtil.currentUserId());
        return Result.success();
    }

    /**
     * 组件模型编辑
     *
     * @param req 组件模型更新信息
     * @return
     */
    @ApiOperation(value = "组件模型编辑")
    @PostMapping("/component/update")
    public Result<?> editComponentSelfParam(@RequestBody @Validated EditComponentReq req) {
        platformCacheService.editComponent(req);
        return Result.success();
    }

    /**
     * 删除模型(平台/组件)
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "删除模型", notes = "删除该模型的所有版本")
    @ApiImplicitParam(required = true, name = "id", value = "实列化模型ID", dataType = "Long")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @GetMapping("/delete/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(paraModuleService.delete(id, LoginUtil.currentUserId()));
    }

    /**
     * 复制模型(平台/组件)
     *
     * @param id
     * @return
     */
    @ApiOperation(value = "复制模型", notes = "复制模型")
    @ApiImplicitParam(required = true, name = "id", value = "模型ID", dataType = "Long")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/{id}/copy")
    public Result<Long> copy(@PathVariable Long id, @RequestBody @Validated ParaModuleCopyForm form) throws IOException {
        return Result.success(paraModuleService.copy(id, LoginUtil.currentUserId(), form.getNewName()));
    }

    @ApiOperation(value = "新建模型", notes = "新建模型")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/addPara")
    public Result<Long> addPara(@RequestBody @Validated ParaModuleAddForm addForm) {
        Long moduleId = paraModuleService.addPara(addForm, LoginUtil.currentUserId());
        return Result.success(moduleId);
    }

    @ApiOperation(value = "查询模型列表", notes = "查询模型列表")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/list")
    public Result<ResultPage<ParaModuleVo>> modelList(@RequestBody ParaModuleListForm linkForm) throws InterruptedException {
        return Result.success(paraModuleService.modelList(linkForm));
    }

    @ApiOperation(value = "查询行为模型树详情")
    @GetMapping("/behaviorModelDetail/{id}")
    public Result<BehaviorVo> behaviorDetail(@PathVariable("id") Long id) {
        BehaviorVo behaviorVo = paraModuleService.behaviorDetail(id);
        return Result.success(behaviorVo);
    }

    @ApiOperation(value = "平台添加组件")
    @PostMapping("/addComponent")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#req.libraryId"}, acquireTimeout = 2000L)
    public Result<ParaModuleJsonVo> addComponent(@RequestBody @Validated PlatformAddComponentReq req) {
        platformCacheService.addComponent(req.getPlatformModelId(), req);

        ParaModule paraModule = paraModuleService.checkParaModule(req.getPlatformModelId());
        if (Objects.isNull(paraModule)) {
            throw new ServiceException("模型已删除, 请刷新页面后尝试");
        }

        // 实时数据查询
        ParaModuleJson moduleJson = paraModuleJsonService.getByModuleId(req.getPlatformModelId());
        ParaModuleJsonVo vo = BeanUtil.copyProperties(moduleJson, ParaModuleJsonVo.class);

        // 填充基本信息
        List<ParaModule> paraModuleList = new ArrayList<>();
        paraModuleList.add(paraModule);
        List<ParaModuleVo> paraModuleVos = paraModuleService.fillInfo(paraModuleList);
        vo.setBaseInfo(paraModuleVos.get(0));

        paraModuleService.dealDisplay(vo, paraModule.getLibraryId());

        return Result.success(vo);
    }

    @ApiOperation(value = "平台添加组件")
    @PostMapping("/addComponent2")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#req.libraryId"}, acquireTimeout = 2000L)
    public Result<ParaModuleJsonVo> addComponent2(@RequestBody @Validated PlatformAddComponentReq req) {

        //同样先判断是否
        platformCacheService.addComponent(req.getPlatformModelId(), req);

        ParaModule paraModule = paraModuleService.checkParaModule(req.getPlatformModelId());
        if (Objects.isNull(paraModule)) {
            throw new ServiceException("模型已删除, 请刷新页面后尝试");
        }

        // 实时数据查询
        ParaModuleJson moduleJson = paraModuleJsonService.getByModuleId(req.getPlatformModelId());
        ParaModuleJsonVo vo = BeanUtil.copyProperties(moduleJson, ParaModuleJsonVo.class);

        // 填充基本信息
        List<ParaModule> paraModuleList = new ArrayList<>();
        paraModuleList.add(paraModule);
        List<ParaModuleVo> paraModuleVos = paraModuleService.fillInfo(paraModuleList);
        vo.setBaseInfo(paraModuleVos.get(0));

        paraModuleService.dealDisplay(vo, paraModule.getLibraryId());

        return Result.success(vo);
    }

    @ApiOperation(value = "平台删除组件")
    @PostMapping("/delComponent")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#req.libraryId"}, acquireTimeout = 2000L)
    public Result<?> delComponent(@RequestBody @Validated PlatformDelComponentReq req) {
        platformCacheService.delComponent(req.getPlatformModelId(), req);
        return Result.success("删除组件成功");
    }

    @ApiOperation(value = "平台添加内部链接")
    @PostMapping("/addInternalLink")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#req.libraryId"}, acquireTimeout = 2000L)
    public Result<?> addInternalLink(@RequestBody @Validated PlatformAddInternalLinkReq req) {
        platformCacheService.addInternalLink(req.getPlatformModelId(), req);
        return Result.success("添加内部链接成功");
    }

    @ApiOperation(value = "平台删除内部链接")
    @PostMapping("/delInternalLink")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#req.libraryId"}, acquireTimeout = 2000L)
    public Result<?> delInternalLink(@RequestBody @Validated PlatformDelInternalLinkReq req) {
        platformCacheService.delInternalLink(req.getPlatformModelId(), req);
        return Result.success("删除内部链接成功");
    }

    @ApiOperation(value = "编辑平台的组件参数")
    @PostMapping("/editComponentParam")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#req.libraryId"}, acquireTimeout = 2000L)
    public Result<?> editComponentParam(@RequestBody @Validated PlatformEditComponentParamReq req) {
        return Result.success(platformCacheService.editComponentParam(req.getPlatformModelId(), req));
    }

    @ApiOperation(value = "目标特性RCS", notes = "目标特性RCS")
    @PostMapping("/rcs")
    public Result<ObjectNode> radarRcs(@RequestBody @Validated SignatureForm signatureForm) {
        return Result.success(platformCacheService.rcs(signatureForm));
    }

    @ApiOperation(value = "编辑目标特性")
    @PostMapping("/editRcs")
    public Result<ObjectNode> editRcs(@RequestBody @Validated EditSigInfo editSigInfo) {
        platformCacheService.editRcs(editSigInfo.getPlatformModelId(), editSigInfo);
        return Result.success();
    }

    @ApiOperation(value = "添加文献并关联至模型")
    @PostMapping(value = "/addLiteratureWithModel")
    public Result<?> addLiteratureWithModel(ModelLiteratureAddForm addForm) {
        ValidationUtil.check(addForm);
        ParaModule paraModule = paraModuleService.checkParaModule(addForm.getModelId());
        String duplicateMessage = modelLibraryService.forLock(paraModule.getLibraryId(), () -> paraModuleService.addLiteratureWithModel(paraModule, addForm));
        Result<?> result;
        if (StringUtils.isNotBlank(duplicateMessage)) {
            throw new ServiceWarnException(duplicateMessage);
        } else {
            result = Result.success(null);
        }
        return result;
    }

    @ApiOperation(value = "增加文献关联")
    @PostMapping(value = "addModelLiteratureLink")
    public Result<?> addModelLiteratureLink(@RequestBody @Validated ModelLiteratureLinkAddForm addForm) {
        ParaModule paraModule = paraModuleService.checkParaModule(addForm.getModelId());
        modelLibraryService.forLock(paraModule.getLibraryId(), () -> {
            paraModuleService.addModelLiteratureLink(paraModule, addForm);
        });
        return Result.success();
    }

    @ApiOperation(value = "移除关联文献")
    @PostMapping(value = "removeModelLiteratureLink")
    public Result<?> removeLiteratureWithModel(@RequestBody @Validated ModelLiteratureRemoveLinkForm removeForm) {
        ParaModule paraModule = paraModuleService.checkParaModule(removeForm.getModelId());
        modelLibraryService.forLock(paraModule.getLibraryId(), () -> {
            paraModuleService.removeModelLiteratureLink(paraModule, removeForm);
        });
        return Result.success();
    }

    @ApiOperation(value = "模型关联的文献列表")
    @GetMapping(value = "/relatedLiteratures")
    public Result<List<ModelLiteratureMapVo>> relatedLiteratures(@RequestParam("id") Long id) {
        return Result.success(paraModuleService.relatedLiteratures(id));
    }

    @ApiOperation(value = "获取挂载了指定组件的平台")
    @GetMapping("/getUsedPlatforms")
    public Result<List<UsedPlatformVo>> getUsedPlatforms(@ApiParam(value = "组件ID") @RequestParam("id") Long id) {
        List<UsedPlatformVo> usedPlatforms = paraModuleService.getUsedPlatforms(id);
        return Result.success(usedPlatforms);
    }

    @ApiOperation(value = "模型导出")
    @PostMapping(value = "/exportModels")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#exportModelReq.libraryId"}, acquireTimeout = 2000L)
    @NoLogin
    public void exportModels(HttpServletResponse response, @RequestBody @Validated ExportModelReq exportModelReq) {
        paraModuleService.exportModels(response, exportModelReq);
    }


    @ApiOperation(value = "平台类型导出")
    @GetMapping(value = "/{id}/exportPlatformType")
    public void exportPlatformType(HttpServletResponse response, @PathVariable Long id) {
        paraModuleService.exportPlatformType(response, id);
    }

    /**
     * 从上传的文件夹中解析出包含的平台模型列表
     */
    @ApiOperation(value = "模型解析")
    @PostMapping(value = "/parseModels")
    public Result<ModelParseAggVo> parseModels(@RequestParam(name = "files") List<MultipartFile> files) {

        if (CollectionUtil.isEmpty(files)) {
            throw new ServiceException("当前传入文件为空");
        }
        return Result.success(paraModuleService.parseModels(files));
    }

    @ApiOperation(value = "模型导入")
    @PostMapping("/importModels")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#aggVo.libraryId"}, acquireTimeout = 2000L)
    public Result<?> importModels(@RequestBody @Validated ModelImportAggVo aggVo) {
        paraModuleService.importModels(aggVo);
        return Result.success();
    }

    @ApiOperation(value = "模型导入(压缩包)")
    @PostMapping("/importModelArchive")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#request.libraryId"}, acquireTimeout = 2000L)
    public Result<ModelArchiveImportResponse> importModelArchive(ModelArchiveImportRequest request) throws IOException {
        Long libraryId = request.getLibraryId();
        if (libraryId == null) {
            throw new ServiceException("模型库ID不可为空");
        }

        MultipartFile file = request.getFile();
        if (file == null || file.isEmpty()) {
            throw new ServiceException("当前传入文件为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(".zip")) {
            throw new ServiceException("文件名后缀需要为zip");
        }

        Path path = Files.createTempFile("vire-model-archive", ".zip");
        path.toFile().deleteOnExit();
        try {
            file.transferTo(path);
            ModelArchiveImportResponse resp = paraModuleService.importModelArchive(libraryId, path);
            return Result.success(resp);
        } finally {
            FileUtils.deleteQuietly(path.toFile());
        }
    }

    @ApiOperation(value = "获取模型文件树")
    @GetMapping("/file-tree")
    @HasPermission(permission = PermissionConstants.MODULE_MANAGER)
    public Result<ModelFileTreeGetResponse> getFileTree(@ApiParam(name = "libraryId", value = "模型库ID", required = true) @RequestParam Long libraryId) {
        ModelFileTreeGetResponse response = paraModuleService.getFileTree(libraryId);
        return Result.success(response);
    }

    @ApiOperation(value = "获取模型文件内容")
    @PostMapping("/file-content")
    public Result<String> getFileContent(@RequestBody @Validated ModelFileContentGetRequest request) {
        String fileContent = paraModuleService.getFileContent(request);
        return Result.success(fileContent);
    }

    @ApiOperation(value = "更新模型文件内容")
    @PutMapping("/file-content")
    public Result<Void> modifyFileContent(@RequestBody @Validated ModelFileContentModifyRequest request) throws IOException {
        paraModuleService.modifyFileContent(request);
        return Result.success();
    }

    @ApiOperation(value = "获取模型入口文件")
    @GetMapping("/entry-file")
    public Result<String> getEntryFile(@ApiParam(name = "id", value = "模型ID", required = true) @RequestParam Long id) {
        String entryFile = paraModuleService.getEntryFile(id);
        return Result.success(entryFile);
    }

    @ApiOperation(value = "获取模型入口文件(通过名称)")
    @GetMapping("/entry-file-by-name")
    public Result<String> getEntryFileByName(@RequestParam String libraryName, @RequestParam String name) {
        String path = paraModuleService.getEntryFileByName(libraryName, name);
        return Result.success(path);
    }

    @ApiOperation(value = "获取定义位置")
    @PostMapping("/definition-location")
    public Result<JsonNode> getDefinitionLocation(@RequestBody ModelFileDefinitionLocationGetRequest request) throws IOException {
        JsonNode definitions = paraModuleService.getDefinitions(request);
        return Result.success(definitions);
    }

    @ApiOperation(value = "获取模型参数配置(根据模型类型)")
    @GetMapping("/param-config")
    public Result<List<ModelLibraryConfig.ParamConfig.Param>> getParamConfig(
            @ApiParam(name = "libraryId", value = "模型库ID", required = true) @NotNull(message = "模型库ID不可为空")
            @RequestParam("libraryId") Long libraryId,
            @ApiParam(name = "type", value = "模型类型")
            @RequestParam(value = "type", required = false) String type) {
        List<ModelLibraryConfig.ParamConfig.Param> params = paraModuleService.getParamConfigByType(libraryId, type);
        return Result.success(params);
    }

    @ApiOperation(value = "设置模型参数配置(根据模型类型)")
    @PostMapping("/param-config")
    public Result<?> setParamConfig(@RequestBody @Validated ModelConfigSetRequest request) {
        paraModuleService.setParamConfig(request.getLibraryId(), request.getParam());
        return Result.success();
    }

    @ApiOperation(value = "批量设置模型参数配置(根据模型类型)")
    @PostMapping("/multi-param-config")
    public Result<?> setMultiParamConfig(@RequestBody @Validated MultiModelConfigSetRequest request) {
        paraModuleService.setMultiConfig(request.getLibraryId(), request.getParams());
        return Result.success();
    }

    @ApiOperation(value = "恢复默认模型参数配置")
    @PostMapping("/restore-param-config")
    public Result<?> restoreParamConfig(@RequestBody @Validated ModelConfigRestoreRequest request) {
        paraModuleService.restoreParamConfig(request);
        return Result.success();
    }

}

