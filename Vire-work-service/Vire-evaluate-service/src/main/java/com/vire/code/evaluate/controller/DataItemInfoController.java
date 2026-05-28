package com.vire.code.evaluate.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.model.DataItemInfo;
import com.vire.code.evaluate.entity.model.IndicatorInfo;
import com.vire.code.evaluate.entity.model.OperatorInfo;
import com.vire.code.evaluate.service.IDataItemInfoService;
import com.vire.code.evaluate.service.IIndicatorInfoService;
import com.vire.code.evaluate.service.IOperatorInfoService;
import com.vire.code.exception.ServiceException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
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

    @Autowired
    private IIndicatorInfoService indicatorInfoService;

    @Autowired
    private IOperatorInfoService iOperatorInfoService;

    @GetMapping("/getAll")
    @ApiOperation("获取数据项列表")
    public Result<List<DataItemInfo>> getAll(@RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<DataItemInfo> query = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            query.like(DataItemInfo::getName, keyword).
                    or().like(DataItemInfo::getEnglishName, keyword);
        }
        List<DataItemInfo> list = itemInfoService.list(query);
        return Result.success(list);
    }

    @PostMapping("/addDataItemInfo")
    @ApiOperation("添加数据项列表")
    public Result<?> addDataItemInfo(@RequestBody DataItemInfo info) {
        itemInfoService.addDataItemInfo(info);
        return Result.success();
    }

    @PostMapping("/updataItemInfo")
    @ApiOperation("修改数据项列表")
    public Result<String> updataItemInfo(@RequestBody DataItemInfo info) {
        return itemInfoService.updataItemInfo(info);
    }

    @GetMapping("/deleteDataItem")
    @ApiOperation("删除参数")
    public Result<String> deleteDataItemById(@RequestParam String id) {
        DataItemInfo byId = itemInfoService.getById(id);

        //删除时判断ee_operator_info表中是否有原数据
        List<OperatorInfo> list = iOperatorInfoService.list();
        for (OperatorInfo info : list) {
            String data = info.getData();
            String s = byId.getId().toString();
            if (StrUtils.isNotBlank(data) && data.contains(s)) {
                throw new ServiceException("与指标关联暂不支持删除");
            }
        }

        itemInfoService.removeById(id);

        return Result.success();
    }

    @PostMapping("/deleteDataItems")
    @ApiOperation("删除参数")
    public Result<String> deleteDataItemByIds(@RequestBody List<String> ids) {
        for (String id : ids) {
            DataItemInfo byId = itemInfoService.getById(id);
            IndicatorInfo one = indicatorInfoService.getOne(new LambdaQueryWrapper<IndicatorInfo>().eq(IndicatorInfo::getName, byId.getName()));
            if (ObjectUtils.isEmpty(one)) {
                itemInfoService.removeById(id);
            } else {
                return Result.fail("与指标关联暂不支持删除");
            }
        }
        return Result.success();
    }

}
