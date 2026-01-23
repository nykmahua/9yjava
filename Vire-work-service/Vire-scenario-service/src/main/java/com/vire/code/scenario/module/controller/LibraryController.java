package com.vire.code.scenario.module.controller;

import com.baomidou.lock.annotation.Lock4j;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ErrorType;
import com.vire.code.scenario.config.CustomerLockExecutor;
import com.vire.code.scenario.module.entity.form.*;
import com.vire.code.scenario.module.entity.form.para.ParaSaveModelLibrary;
import com.vire.code.scenario.module.entity.vo.AntennaPatternVO;
import com.vire.code.scenario.module.entity.vo.CategoryModelCount;
import com.vire.code.scenario.module.entity.vo.ModelLibraryVersionAggVo;
import com.vire.code.scenario.module.entity.vo.ModelLibraryVo;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.scenario.entity.dto.ModelLibraryConfig;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/8/28 18:36
 */
@RestController
@RequestMapping("/library")
@Api(value = "模型库", tags = "模型库")
@Validated
public class LibraryController {
    @Autowired
    private IModelLibraryService modelLibraryService;

    /**
     * 通过文件导入模型库
     */
    @ApiOperation(value = "通过文件导入模型库")
    @PostMapping("/importByFile")
    public Result<String> importByFile(@RequestParam Long libraryId,
                                       MultipartFile file,
                                       @RequestPart(required = false) MultipartFile infoFile) throws Exception {
        modelLibraryService.importByFile(libraryId, file, infoFile);
        return Result.success("导入成功");
    }

    @ApiOperation(value = "通过excel补充模型基本信息")
    @PostMapping("/importModuleBaseInfo")
    public Result<String> importModuleBaseInfo(@RequestParam("file") MultipartFile infoFile) throws Exception {
        modelLibraryService.supplementaryInfo(infoFile);
        return Result.success("导入成功");
    }

    /**
     * 将指定的模型信息导出至excel
     *
     * @return
     */
    @ApiOperation(value = "导出模型信息")
    @GetMapping(value = "/exportModelInfo")
    @NoLogin
    public void exportModelInfo(HttpServletResponse response) {
        modelLibraryService.exportModelInfo(response);
    }

    /**
     * 修改新增模型库
     */
    @ApiOperation(value = "新增模型库")
    @PostMapping("/save")
    public Result<String> save(@Validated @RequestBody ParaSaveModelLibrary addModelLibrary) {
        modelLibraryService.save(addModelLibrary);
        return Result.success("保存成功");
    }

    @ApiOperation(value = "同步远程模型库")
    @PostMapping("/syncRemote")
    public Result<?> syncRemote(@RequestParam("libraryId") Long libraryId) {
        modelLibraryService.manualSyncRemote(libraryId);
        return Result.success();
    }

    @ApiOperation(value = "模型库版本历史")
    @GetMapping("/versionHistory")
    public Result<ModelLibraryVersionAggVo> versionHistory(@RequestParam(value = "libraryId") Long libraryId) {
        return Result.success(modelLibraryService.versionHistory(libraryId));
    }


    @ApiOperation(value = "模型版本历史(包含该模型)")
    @GetMapping("/versionHistoryOfModel")
    public Result<ModelLibraryVersionAggVo> versionHistoryOfModel(@RequestParam(value = "libraryId") Long libraryId,
                                                                  @RequestParam(value = "modelId") Long modelId) {
        return Result.success(modelLibraryService.versionHistoryOfModel(libraryId, modelId));
    }

    @ApiOperation(value = "发布版本")
    @PostMapping("/release")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#addForm.libraryId"}, acquireTimeout = 2000L)
    public Result<?> releaseVersion(@Validated @RequestBody ReleaseVersionAddForm addForm) {
        modelLibraryService.releaseVersion(addForm);
        return Result.success();
    }

    @ApiOperation(value = "版本回退")
    @PostMapping("/reset")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#addForm.libraryId"}, acquireTimeout = 2000L)
    public Result<?> resetVersion(@Validated @RequestBody ResetVersionAddForm addForm) {
        modelLibraryService.resetVersion(addForm);
        return Result.success();
    }

    @ApiOperation(value = "单个模型版本回退")
    @PostMapping("/rollbackOfModel")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#request.libraryId"}, acquireTimeout = 2000L)
    public Result<?> rollbackOfModel(@Validated @RequestBody ModelRollbackRequest request) {
        modelLibraryService.rollbackOfModel(request);
        return Result.success();
    }

    /**
     * 基于模型库的一个版本进行创建一个新模型库
     *
     * @return
     */
    @ApiOperation(value = "版本复制")
    @PostMapping(value = "/copy")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#addForm.originLibraryId"}, acquireTimeout = 2000L)
    public Result<?> copy(@Validated @RequestBody CopyAddForm addForm) {
        modelLibraryService.copy(addForm);
        return Result.success();
    }

    /**
     * 查询所有模型库
     */
    @ApiOperation(value = "查询所有模型库")
    @GetMapping("/list")
    public Result<List<ModelLibraryVo>> list() {
        List<ModelLibraryVo> modelLibraryVos = modelLibraryService.listAll();
        return Result.success(modelLibraryVos);
    }

    /**
     * 查询所有带有版本的模型库
     */
    @ApiOperation(value = "查询所有带有版本的模型库")
    @GetMapping("/listWithVersion")
    public Result<List<ModelLibraryVo>> listWithVersion() {
        List<ModelLibraryVo> modelLibraryVos = modelLibraryService.listWithVersion();
        return Result.success(modelLibraryVos);
    }

    /**
     * 逻辑删除模型库
     */
    @ApiOperation(value = "删除模型库")
    @PostMapping("/del")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#id"}, acquireTimeout = 2000L)
    public Result<String> del(@RequestParam Long id) {
        modelLibraryService.del(id, LoginUtil.currentUserId());
        return Result.success("删除成功");
    }

    /**
     * 模型库信息
     */
    @ApiOperation(value = "id查询模型库信息")
    @GetMapping("/info")
    public Result<ModelLibraryVo> info(@RequestParam Long libraryId) {
        ModelLibraryVo vo = modelLibraryService.info(libraryId);
        if (vo == null) {
            //noinspection unchecked
            return Result.fail(ErrorType.SYSTEM_ERROR_CODE, "找不到这个模型库");
        }
        return Result.success(vo);
    }

    /**
     * 模型库信息
     */
    @ApiOperation(value = "id查询模型库信息")
    @GetMapping("/loadToLocal")
    @NoLogin
    public Result<String> loadToLocal(@RequestParam Long libraryId) {
        String path = modelLibraryService.getModuleLibraryLocalPath(libraryId);
        if (path == null) {
            //noinspection unchecked
            return Result.fail(ErrorType.SYSTEM_ERROR_CODE, "找不到这个模型库");
        }
        return Result.success(path);
    }

    @ApiOperation(value = "模型库下载")
    @GetMapping("/download/{id}")
    @NoLogin
    public void downloadLibrary(@PathVariable Long id, @RequestParam(required = false) boolean encrypt, HttpServletResponse response) {
        modelLibraryService.downloadLibrary(id, encrypt, response);
    }

    @ApiOperation(value = "拉取集成模型分类")
    @PostMapping("/pullIntegrationModelCategory/{id}")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#id"}, acquireTimeout = 20000L)
    public Result<?> pullIntegrationModelCategory(@PathVariable("id") Long id) {
//        throw new ServiceException("功能处于维护中, 暂不支持");
        modelLibraryService.pullIntegrationModelCategory(id);
        return Result.success();
    }

    @ApiOperation(value = "清除集成模型")
    @PostMapping("/clearIntegrationModel/{id}")
    @Lock4j(name = CustomerLockExecutor.MODEL_LIBRARY_LOCK, keys = {"#id"}, acquireTimeout = 20000L)
    public Result<?> clearIntegrationModel(@PathVariable("id") Long id) {
//        throw new ServiceException("功能处于维护中, 暂不支持");
        modelLibraryService.clearIntegrationModel(id);
        return Result.success();
    }

    @ApiOperation(value = "获取模型库配置")
    @GetMapping("/{id}/config")
    public Result<ModelLibraryConfig> getConfig(@ApiParam(name = "id", value = "模型库ID", required = true)
                                                @NotNull(message = "模型库ID不可为空") @PathVariable Long id) {
        ModelLibraryConfig config = modelLibraryService.getConfig(id);
        return Result.success(config);
    }

    @ApiOperation(value = "保存模型库配置")
    @PostMapping("/{id}/config")
    public Result<?> setConfig(@ApiParam(name = "id", value = "模型库ID", required = true)
                               @NotNull(message = "模型库ID不可为空") @PathVariable Long id,
                               @RequestBody ModelLibraryConfig config) {
        modelLibraryService.setConfig(id, config);
        return Result.success();
    }

    @ApiOperation(value = "获取分类下模型数量统计")
    @GetMapping("/{id}/category-model-count")
    public Result<List<CategoryModelCount>> getCategoryModelCount(@ApiParam(value = "模型库ID", required = true)
                                                                  @NotNull(message = "模型库ID不可为空") @PathVariable Long id,
                                                                  @ApiParam(value = "分类path") @RequestParam String path) {
        List<CategoryModelCount> categoryModelCounts = modelLibraryService.getCategoryModelCount(id, path);
        return Result.success(categoryModelCounts);
    }

    @ApiOperation(value = "保存天线方向图")
    @PostMapping("/save-antenna-pattern")
    public Result<?> saveAntennaPattern(@Valid @RequestBody AntennaPatternAddForm antennaPatternAddForm) throws IOException {
        modelLibraryService.saveAntennaPattern(antennaPatternAddForm);
        return Result.success();
    }

    @ApiOperation(value = "获取天线方向图")
    @GetMapping("/get-antenna-pattern")
    public Result<AntennaPatternVO> getAntennaPattern(@RequestParam(value = "libraryId")Long libraryId,
                                                      @RequestParam(value = "platformType") String platformType,
                                                      @RequestParam(value = "componentName") String componentName) throws IOException {
        return Result.success(modelLibraryService.getAntennaPattern(libraryId,platformType,componentName));
    }

}
