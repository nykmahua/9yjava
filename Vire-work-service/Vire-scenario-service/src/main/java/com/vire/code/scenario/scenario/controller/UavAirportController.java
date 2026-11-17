package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.UavAirportForm;
import com.vire.code.scenario.scenario.entity.form.UavAirportPointsForm;
import com.vire.code.scenario.scenario.entity.vo.UavAirportVO;
import com.vire.code.scenario.scenario.service.impl.UavAirportService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/uav-airport")
@Api(tags = "无人机机场管理")
public class UavAirportController {
    private final UavAirportService service;

    public UavAirportController(UavAirportService service) {
        this.service = service;
    }

    @GetMapping
    @ApiOperation("机场列表（含点位）")
    public Result<List<UavAirportVO>> list() {
        return Result.success(service.list());
    }

    @GetMapping("/{id}")
    @ApiOperation("机场详情")
    public Result<UavAirportVO> get(@PathVariable("id") String id) {
        return Result.success(service.get(id));
    }

    @PostMapping
    @ApiOperation("新建机场")
    public Result<UavAirportVO> create(@RequestBody UavAirportForm form) {
        return Result.success(service.create(form));
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除机场及其部署点位")
    public Result<Void> delete(@PathVariable("id") String id) {
        service.delete(id);
        return Result.success();
    }

    @PutMapping("/{id}/points")
    @ApiOperation("事务保存机场全部点位，未提交的点位删除")
    public Result<UavAirportVO> savePoints(@PathVariable("id") String id, @RequestBody UavAirportPointsForm form) {
        return Result.success(service.savePoints(id, form));
    }

}
