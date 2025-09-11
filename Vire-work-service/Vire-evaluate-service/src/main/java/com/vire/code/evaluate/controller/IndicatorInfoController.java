package com.vire.code.evaluate.controller;

import com.vire.code.evaluate.entity.model.IndicatorInfo;
import com.vire.code.evaluate.entity.vo.IndicatorInfoVo;
import com.vire.code.evaluate.entity.form.IndicatorInfoAddForm;
import com.vire.code.evaluate.entity.form.IndicatorInfoEditForm;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.service.IIndicatorInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 指标信息 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@RestController
@Api(tags = "指标信息管理接口", value = "指标信息管理接口")
@RequestMapping("/indicator-info")
public class IndicatorInfoController {

    @Autowired
    private IIndicatorInfoService indicatorInfoService;

    @GetMapping("/getAll")
    @ApiOperation("根据名称搜索指标")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "key", value = "搜索关键字")
    })
    public Result<List<IndicatorInfoVo>> getAll(@RequestParam(required = false) Integer level, @RequestParam(required = false) String key) {
        List<IndicatorInfoVo> list = indicatorInfoService.getAll(level, key);
        return Result.success(list);
    }

    @PostMapping("/add")
    @ApiOperation("新增指标信息")
    public Result<IndicatorInfo> add(@Valid @RequestBody IndicatorInfoAddForm para) {
        IndicatorInfo indicator = indicatorInfoService.addIndicator(para);
        return Result.success(indicator);
    }

    @PostMapping("/addName")
    @ApiOperation("新增指标名称")
    public Result<String> addName(@Valid @RequestBody IndicatorInfoAddForm para) {
        indicatorInfoService.addName(para);
        return Result.success("ok");
    }

    @PostMapping("/edit")
    @ApiOperation("编辑指标信息")
    public Result<String> edit(@Valid @RequestBody IndicatorInfoEditForm para) {
        indicatorInfoService.editIndicator(para);
        return Result.success("ok");
    }

    @PostMapping("/editTarget")
    @ApiOperation("编辑指标信息")
    public Result<String> editTarget(@Valid @RequestBody IndicatorInfoEditForm para) {
        indicatorInfoService.editIndicatorTarget(para);
        return Result.success("ok");
    }

    @GetMapping("/detailById")
    @ApiOperation("指标信息详情")
    public Result<IndicatorInfoVo> detailById(@RequestParam Integer id) {
        IndicatorInfoVo vo = indicatorInfoService.detailById(id);
        return Result.success(vo);
    }

    @PostMapping("/deleteById/{id}")
    @ApiOperation("删除指标信息")
    public Result<String> deleteById(@PathVariable Integer id) {
        indicatorInfoService.deleteIndicator(id);
        return Result.success("ok");
    }

    @PostMapping("/deleteByIds")
    @ApiOperation("批量删除指标信息")
    public Result<String> deleteById(@RequestBody List<Integer> ids) {
        try {
            if (ObjectUtils.isEmpty(ids)) {
                return Result.fail("请检查参数信息");
            }
            for (Integer id : ids) {
                indicatorInfoService.deleteIndicator(id);
            }
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
        return Result.success();
    }

}
