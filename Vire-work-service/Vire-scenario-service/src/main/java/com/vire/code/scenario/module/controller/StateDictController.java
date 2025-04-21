package com.vire.code.scenario.module.controller;

import com.vire.code.scenario.module.entity.convert.IStateDictConvert;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.vo.StateDictVo;
import com.vire.code.scenario.module.service.IStateDictService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author vire
 * @date 2024-03-28 16:31:37
 */
@RestController
@RequestMapping("/state-dict")
@Api(value = "国别", tags = "国别管理接口")
public class StateDictController {
    @Autowired
    IStateDictConvert iStateDictConvert;
    @Autowired
    IStateDictService stateDictService;

    @ApiOperation(value = "查询国别", notes = "查询国别")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @GetMapping("/list")
    public Result<List<StateDictVo>> list() {
        return Result.success(iStateDictConvert.sourceToTarget(stateDictService.list()));
    }
}
