package com.vire.code.scenario.scenario.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.*;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelDeleteRequest;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelEditRequest;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelSaveRequest;
import com.vire.code.scenario.scenario.entity.form.map.label.MapLabelSearchRequest;
import com.vire.code.scenario.scenario.service.IMapLabelService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.io.IOException;

/**
 * <p>
 * 地图标注表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-02 09:55:24
 */
@RestController
@Api(tags = "地图标注表服务", value = "地图标注表服务")
@RequestMapping("/map-label")
@Validated
public class MapLabelController {

    @Resource
    private IMapLabelService mapLabelService;

    @GetMapping
    @ApiOperation(value = "获取地图标注表列表")
    public Result<JSONArray> list(MapLabelSearchRequest searchRequest) {
        JSONArray mapLabelList = mapLabelService.list(searchRequest);
        return Result.success(mapLabelList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取地图标注表")
    public Result<JSONObject> getInfo(@ApiParam(value = "地图标注表ID") @RequestParam(value = "id") String id,@RequestParam(value = "scenarioEditId") String scenarioEditId) {
        JSONObject mapLabel = mapLabelService.getInfo(id,scenarioEditId);
        return Result.success(mapLabel);
    }

    @PostMapping
    @ApiOperation(value = "创建地图标注表")
    public Result<?> create(@Valid @RequestBody MapLabelSaveRequest saveRequest) throws IOException {
        mapLabelService.create(saveRequest);
        return Result.success();
    }

    @PutMapping
    @ApiOperation(value = "修改地图标注表")
    public Result<?> update(@Valid @RequestBody MapLabelEditRequest editRequest) throws IOException {
        mapLabelService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除地图标注表")
    public Result<?> delete(@Valid @RequestBody MapLabelDeleteRequest deleteRequest) throws IOException {
        mapLabelService.delete(deleteRequest);
        return Result.success();
    }
}
