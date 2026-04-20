package com.vire.code.scenario.scenario.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.base.utils.JacksonUtil;
import com.vire.code.base.utils.TreeUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.vo.PlatformDetailVo;
import com.vire.code.scenario.scenario.entity.vo.PlatformVo;
import com.vire.code.scenario.scenario.service.IPlatformService;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 平台基础信息 前端控制器
 * </p>
 *
 * @author vire
 * @date 2024-05-11 09:52:09
 */
@RestController
@Api(tags = "平台基础信息", value = "平台基础信息")
@RequestMapping("/platform")
@Slf4j
public class PlatformController {

    @Autowired
    private IPlatformService platformService;

    /**
     * 获取添加的下一个平台名称
     */
    @ApiOperation(value = "获取添加的下一个平台名称", notes = "获取添加的下一个平台名称")
    @GetMapping("/genPlatformNameByType")
    public Result<String> getNextPlatformName(@RequestParam String scenarioEditId,
                                              @RequestParam String platType) {
        List<PlatformVo> platformVos = platformService.platformList(scenarioEditId, null);
        Set<String> platformNames = platformVos.stream().map(PlatformVo::getName).collect(Collectors.toSet());
        String genName = platformService.getGenName(platformNames, platType);
        return Result.success(genName);
    }

    /**
     * 新增平台
     */
    @ApiOperation(value = "新增平台", notes = "新增平台")
    @PostMapping("/add")
    public Result<String> add(@Validated @RequestBody PlatformAddForm data) {
        platformService.savePlatform(data);

//        Map<String, Object> map = new HashMap<>();
//        map.put("name", data.getName());
//        ScenarioEditWs.broadcastEvent(data.getScenarioEditId(), ScenarioEditWs.Event.of(ScenarioEditWs.EventType.PLATFORM_NEW, JsonObjectUtil.toJsonString(map)));

        return Result.success("新增成功");
    }

    /**
     * 新增平台(从模型库)
     */
    @ApiOperation(value = "新增平台(从模型库)", notes = "新增平台(从模型库)")
    @PostMapping("/add-from-library")
    public Result<String> addFromLibrary(@Validated @RequestBody PlatformAddForm data) {
        platformService.savePlatformFromLibrary(data);
        return Result.success("新增成功");
    }

    /**
     * 复制平台
     */
    @ApiOperation(value = "复制平台", notes = "复制平台")
    @PostMapping("/copy")
    public Result<String> add(@Validated @RequestBody PlatformCopyRequest request) {
        platformService.copyPlatform(request);
        return Result.success("复制成功");
    }

    /**
     * 根据平台名称删除平台
     */
    @ApiOperation(value = "根据平台名称删除平台", notes = "根据平台名称删除平台")
    @PostMapping("/delete")
    public Result<String> deleteByPlatformName(@Validated @RequestBody PlatformDeletePara para) {
        platformService.deleteByPlatformName(para);

//        Map<String, Object> map = new HashMap<>();
//        map.put("name", para.getPlatformName());
//        ScenarioEditWs.broadcastEvent(para.getScenarioEditId(), ScenarioEditWs.Event.of(ScenarioEditWs.EventType.PLATFORM_DELETE, JsonObjectUtil.toJsonString(map)));

        return Result.success("删除成功");
    }


    /**
     * 查询想定平台列表
     */
    @ApiOperation(value = "查询想定平台列表", notes = "查询想定平台列表")
    @PostMapping("/list/{scenarioId}")
    public Result<List<PlatformVo>> list(@RequestParam String scenarioEditId,
                                         @PathVariable String scenarioId,
                                         @Validated @RequestBody(required = false) PlatformListPara para) {
        return Result.success(platformService.platformList(scenarioEditId, para));
    }

    /**
     * 获取可被分配路径的平台名字列表
     */
    @ApiOperation(value = "获取可被分配路径的平台名字列表", notes = "获取可被分配路径的平台名字列表")
    @PostMapping("/getPlatsWithMover")
    public Result<List<String>> getPlatsWithMover(@RequestParam String scenarioEditId) {
        int nativeId = ScenarioCacheUtil.getNativeId(scenarioEditId);
        String res = ScenarioNativeUtil.getInstance().GetPlatsWithMover(nativeId);
        List<String> names = LibResultUtil.handleList(res, String.class);
        return Result.success(names);
    }


    /**
     * 查询单个平台
     */
    @ApiOperation(value = "查询单个平台", notes = "查询单个平台")
    @GetMapping("/platformInfo")
    public Result<PlatformVo> platformInfo(@RequestParam String scenarioEditId,
                                           @RequestParam String platformName) {
        return Result.success(platformService.getSinglePlatform(scenarioEditId, platformName));
    }

    /**
     * 编辑平台参数
     */
    @ApiOperation(value = "编辑平台参数", notes = "编辑平台参数")
    @PostMapping("/editPlatformParams")
    public Result<String> editPlatformParams(@Validated @RequestBody EditPlatformParamPara editPara) {
        platformService.editPlatformParams(editPara);
        return Result.success("修改成功");
    }


    /**
     * 获取平台所有组件和参数
     */
    @ApiOperation(value = "获取平台所有组件和参数", notes = "获取平台所有组件和参数")
    @PostMapping("/getPlatformAndParameters")
    public Result<PlatformDetailVo> getPlatformAndParameters(@Valid @RequestBody PlatformDetailPara para) {
        return Result.success(platformService.getPlatformAndParameters(para));
    }

    /**
     * 修改平台组件参数（仅处理器脚本变量）
     */
    @ApiOperation(value = "修改平台组件参数（仅处理器脚本变量）", notes = "修改平台组件参数（仅处理器脚本变量）")
    @PostMapping("/editPlatComponentScriptVar")
    public Result<String> editComponent(@Valid @RequestBody EditPlatformComponentPara para) {
        platformService.editPlatformComponentScriptVar(para);
        return Result.success("编辑成功");
    }

    /**
     * 修改平台组件参数（非处理器脚本变量）
     */
    @ApiOperation(value = "修改平台组件参数（非处理器脚本变量）", notes = "修改平台组件参数（非处理器脚本变量）")
    @PostMapping("/editPlatComponent")
    public Result<String> editPlatComponent(@Valid @RequestBody EditPlatformComponentPara para) {
        platformService.editPlatformComponent(para);
        return Result.success("编辑成功");
    }


    /**
     * 平台组件管理-获取组件信息
     */
    @ApiOperation(value = "平台组件管理-获取组件信息", notes = "平台组件管理-获取组件信息")
    @PostMapping("/getPlatComponentManagerInfo")
    public Result<JsonNode> getPlatComponentManagerInfo(@Valid @RequestBody GetPlatComponentManagerInfoPara para) {
        JsonNode node = platformService.getPlatComponentManagerInfo(para);
        return Result.success(node);
    }


    /**
     * 获取平台类型组件管理信息
     */
    @ApiOperation(value = "获取平台类型组件管理信息", notes = "获取平台类型组件管理信息")
    @PostMapping("/getPlatTypeComponentManagerInfo")
    public Result<JsonNode> getPlatTypeComponentManagerInfo(@Valid @RequestBody GetPlatTypeComponentManagerInfoPara para) {
        JsonNode node = platformService.getPlatTypeComponentManagerInfo(para);
        return Result.success(node);
    }


    /**
     * 平台组件管理-获取组件类型列表
     */
    @ApiOperation(value = "平台组件管理-获取组件类型列表", notes = "平台组件管理-获取组件类型列表")
    @PostMapping("/getManagerCompntTypeList")
    public Result<JsonNode> getManagerCompntTypeList(@Valid @RequestBody GetManagerCompntTypeListPara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().GetManagerCompntTypeList(nativeId, para.getPlatName());
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }

    /**
     * 获取平台或类型父类型
     */
    @ApiOperation(value = "获取平台或类型父类型", notes = "获取平台或类型父类型")
    @PostMapping("/getPlatOrTypeParents")
    public Result<JsonNode> getPlatOrTypeParents(@Valid @RequestBody GetPlatOrTypeParentsPara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().GetPlatOrTypeParents(nativeId, JacksonUtil.toJsonStr(para));
        JsonNode node = LibResultUtil.handleObject(res, JsonNode.class);
        return Result.success(node);
    }

    /**
     * 平台组件管理，设置平台或平台类型的相关属性
     */
    @ApiOperation(value = "平台组件管理，设置平台或平台类型的相关属性", notes = "平台组件管理，设置平台或平台类型的相关属性")
    @PostMapping("/setPlatOrTypeAttr")
    public Result<String> setPlatOrTypeAttr(@Valid @RequestBody SetPlatOrTypeAttrPara para) {
        int nativeId = ScenarioCacheUtil.getNativeId(para.getScenarioEditId());
        String res = ScenarioNativeUtil.getInstance().SetPlatOrTypeAttr(nativeId, JacksonUtil.toJsonStr(para));
        LibResultUtil.validate(res);
        return Result.success("设置成功");
    }


    /**
     * 兵力部署传感器探测罩所需数据
     */
    @ApiOperation(value = "兵力部署传感器探测罩所需数据", notes = "兵力部署传感器探测罩所需数据")
    @PostMapping("/getPlatSensorParam")
    public Result<JsonNode> getPlatSensorParam(@Valid @RequestBody GetPlatSensorParamReq para) {
        JsonNode node = platformService.getPlatSensorParam(para);
        return Result.success(node);
    }

    /**
     * 兵力部署传感器探测罩所需数据（所有平台）
     */
    @ApiOperation(value = "兵力部署传感器探测罩所需数据（所有平台）", notes = "兵力部署传感器探测罩所需数据（所有平台）")
    @PostMapping("/getAllPlatSensorParam")
    public Result<JsonNode> getAllPlatSensorParam(@Valid @RequestBody GetAllPlatSensorParamReq para) {
        JsonNode node = platformService.getAllPlatSensorParam(para);
        return Result.success(node);
    }

    /**
     * 获取平台传感器探测参数
     */
    @ApiOperation(value = "获取平台传感器探测参数", notes = "获取平台传感器探测参数")
    @PostMapping("/getPlatSensorDetectParam")
    public Result<JsonNode> getSensorDetectParam(@Valid @RequestBody GetPlatSensorDetectParamReq para) {
        JsonNode node = platformService.getPlatSensorDetectParam(para);
        return Result.success(node);
    }

    /**
     * 为平台或平台类型添加组件
     */
    @ApiOperation(value = "为平台或平台类型添加组件", notes = "为平台或平台类型添加组件")
    @PostMapping("/addPlatOrTypeComponent")
    public Result<String> addPlatOrTypeComponent(@Valid @RequestBody AddPlatOrTypeComponentPara para) {
        platformService.addPlatOrTypeComponent(para);

//        para.setScenarioEditId(null);
//        para.setComponent(null);
//        ScenarioEditWs.broadcastEvent(para.getScenarioEditId(), ScenarioEditWs.Event.of(ScenarioEditWs.EventType.PLATFORM_OR_TYPE_COMPONENT_ADD, JsonObjectUtil.toJsonString(para)));

        return Result.success("成功");
    }

    /**
     * 为平台或平台类型删除组件
     */
    @ApiOperation(value = "为平台或平台类型删除组件", notes = "为平台或平台类型删除组件")
    @PostMapping("/deletePlatOrTypeComponent")
    public Result<String> deletePlatOrTypeComponent(@Valid @RequestBody DeletePlatOrTypeComponentPara para) {
        platformService.deletePlatOrTypeComponent(para);

//        para.setScenarioEditId(null);
//        para.setComponentType(null);
//        para.setComponentName(null);
//        ScenarioEditWs.broadcastEvent(para.getScenarioEditId(), ScenarioEditWs.Event.of(ScenarioEditWs.EventType.PLATFORM_OR_TYPE_COMPONENT_DELETE, JsonObjectUtil.toJsonString(para)));


        return Result.success("成功");
    }


    /**
     * 编辑平台或平台类型组件
     */
    @ApiOperation(value = "编辑平台或平台类型组件", notes = "编辑平台或平台类型组件")
    @PostMapping("/editPlatOrTypeComponent")
    public Result<String> editPlatOrTypeComponent(@Valid @RequestBody EditPlatOrTypeComponentPara para) {
        platformService.editPlatOrTypeComponent(para);

        // 去掉多余信息
//        para.setScenarioEditId(null);
//        para.setComponent(null);
//        ScenarioEditWs.broadcastEvent(para.getScenarioEditId(), ScenarioEditWs.Event.of(ScenarioEditWs.EventType.PLATFORM_OR_TYPE_COMPONENT_EDIT, JsonObjectUtil.toJsonString(para)));

        return Result.success("成功");
    }

    @ApiOperation(value = "获取想定所有平台的发射机", notes = "获取想定所有平台的发射机")
    @GetMapping("/getScenarioXmtrParametersTree")
    public Result<List<TreeUtil.Node<JsonNode>>> getScenarioXmtrParametersTree(
            @RequestParam String scenarioEditId,
            @RequestParam(required = false, defaultValue = "false") @ApiParam("是否包含接收机") Boolean hasXmtr) {
        List<TreeUtil.Node<JsonNode>> node = platformService.getScenarioXmtrParametersTree(scenarioEditId, hasXmtr);
        return Result.success(node);
    }


    @ApiOperation(value = "获取辐射源轨迹", notes = "获取辐射源轨迹")
    @PostMapping("/GetScenarioXmtrPosWithTimelineList")
    public Result<List<JsonNode>> GetScenarioXmtrPosWithTimelineList(@Valid @RequestBody GetScenarioXmtrPosWithTimelineListPara para) {
        List<JsonNode> node = platformService.GetScenarioXmtrPosWithTimelineList(para);
        return Result.success(node);
    }

    @ApiOperation(value = "创建等效平台模型", notes = "创建等效平台模型")
    @PostMapping("/create-equivalent-platform")
    public Result<?> createEquivalentPlatform(@Valid @RequestBody EquivalentPlatformCreateRequest request) {
        platformService.createEquivalentPlatform(request);
        return Result.success();
    }

    @ApiOperation(value = "删除等效平台模型", notes = "删除等效平台模型")
    @PostMapping("/remove-equivalent-platform")
    public Result<?> removeEquivalentPlatform(@Valid @RequestBody EquivalentPlatformRemoveRequest request) {
        platformService.removeEquivalentPlatform(request);
        return Result.success();
    }

}
