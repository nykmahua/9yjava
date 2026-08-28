package com.vire.code.scenario.scenario.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.ZoneAddByGridReq;
import com.vire.code.scenario.scenario.entity.form.ZoneDeleteReq;
import com.vire.code.scenario.scenario.service.IZoneService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 区域
 * </p>
 *
 * @author vire
 * @date 2024-05-11 09:52:09
 */
@RestController
@Api(tags = "区域", value = "区域")
@RequestMapping("/zone")
public class ZoneController {

    @Autowired
    private IZoneService zoneService;

    /**
     * 获取全局区域信息
     */
    @ApiOperation(value = "获取全局区域信息", notes = "获取全局区域信息")
    @GetMapping("/getGlobalZoneInfo")
    public Result<JsonNode> getRouteInfo(@RequestParam String scenarioEditId,
                                         @RequestParam(required = false) Long scenarioId) {
        JsonNode zoneList = zoneService.getGlobalZoneInfo(scenarioEditId, scenarioId);
        return Result.success(zoneList);
    }


    /**
     * 获取所有平台区域信息
     */
    @ApiOperation(value = "获取所有平台区域信息", notes = "获取所有平台自己的区域信息")
    @GetMapping("/getLocalZoneInfo")
    public Result<JsonNode> getLocalZoneInfo(@RequestParam String scenarioEditId,
                                             @RequestParam(required = false) Long scenarioId) {
        JsonNode zoneList = zoneService.getLocalZoneInfo(scenarioEditId, scenarioId);
        return Result.success(zoneList);
    }

    /**
     * 添加区域
     *
     * @param scenarioEditId
     * @param addZonePara    添加区域的参数, 数据格式如下
     * @return
     */
    @ApiOperation(value = "添加区域", notes = "添加区域")
    @PostMapping("/addZone")
    public Result<?> addZoneInfo(@RequestParam String scenarioEditId, @RequestBody JsonNode addZonePara) {
        zoneService.addZoneInfo(scenarioEditId, addZonePara);
        return Result.success();
    }

    /**
     * 通过网格添加区域
     *
     * @param scenarioEditId
     * @param addByGridReq    添加区域的参数, 数据格式如下
     * @return
     */
    @ApiOperation(value = "通过网格添加区域", notes = "通过网格添加区域")
    @PostMapping("/addZoneByGrid")
    public Result<?> addZoneByGrid(@RequestParam String scenarioEditId, @RequestBody @Validated ZoneAddByGridReq addByGridReq) {
        zoneService.addZoneByGrid(scenarioEditId, addByGridReq);
        return Result.success();
    }

    @ApiOperation(value = "编辑区域", notes = "编辑区域")
    @PostMapping("/updateZone")
    public Result<?> editZoneInfo(@RequestParam String scenarioEditId, @RequestBody JsonNode editZonePara) {
        zoneService.editZoneInfo(scenarioEditId, editZonePara);
        return Result.success();
    }


    /**
     * 删除区域
     *
     * @param scenarioEditId 想定编辑ID
     * @param deleteZonePara 删除区域的参数信息, 包括zoneName, reference_platform
     * @return
     */
    @ApiOperation(value = "删除区域", notes = "删除区域")
    @PostMapping("/delete")
    public Result<?> deleteZoneInfo(@RequestParam String scenarioEditId, @RequestBody @Validated ZoneDeleteReq deleteZonePara) {
        zoneService.deleteZoneInfo(scenarioEditId, deleteZonePara);
        return Result.success();
    }

    @ApiOperation(value = "批量删除区域", notes = "批量删除区域")
    @PostMapping("/deleteBatch")
    public Result<?> deleteZoneInfo(@RequestParam String scenarioEditId, @RequestBody @Validated List<ZoneDeleteReq> deleteZoneParaBatch) {
        zoneService.deleteZoneInfoBatch(scenarioEditId, deleteZoneParaBatch);
        return Result.success();
    }

    /**
     * 通过网格添加区域
     *
     * @param scenarioEditId
     * @param addByGridReq    添加区域的参数, 数据格式如下
     * @return
     */
    @ApiOperation(value = "按等级划分网格", notes = "按等级划分网格")
    @PostMapping("/addGridInfo")
    public Result<?> addGridInfo(@RequestParam String scenarioEditId, @RequestBody @Validated ZoneAddByGridReq addByGridReq) {
        zoneService.addGridInfo(scenarioEditId, addByGridReq);
        return Result.success();
    }
}
