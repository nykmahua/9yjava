package com.vire.code.scenario.scenario.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.service.IZoneService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public Result<JsonNode> getRouteInfo(@RequestParam String scenarioEditId) {
        JsonNode zoneList = zoneService.getGlobalZoneInfo(scenarioEditId);
        return Result.success(zoneList);
    }


    /**
     * 获取所有平台区域信息
     */
    @ApiOperation(value = "获取所有平台区域信息", notes = "获取所有平台自己的区域信息")
    @GetMapping("/getLocalZoneInfo")
    public Result<JsonNode> getLocalZoneInfo(@RequestParam String scenarioEditId) {
        JsonNode zoneList = zoneService.getLocalZoneInfo(scenarioEditId);
        return Result.success(zoneList);
    }
}
