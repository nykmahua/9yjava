package com.vire.code.evaluate.controller;

import com.vire.code.evaluate.entity.vo.DataSetInfoVo;
import com.vire.code.evaluate.entity.vo.TroopTreeVo;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.service.IDataSetInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * <p>
 * 数据集信息 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@RestController
@Api(tags = "数据集信息管理接口", value = "数据集信息管理接口")
@RequestMapping("/data-set-info")
public class DataSetInfoController {

    @Autowired
    private IDataSetInfoService dataSetInfoService;

    @GetMapping("/troopTree")
    @ApiOperation("获取数据集下的兵力树")
    public Result<List<TroopTreeVo>> troopTree(@RequestParam Integer dataSetId) {
        List<TroopTreeVo> list = dataSetInfoService.troopTree(dataSetId);
        return Result.success(list);
    }

    @GetMapping("/getAll")
    @ApiOperation("获取所有数据集")
    public Result<List<DataSetInfoVo>> getAll() {
        List<DataSetInfoVo> list = dataSetInfoService.getAll();
        return Result.success(list);
    }

}
