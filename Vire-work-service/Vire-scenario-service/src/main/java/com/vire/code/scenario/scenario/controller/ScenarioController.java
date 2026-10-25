package com.vire.code.scenario.scenario.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.lock.annotation.Lock4j;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.config.GlobalConst;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.config.CustomerLockExecutor;
import com.vire.code.scenario.elevation.utils.ProductResourceLocator;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.entity.dto.ScenarioConfig;
import com.vire.code.scenario.scenario.entity.dto.ScenarioSimulationStopRequest;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.model.Scenario;
import com.vire.code.scenario.scenario.entity.vo.*;
import com.vire.code.scenario.scenario.service.IScenarioCreateService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.service.IScenarioViewService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.scenario.scenario.utils.StrUtils;
import com.vire.code.scenario.scenario.ws.QuickSimulationWs;
import com.vire.code.scenario.scenario.ws.ScenarioEditWs;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.user_auth_starter.constants.PermissionConstants;
import io.swagger.annotations.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.security.PermitAll;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * <p>
 * 仿真想定表 前端控制器
 * </p>
 *
 * @author vire
 * @date 2024-05-13 08:55:09
 */
@Slf4j
@RestController
@Api(tags = "想定管理", value = "想定管理")
@RequestMapping("/scenario")
public class ScenarioController {

    @Autowired
    private IScenarioService scenarioService;

    @Autowired
    private IScenarioCreateService scenarioCreateService;

    @Autowired
    private IScenarioViewService scenarioViewService;

    @Autowired
    private ProductResourceLocator productResourceLocator;

    /**
     * 多个id查询想定
     */
    @ApiOperation(value = "多个id查询想定", notes = "多个id查询想定")
    @PostMapping("/listByIds")
    public Result<List<ScenarioVo>> listByIds(@Validated @RequestBody ScenarioListByIdsPara para) {
        List<Long> ids = para.getIds();
        List<Scenario> scenarios = scenarioService.listByIds(ids);
        List<ScenarioVo> voList = BeanUtil.copyToList(scenarios, ScenarioVo.class);
        return Result.success(voList);
    }


    /**
     * 新增想定
     */
    @ApiOperation(value = "新增想定", notes = "新增想定")
    @PostMapping("/add")
    public Result<ScenarioVo> add(@Validated @RequestBody ScenarioAddForm scenarioAddForm) {
        scenarioAddForm.setIsCase(Constants.IS_CASE_NO);
        return Result.success(scenarioService.saveScenario(scenarioAddForm, LoginUtil.currentUserId()));
    }

    /**
     * 想定另存
     */
    @ApiOperation(value = "想定另存", notes = "想定另存")
    @PostMapping("/saveAs")
    public Result<ScenarioVo> saveAs(@Validated @RequestBody ScenarioSaveAsReq req) {
        ScenarioVo vo = scenarioService.saveAs(req);
        return Result.success(vo);
    }

    @ApiOperation(value = "外部下载想定", notes = "外部下载案例")
    @ApiImplicitParams({@ApiImplicitParam(name = "scenarioId", value = "想定id", required = true),})
    @GetMapping("/outer/scenario/download")
//    @HasLicense(prohibition = {ProductLimitEnum.DASIM_ATSS})
    @NoLogin//禁用登录校验
    public void downloadScenario(@RequestParam Long scenarioId, HttpServletResponse response,
                                 @RequestParam(required = false) String scenarioEditId,
                                 @RequestParam(required = false, defaultValue = "txt") String type) throws IOException {
        boolean aCase = isCase(scenarioId);
        if (aCase) {
            throw new ServiceException("非场景，禁止使用该接口进行下载");
        }
        scenarioService.download(scenarioId, response, scenarioEditId, type);
    }

    @ApiOperation(value = "外部下载案例", notes = "外部下载案例")
    @ApiImplicitParams({@ApiImplicitParam(name = "scenarioId", value = "想定id", required = true),})
//    @HasLicense(prohibition = {ProductLimitEnum.DASIM_ATSS})
    @GetMapping("/outer/case/download")
    @NoLogin//禁用登录校验
    public void downloadCase(@RequestParam Long scenarioId, HttpServletResponse response,
                             @RequestParam(required = false) String scenarioEditId,
                             @RequestParam(required = false, defaultValue = "txt") String type) throws IOException {
        scenarioEditId = StringUtils.strip(scenarioEditId, ",");
        boolean aCase = isCase(scenarioId);
        if (!aCase) {
            throw new ServiceException("非案例，禁止使用该接口进行下载");
        }
        scenarioService.download(scenarioId, response, scenarioEditId, type);
    }

    /**
     * 下载想定
     */
    @ApiOperation(value = "下载想定", notes = "下载想定")
    @ApiImplicitParams({@ApiImplicitParam(name = "scenarioId", value = "想定id", required = true),})
    @GetMapping("/download")
    @NoLogin//禁用登录校验
    public void download(@RequestParam Long scenarioId, HttpServletResponse response,
                         @RequestParam(required = false) String scenarioEditId,
                         @RequestParam(required = false, defaultValue = "txt") String type) throws IOException {
        scenarioService.download(scenarioId, response, scenarioEditId, type);
    }

    /**
     * 批量下载想定
     */
    @ApiOperation(value = "批量下载想定", notes = "批量下载想定")
    @PostMapping("/downloadBatch")
    @NoLogin//禁用登录校验
    public void downloadBatch(@RequestBody ScenarioBatchDownloadRequest request,
                              HttpServletResponse response) throws IOException {
        String name = "scenarios-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".zip";
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(name, "UTF-8"));
        response.setContentType("application/zip");
        response.setHeader("Transfer-Encoding", "chunked");
        ServletOutputStream output = response.getOutputStream();
        scenarioService.downloadBatch(request, output);
    }

    /**
     * 下载带有多样本文件的想定
     */
    @ApiOperation(value = "下载带有多样本文件的想定", notes = "下载带有多样本文件的想定")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "scenarioId", value = "想定id", required = true),
    })
    @GetMapping("/downloadWithSimpleSet")
    @NoLogin//禁用登录校验
    public void downloadWithSimpleSet(@RequestParam Long scenarioId,
                                      @RequestParam Long simpleSetId,
                                      @RequestParam(required = false) String simpleIndexes,
                                      @RequestParam(required = false) String fzsc,
                                      HttpServletResponse response) {
        int[] simpleIndexArray = null;
        if (StringUtils.isNotBlank(simpleIndexes)) {
            simpleIndexArray = Arrays.stream(simpleIndexes.split(",")).mapToInt(Integer::parseInt).toArray();
        }
        scenarioService.downloadWithSimpleSet(scenarioId, simpleSetId, simpleIndexArray, fzsc, response);
    }

    /**
     * 打开想定
     */
    @ApiOperation(value = "打开想定")
    @GetMapping("/open")
    //检查是否拥有打开权限
    @HasPermission(permission = PermissionConstants.CASE_GROUP_OPEN_IN_EDITOR, method = "checkOpenCallback")
    @Lock4j(name = CustomerLockExecutor.SCENARIO_LOCK, keys = {"#scenarioId"}, acquireTimeout = 60000L)
    public Result<String> open(@RequestParam Long scenarioId,
                               @RequestParam String startUpFile,
                               @RequestParam(required = false) String editorServerInstanceId,
                               HttpServletResponse response) {
        String scenarioEditId = scenarioService.open(scenarioId, startUpFile, editorServerInstanceId);

        scenarioViewService.increaseViewCount(scenarioId);

        response.setHeader(GlobalConst.ROUTE_RANDOM_ID, scenarioEditId);
        return Result.success(scenarioEditId);
    }

    public boolean checkOpenCallback(Long scenarioId,
                                     String startUpFile,
                                     String editorServerInstanceId,
                                     HttpServletResponse response) {
        return isCase(scenarioId);
    }

    /**
     * 关闭想定
     */
    @ApiOperation(value = "关闭想定")
    @GetMapping("/close")
//    @NoLogin
    public Result<String> close(@RequestParam String scenarioEditId) {
        // 不用这个进行触发了，使用ws连接断开触发
        if (StringUtils.isBlank(ScenarioCacheUtil.getPageId())) {
            // 当没有带页面ID时, 说明没有连接WebSocket, 则不能用ws连接断开进行关闭
//            scenarioService.close(scenarioEditId, LoginUtil.currentUserId());
        }
        return Result.success("关闭完成");
    }

    /**
     * 想定在线心跳
     */
    @ApiOperation(value = "想定在线心跳")
    @GetMapping("/heartBeat")
    public Result<String> heartBeat(@RequestParam String scenarioEditId) {
        scenarioService.heartBeat(scenarioEditId);
        return Result.success("ok");
    }

    /**
     * 保存想定
     */
    @ApiOperation(value = "保存想定")
    @GetMapping("/saveToFile")
//    @HasPermission(permission = PermissionConstants.PERSONAL_SCENARIO_SCRIPT, method = "checkScenarioSave")
//    @HasPermission(permission = PermissionConstants.CASE_GROUP_SCRIPT, method = "checkCaseSave")
    @Lock4j(name = CustomerLockExecutor.SCENARIO_EDIT_LOCK, keys = {"#scenarioEditId"}, acquireTimeout = 60000L)
    public Result<String> saveToFile(@RequestParam String scenarioEditId) {
        scenarioService.saveToFile(scenarioEditId);
        return Result.success("保存成功");
    }

    public boolean checkCaseSave(String scenarioEditId) {
        return isCase(ScenarioCacheUtil.getScenarioId(scenarioEditId));
    }

    public boolean checkScenarioSave(String scenarioEditId) {
        return !isCase(ScenarioCacheUtil.getScenarioId(scenarioEditId));
    }

    private boolean isCase(Long scenarioId) {
        Scenario scenario = scenarioService.getById(scenarioId);
        if (Objects.isNull(scenario)) {
            throw new ServiceException("想定不存在");
        }
        return scenario.getIsCase().equals(Constants.IS_CASE_YES);
    }

    /**
     * 关联模型库
     */
    @ApiOperation(value = "关联模型库")
    @PostMapping("/linkModelLibraryOnEdit")
//    @HasPermission(permission = PermissionConstants.PERSONAL_SCENARIO_SCRIPT, method = "checkScenarioSave")
//    @HasPermission(permission = PermissionConstants.CASE_GROUP_SCRIPT, method = "checkCaseSave")
    @Lock4j(name = CustomerLockExecutor.SCENARIO_EDIT_LOCK, keys = {"#req.scenarioEditId"}, acquireTimeout = 60000L)
    public Result<String> linkModelLibraryOnEdit(@Validated @RequestBody LinkModelLibraryOnEditReq req) {
        scenarioService.linkModelLibraryOnEdit(req);
        ScenarioEditWs.broadcastEvent(ScenarioEditWs.Event.of(ScenarioEditWs.EventType.MODEL_LIBRARY_LINK, JsonObjectUtil.toJsonString(Collections.emptyList())));
        return Result.success("成功");
    }


    /**
     * 想定的平台类型列表
     */
    @ApiOperation(value = "想定的平台类型列表")
    @GetMapping("/platformTypes")
    public Result<List<PlatformTypeVo>> platformTypes(@RequestParam String scenarioEditId,
                                                      @RequestParam(required = false) String spatialDomain,
                                                      @RequestParam(required = false, defaultValue = "true") Boolean ignoreWpn,
                                                      @RequestParam(required = false) String searchKey) {
        List<PlatformTypeVo> typeDtoList = scenarioService.platformTypes(scenarioEditId, spatialDomain, ignoreWpn, searchKey);
        return Result.success(typeDtoList);
    }

    /**
     * 想定的平台类型列表
     */
    @ApiOperation(value = "想定的平台类型列表")
    @GetMapping("/platformTypesForLc")
    public Result<List<PlatformTypeVo>> platformTypesForLc(@RequestParam String scenarioEditId,
                                                           @RequestParam(required = false) String spatialDomain,
                                                           @RequestParam(required = false) String searchKey) {
        List<PlatformTypeVo> typeDtoList = scenarioService.platformTypesForLc(scenarioEditId, spatialDomain, searchKey);
        return Result.success(typeDtoList);
    }

    /**
     * 平台类型详情
     */
    @ApiOperation(value = "平台类型详情")
    @GetMapping("/getPlatformTypeDetail")
    public Result<PlatformTypeDetailVo> getPlatformTypeDetail(@RequestParam String scenarioEditId,
                                                              @RequestParam String platType) {
        PlatformTypeDetailVo vo = scenarioService.getPlatformTypeDetail(scenarioEditId, platType);
        return Result.success(vo);
    }

    /**
     * 编辑平台类型组件参数
     */
    @ApiOperation(value = "编辑平台类型组件参数")
    @PostMapping("/editPlatTypeComponent")
    public Result<String> editPlatTypeComponent(@Valid @RequestBody EditPlatTypeComponentPara para) {
        scenarioService.editPlatTypeComponent(para);
        return Result.success("编辑成功");
    }


    /**
     * 修改想定
     */
    @ApiOperation(value = "修改想定", notes = "修改想定的基础信息，除id外，其他字段非必传，但至少需要传一个字段进行修改")
    @PostMapping("/edit")
//    @HasPermission(permission = PermissionConstants.PERSONAL_SCENARIO_EDIT_BASE_INFO, method = "checkScenarioEdit")
//    @HasPermission(permission = PermissionConstants.CASE_GROUP_EDIT_BASE_INFO, method = "checkCaseEdit")
    public Result<Boolean> edit(@Validated ScenarioEditForm scenarioEditForm) {
        return Result.success(scenarioService.edit(scenarioEditForm, LoginUtil.currentUserId()));
    }

    public boolean checkScenarioEdit(ScenarioEditForm scenarioEditForm) {
        Long scenarioId = scenarioEditForm.getId();
        return !isCase(scenarioId);
    }

    public boolean checkCaseEdit(ScenarioEditForm scenarioEditForm) {
        Long scenarioId = scenarioEditForm.getId();
        return isCase(scenarioId);
    }

    /**
     * 根据ID删除想定
     */
    @ApiOperation(value = "根据ID删除想定", notes = "根据ID删除想定")
    @PostMapping("/delete")
    public Result<Boolean> deleteByIds(@RequestBody List<Long> ids) {
        return Result.success(scenarioService.deleteByIds(ids, LoginUtil.currentUserId(), false));
    }

    @ApiOperation(value = "删除想定及关联数据", notes = "删除想定，同时删除其全部回放记录和评估任务")
    @PostMapping("/delete-with-related-data")
    public Result<Boolean> deleteWithRelatedData(@RequestBody List<Long> ids) {
        return Result.success(scenarioService.deleteWithRelatedData(ids, LoginUtil.currentUserId()));
    }


    @ApiOperation(value = "查询想定库想定列表")
    @PostMapping("/listInGroup")
    public Result<Page<ScenarioListInfoVo>> listInGroup(@RequestBody @Validated ScenarioSearchInGroupForm form) {
        return Result.success(scenarioService.listInGroup(form));
    }

    /**
     * 新增想定, 导入想定文件压缩包zip格式
     */
    @ApiOperation(value = "通过文件新增想定", notes = "通过文件新增想定")
    @PostMapping("/addByFile")
    public Result<ScenarioVo> addByFile(@RequestParam Long groupId,
                                        @RequestParam(required = false) String scenarioName,
                                        MultipartFile file,
                                        @RequestParam(required = false, defaultValue = "txt") String type) throws IOException {
        if (Objects.isNull(file)) {
            throw new ServiceException("文件不能为空");
        }
        return Result.success(scenarioService.addByFile(groupId, scenarioName, file, Constants.IS_CASE_NO, type));
    }

    /**
     * 查询想定信息
     */
    @ApiOperation(value = "查询想定信息", notes = "查询想定信息")
    @GetMapping("/info")
//    @NoLogin
    public Result<ScenarioVo> info(@RequestParam Long scenarioId) {
        ScenarioVo vo = scenarioService.info(scenarioId);
        return Result.success(vo);
    }

    /**
     * 查询想定信息(内部接口)
     */
    @ApiOperation(value = "查询想定信息", notes = "查询想定信息")
    @GetMapping("/info-inner")
    @NoLogin
    public Result<ScenarioVo> infoInner(@RequestParam Long scenarioId) {
        ScenarioVo vo = scenarioService.info(scenarioId);
        return Result.success(vo);
    }

    /**
     * 查询想定启动文件列表
     */
    @ApiOperation(value = "查询想定启动文件列表", notes = "查询想定启动文件列表")
    @GetMapping("/startUpTxtList")
    public Result<List<String>> startUpTxtList(@RequestParam Long scenarioId) {
        List<String> startUpTxtList = scenarioService.startUpTxtList(scenarioId);
        return Result.success(startUpTxtList);
    }

    /**
     * 查询想定当前启动文件
     */
    @ApiOperation(value = "查询想定当前启动文件", notes = "查询想定当前启动文件")
    @GetMapping("/curStartUpTxt")
    public Result<String> curStartUpTxt(@RequestParam Long scenarioId) {
        String startUpTxt = scenarioService.curStartUpTxt(scenarioId);
        return Result.success(startUpTxt);
    }

    /**
     * 设置当前启动文件
     */
    @ApiOperation(value = "设置当前启动文件", notes = "设置当前启动文件")
    @PostMapping("/setStartUpTxt")
    public Result<String> setStartUpTxt(@Validated @RequestBody SetStartUpTxtPara para) {
        scenarioService.setStartUpTxt(para);

        // 在想定编辑中变更启动文件, 将会广播变更
        if (para.getEditCache()) {
            ScenarioEditWs.broadcastEvent(ScenarioEditWs.Event.of(ScenarioEditWs.EventType.START_UP_CHANGED, para.getStartUpTxt()));
        }

        return Result.success("设置成功");
    }

    /**
     * 查询想定中所有txt
     */
    @ApiOperation(value = "查询想定中所有txt", notes = "查询想定中所有txt")
    @GetMapping("/readAllTxt")
    @HasPermission(permission = PermissionConstants.SCENARIO_EDIT_MANAGER)
    public Result<List<FileTreeVo>> readAllTxt(@RequestParam String scenarioEditId,
                                               @RequestParam(required = false) String searchKey) {
        List<FileTreeVo> fileTreeVo = scenarioService.readAllTxt(scenarioEditId, searchKey);
        return Result.success(fileTreeVo);
    }


    /**
     * 获取场景文件内容
     */
    @ApiOperation(value = "获取场景文件内容", notes = "获取场景文件内容")
    @GetMapping("/getFileContent")
    public Result<String> getFileContent(@RequestParam String scenarioEditId,
                                         @RequestParam String path) {
        String content = scenarioService.getFileContent(scenarioEditId, path);
        return Result.success(content);
    }

    @ApiOperation(value = "保存高程文件路径", notes = "将高程文件路径写入当前启动脚本的terrain配置")
    @PostMapping("/terrain-path")
    public Result<String> setTerrainPath(@Validated @RequestBody TerrainPathSetRequest request) {
        String geotiffPath = request.getGeotiffPath();
        if (!geotiffPath.contains("/") && !geotiffPath.contains("\\")) {
            Path terrainDirectory = productResourceLocator.resolveStoragePath("gisTif/" + geotiffPath);
            if (!Files.isDirectory(terrainDirectory)) {
                throw new ServiceException("高程文件夹不存在：" + geotiffPath);
            }
            geotiffPath = productResourceLocator.toClientPath(terrainDirectory);
        }
        scenarioService.setTerrainPath(request.getScenarioEditId(), geotiffPath);

        String startupFile = ScenarioCacheUtil.getStartUpCache(request.getScenarioEditId());
        ScenarioEditWs.broadcastEvent(ScenarioEditWs.Event.of(
                ScenarioEditWs.EventType.FILE_UPDATE,
                JsonObjectUtil.toJsonString(Collections.singleton(startupFile))));
        return Result.success("设置成功");
    }

    @ApiOperation(value = "获取高程文件路径", notes = "从当前启动脚本的terrain配置中读取高程文件路径")
    @GetMapping("/terrain-path")
    public Result<String> getTerrainPath(@RequestParam String scenarioEditId) {
        return Result.success(scenarioService.getTerrainPath(scenarioEditId));
    }

    /**
     * 新增、重命名、删除 文件或文件夹
     */
    @ApiOperation(value = "新增、重命名、删除 文件或文件夹")
    @PostMapping("/changeFile/{scenarioId}")
    public Result<String> updateFile(@RequestParam String scenarioEditId,
                                     @Valid @RequestBody FileOptionPara para) {
        scenarioService.changeFile(scenarioEditId, para);

        ScenarioEditWs.broadcastEvent(ScenarioEditWs.Event.of(ScenarioEditWs.EventType.FILE_CHANGE, JsonObjectUtil.toJsonString(para)));

        return Result.success("成功");
    }

    /**
     * 修改想定中txt内容
     */
    @ApiOperation(value = "修改场景文件内容", notes = "修改场景文件内容")
    @PostMapping("/updateFile/{scenarioId}")
    public Result<String> updateFile(@RequestParam String scenarioEditId,
                                     @RequestBody Map<String, String> data) {
        //移除多余的想定编辑id
        data.remove("scenarioEditId");
        data.remove("randomPageId");
        scenarioService.updateFile(scenarioEditId, data);

        ScenarioEditWs.broadcastEvent(ScenarioEditWs.Event.of(ScenarioEditWs.EventType.FILE_UPDATE, JsonObjectUtil.toJsonString(data.keySet())));

        return Result.success("修改成功");
    }


    /**
     * 想定中的组件列表
     */
    @ApiOperation(value = "想定中的组件列表", notes = "想定中的组件列表")
    @GetMapping("/componentList/{scenarioId}")
    public Result<ComponentTreeListVo> componentList(@RequestParam String scenarioEditId,
                                                     @PathVariable Long scenarioId,
                                                     @RequestParam(required = false) String searchKey) {
        ComponentTreeListVo componentsList = scenarioService.componentList(scenarioEditId, searchKey);
        return Result.success(componentsList);
    }

    /**
     * 组件参数详情
     */
    @ApiOperation(value = "组件参数详情", notes = "组件参数详情")
    @GetMapping("/componentDetail")
    public Result<JsonNode> componentList(@RequestParam String scenarioEditId,
                                          @RequestParam String componentType,
                                          @RequestParam String componentPath) {
        JsonNode detail = scenarioService.componentDetail(scenarioEditId, componentType, componentPath);
        return Result.success(detail);
    }

    /**
     * 修改全局组件参数
     */
    @ApiOperation(value = "修改全局组件参数", notes = "修改全局组件参数")
    @PostMapping("/editGlobalComponent")
    public Result<String> editGlobalComponent(@Valid @RequestBody EditGlobalComponentPara para) {
        scenarioService.editGlobalComponent(para);
        return Result.success("修改成功");
    }

    @ApiOperation(value = "获取当前用户可见的想定列表")
    @GetMapping("/currentUserScenarioIdList")
    public Result<List<Long>> currentUserScenarioIdList() {
        return Result.success(scenarioService.canViewScenarioIdCollection(LoginUtil.currentUserId()));
    }

    @ApiOperation("获取平台和平台类型")
    @GetMapping("/plat-and-types")
    public Result<PlatAndTypeListVo> getPlatAndTypes(
            @ApiParam(value = "想定ID") @RequestParam long scenarioId,
            @ApiParam(value = "启动文件") @RequestParam String startupFile
    ) {
        PlatAndTypeListVo resp = scenarioService.getPlatformAndTypes(scenarioId, startupFile);
        return Result.success(resp);
    }

    @ApiOperation(value = "保存想定配置")
    @PostMapping("/config")
    public Result<Void> setReplayConfig(@RequestBody ScenarioConfigSetRequest request) throws IOException {
        scenarioService.setScenarioConfig(request);
        return Result.success();
    }

    @ApiOperation(value = "获取想定配置")
    @GetMapping("/config")
    public Result<ScenarioConfig> getReplayConfig(
            @ApiParam(name = "scenarioEditId", value = "想定编辑ID") @RequestParam(required = false) String scenarioEditId,
            @ApiParam(name = "scenarioId", value = "想定ID") @RequestParam(required = false) Long scenarioId
    ) throws IOException {
        ScenarioConfig scenarioConfig = scenarioService.getScenarioConfig(scenarioId, scenarioEditId);
        return Result.success(scenarioConfig);
    }

    @ApiOperation(value = "获取README")
    @GetMapping("/{id}/readme")
    public Result<ScenarioReadmeGetResp> getReadme(@PathVariable Long id) throws IOException {
        ScenarioReadmeGetResp resp = scenarioService.getReadme(id);
        return Result.success(resp);
    }

    @ApiOperation(value = "更新markdown")
    @PutMapping("/{id}/markdown")
    public Result<Void> modifyMarkdown(@PathVariable Long id, @RequestBody ScenarioMarkdownModifyRequest request) throws IOException {
        scenarioService.modifyMarkdown(id, request.getMarkdown());
        return Result.success();
    }

    @ApiOperation(value = "新增markdown图片")
    @PostMapping("/{id}/markdown-image")
    public Result<String> createMarkdownImage(@PathVariable Long id, @RequestPart("file") MultipartFile file) throws IOException {
        String url = scenarioService.createMarkdownImage(id, file.getOriginalFilename(), file.getInputStream());
        return Result.success(url);
    }

    @NoLogin
    @PermitAll
    @ApiOperation(value = "获取文件内容")
    @GetMapping("/{id}/file-content")
    public void getFileInScenario(@PathVariable Long id, @RequestParam String path, HttpServletResponse response) throws IOException {
        ServletOutputStream os = response.getOutputStream();
        response.setHeader("Content-Type", "image/png");
        scenarioService.getFileInScenario(id, path, os);
        os.flush();
    }

    @ApiOperation(value = "保存评分")
    @PostMapping("/{id}/rating")
    public Result<Integer> saveRating(@PathVariable Long id, @RequestBody ScenarioRatingSaveRequest request) {
        int avgRating = scenarioService.saveRating(id, request);
        return Result.success(avgRating);
    }

    @ApiOperation(value = "激活加密想定")
    @PostMapping("/{id}/activate")
    public Result<?> activate(@PathVariable Long id, @Validated @RequestBody ScenarioActivateRequest request) {
        scenarioService.activate(id, request.getActivationCode());
        return Result.success();
    }

    @ApiOperation(value = "批量激活加密想定")
    @PostMapping("/multi-activate")
    public Result<?> activate(@RequestPart(value = "file") MultipartFile file) {
        try (InputStream input = file.getInputStream()) {
            String text = IOUtils.toString(input, StandardCharsets.UTF_8);
            scenarioService.activateMulti(text);
        } catch (IOException e) {
            throw new ServiceException("加密想定激活失败");
        }
        return Result.success();
    }

    @ApiOperation(value = "获取加密想定序列号")
    @PostMapping("/download-serial-numbers")
    public ResponseEntity<byte[]> downloadSerialNumbers(@RequestBody ScenarioSerialNumbersDownloadRequest request) {
        String serialNumbersText = scenarioService.getSerialNumbersText(request.getScenarioIds());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=serials.txt")
                .contentType(MediaType.TEXT_PLAIN)
                .body(serialNumbersText.getBytes());
    }

    @ApiOperation(value = "地形配置")
    @PostMapping("/terrainUnZip")
    public Result<?> terrainUnZip(MultipartFile file,
                                  @RequestPart("scenarioEditId") String scenarioEditId,
                                  @RequestPart("pointList") String pointList) {
        scenarioService.terrainUnZip(file, scenarioEditId, pointList);
        return Result.success();

    }

    @ApiOperation(value = "导入csv生成脚本")
    @PostMapping(value = "/importCsvNew", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<?> importCsv(MultipartFile file,
                               @RequestParam("groupId") Long groupId,
                               @RequestParam("scenarioName") String scenarioName) {
        scenarioService.importCsv(file, groupId, scenarioName);
        return Result.success();
    }

    @ApiOperation(value = "想定合并（废弃）")
    @PostMapping("/scenarioMerge")
    public Result<ScenarioVo> scenarioMerge(@RequestBody ScenarioMergePara scenarioMergePara) {
        return Result.success(scenarioService.scenarioMerge(scenarioMergePara));
    }

    @ApiOperation(value = "想定合并（目前使用）")
    @PostMapping("/scenarioMerge2")
    public Result<?> scenarioMerge2(@RequestBody ScenarioMergePara scenarioMergePara) {
        scenarioService.scenarioMerge2(scenarioMergePara);
        return Result.success("想定合并成功");
    }

    @ApiOperation(value = "设置想定采集方案")
    @PostMapping("/data-collect-scheme")
    public Result<?> setDataCollectScheme(@RequestBody @Validated DataCollectSchemeSetRequest request) throws IOException {
        scenarioService.setDataCollectScheme(request);
        return Result.success();
    }

    @ApiOperation(value = "从Excel创建想定")
    @PostMapping("/create-from-excel")
    public Result<?> createFromExcel(@RequestPart MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            Long id = scenarioCreateService.createFromExcel(is);
            String filename = file.getOriginalFilename();
            if (!StringUtils.endsWithAny(filename, ".xls", ".xlsx")) {
                throw new ServiceException("仅支持xls和xlsx格式");
            }
            return Result.success(id);
        } catch (Exception e) {
            log.error("导入文件读取失败", e);
            throw new ServiceException("导入文件读取失败");
        }
    }

    @PostMapping("/create-file")
    @ApiOperation(value = "新增文件或文件夹")
    public Result<Void> createFile(@RequestBody ScenarioCreateFileForm scenarioCreateFileForm) throws IOException {
        scenarioService.createFile(scenarioCreateFileForm);
        return Result.success();
    }

    @GetMapping("/scenario-tag-statistics")
    @ApiOperation(value = "想定TAG统计接口")
    public Result<ScenarioTagStatisticsVO> scenarioTagStatistics(ScenarioTagStatisticsForm scenarioTagStatisticsForm) {
        return Result.success(scenarioService.scenarioTagStatistics(scenarioTagStatisticsForm));
    }

    @PostMapping("/export-excel")
    @ApiOperation(value = "导出Excel")
    public void exportExcel(ScenarioTagStatisticsForm scenarioTagStatisticsForm, HttpServletResponse response) throws Exception {
        scenarioService.exportExcel(scenarioTagStatisticsForm, response);
    }

    @PostMapping("restore")
    @ApiOperation(value = "还原版本数据")
    public Result<?> restore(@RequestBody ScenarioHistoryEditRequest editRequest) {
        scenarioService.restore(editRequest);
        return Result.success();
    }

    @GetMapping("/get-local-scenario-file")
    @ApiOperation(value = "获取本地想定文件")
    @NoLogin
    public Result<String> getLocalScenarioFile(@RequestParam(value = "scenarioEditId") String scenarioEditId) {
        ScenarioCacheUtil.OpenScenarioInfo cacheInfo = ScenarioCacheUtil.getCacheInfo(scenarioEditId);
        if (ObjectUtil.isNull(cacheInfo)) {
            throw new ServiceException("缓存不存在,请刷新界面");
        }
        return Result.success(cacheInfo.getLocalCopyPath());
    }

    @PostMapping("/notify-simulation-stop")
    @ApiOperation(value = "通知人在回路仿真结束")
    @NoLogin
    public Result<?> notifySimulationStop(@Valid @RequestBody ScenarioSimulationStopRequest request) {
        QuickSimulationWs.notifyRunnerScenarioSuccess(request.getScenarioEditId());
        return Result.success();
    }

    @GetMapping("/get-monte-calo-param")
    @ApiOperation(value = "获取蒙特卡路参数")
    public Result<ScenarioMonteCaloParamVO> getMonteCaloParam(@RequestParam(value = "scenarioEditId")String scenarioEditId) {
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String monteCarloJSON = ScenarioNativeUtil.getInstance().GetMonteCarloParams(nativeId);
        JSONObject jsonObject = JSON.parseObject(monteCarloJSON);
        Integer code = jsonObject.getInteger("state");
        if (code != 0) {
            throw new ServiceException("获取参数失败");
        }
        String dataJSON = jsonObject.getString("data");
        if (StrUtils.isBlank(dataJSON)) {
            return Result.success(null);
        }
        ScenarioMonteCaloParamVO scenarioMonteCaloParamVO = JSON.parseObject(dataJSON, ScenarioMonteCaloParamVO.class);
        return Result.success(scenarioMonteCaloParamVO);
    }

    @PostMapping("/set-monte-calo-param")
    @ApiOperation(value = "设置蒙特卡路参数")
    public Result<?> setMonteCaloParam(@RequestBody ScenarioMonteCaloParamRequest request) {
        int nativeId = ScenarioCacheUtil.getNativeId(request.getScenarioEditId());
        String dataJSON = JSON.toJSONString(request);
        String monteCarloJSON = ScenarioNativeUtil.getInstance().SetMonteCarloParams(nativeId,dataJSON);

        // 保存进表
        Boolean isMonteCarlo = request.getIsMonteCarlo();
        if (isMonteCarlo) {
            Long scenarioId = ScenarioCacheUtil.getScenarioId(request.getScenarioEditId());
            Scenario scenario = new Scenario();
            scenario.setId(scenarioId);
            scenario.setIsMonteCarlo("1");
            scenarioService.updateById(scenario);
            ScenarioCacheUtil.setIsMonteCarlo(request.getScenarioEditId(),true);
        } else {
            ScenarioCacheUtil.setIsMonteCarlo(request.getScenarioEditId(),false);
        }

        return Result.success();
    }

    @PostMapping("/set-top")
    @ApiOperation(value = "设置/取消置顶")
    public Result setTop(@RequestBody ScenarioTopForm editForm) throws Exception {
        scenarioService.update(new UpdateWrapper<Scenario>().lambda()
                .eq(Scenario::getId, editForm.getId())
                .set(Scenario::getIsTop, editForm.getIsTop()));
        return Result.success();
    }

    @PostMapping("/saveTaskFromSim")
    @ApiOperation(value = "结束训练时保存训练任务")
    public Result saveTaskFromSim(@RequestBody ScenarioTaskSaveForm saveForm) throws Exception {
        scenarioService.saveTaskFromSim(saveForm);
        return Result.success();
    }

    @PostMapping("/setScenarioImage")
    @ApiOperation(value = "设置单个想定封面")
    public Result setScenarioImage(@RequestParam(value = "scenarioId") Long scenarioId,
                                  @RequestParam(value = "file") MultipartFile file) throws Exception {
        scenarioService.setScenarioImage(scenarioId, file);
        return Result.success();
    }

    @PostMapping("/uploadImage")
    @ApiOperation(value = "上传想定封面")
    public Result<String> uploadImage(@RequestParam(value = "file") MultipartFile file) throws Exception {
        return Result.success(scenarioService.uploadImage(file));
    }
}
