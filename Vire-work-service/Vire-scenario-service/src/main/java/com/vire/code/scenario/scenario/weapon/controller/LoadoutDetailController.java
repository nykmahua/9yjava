package com.vire.code.scenario.scenario.weapon.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.weapon.entity.LoadoutDetail;
import com.vire.code.scenario.scenario.weapon.service.ILoadoutDetailService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 挂载点controller
 * 提供主武器管理和挂载点
 */
@Slf4j
@RestController
@RequestMapping("/loadoutDetail")
@Api(tags = "挂载点")
public class LoadoutDetailController {


    @Autowired
    private ILoadoutDetailService loadoutDetailService;

    /**
     * 创建挂载方案
     *
     * @param dtos 创建挂载点请求参数
     * @return 创建成功的挂载方案
     */
    @PostMapping("/create")
    @ApiOperation(value = "创建挂载点", notes = "为主武器创建新的挂载点")
    public Result createLoadoutDetail(
             @RequestBody List<LoadoutDetail> dtos) {
        log.info("接收到创建挂载方案请求: {}", dtos);
        loadoutDetailService.createLoadoutDetail(dtos);
        return Result.success();
    }

    /**
     * 更新挂载方案
     *
     * @param dto      更新信息
     * @return 更新后的挂载方案
     */
    @PostMapping("/update}")
    @ApiOperation(value = "更新挂载点", notes = "更新挂载点的基本信息和挂载配置")
    public Result updateLoadoutDetail(
            @RequestBody LoadoutDetail dto) {
        log.info("接收到更新挂载方案请求:, dto={}", dto);
        loadoutDetailService.updateLoadoutDetail(dto);
        return Result.success();
    }

    /**
     * 删除挂载方案
     *
     * @param detailIds 方案ID
     * @return 操作结果
     */
    @GetMapping("/delete")
    @ApiOperation(value = "删除挂载点", notes = "删除指定的挂载点")
    public Result deleteLoadoutDetail(
            @ApiParam(value = "挂载点ID", required = true)  String detailIds) {
        log.info("接收到删除挂载点请求: detailId={}", detailIds);
        loadoutDetailService.deleteLoadoutDetail(detailIds);
        return Result.success();
    }

    /**
     * 查询挂载方案
     *
     * @return 操作结果
     */
    @GetMapping("/list")
    @ApiOperation(value = "查询挂载点", notes = "查询指定的挂载点")
    public Result<List<LoadoutDetail>> findLoadoutDetail(@RequestBody LoadoutDetail dto) {
        return Result.success(loadoutDetailService.findLoadoutDetail(dto));
    }


}
