package com.vire.code.evaluate.controller;

import com.vire.code.evaluate.entity.model.DataItemInfo;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.service.IDataItemInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 评估数据项信息 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@RestController
@Api(tags = "评估数据项信息管理接口", value = "评估数据项信息管理接口")
@RequestMapping("/data-item-info")
public class DataItemInfoController {
    @Autowired
    private IDataItemInfoService itemInfoService;

    @GetMapping("/getAll")
    @ApiOperation("获取数据项列表")
    public Result<List<DataItemInfo>> getAll() {
        List<DataItemInfo> list = itemInfoService.list();
        return Result.success(list);
    }

    @PostMapping("/addDataItemInfo")
    @ApiOperation("添加数据项列表")
    public Result<String> addDataItemInfo(DataItemInfo info) {
        return itemInfoService.addDataItemInfo(info);
    }

    @GetMapping("/updataItemInfo")
    @ApiOperation("修改数据项列表")
    public Result<String> updataItemInfo(DataItemInfo info) {
        return itemInfoService.updataItemInfo(info);
    }

    @PostMapping("/deleteDataItem")
    @ApiOperation("删除参数")
    public Result<String> deleteDataItemById(@RequestParam String id) {
        try {
            return itemInfoService.deleteDataItemById(id);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

}
