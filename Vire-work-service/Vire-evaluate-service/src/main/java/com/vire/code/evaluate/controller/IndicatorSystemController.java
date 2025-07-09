package com.vire.code.evaluate.controller;

import com.vire.code.evaluate.entity.form.IndicatorSystemAddForm;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.service.IIndicatorSystemService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;


/**
 * <p>
 * 指标体系表 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@RestController
@Api(tags = "指标体系管理接口", value = "指标体系管理接口")
@RequestMapping("/indicator-system")
public class IndicatorSystemController {

    @Autowired
    private IIndicatorSystemService systemService;


    @PostMapping("/add")
    @ApiOperation(value = "新增指标体系")
    public Result<?> add(@Valid @RequestBody IndicatorSystemAddForm para) {
        boolean ok = systemService.add(para);
        if (ok) {
            return Result.success("ok");
        }
        return Result.fail("保存失败");
    }

    @PostMapping("/copy/{id}")
    @ApiOperation(value = "复制指标体系")
    public Result<?> copy(@PathVariable Integer id) {
        boolean ok = systemService.copy(id);
        if (ok) {
            return Result.success("ok");
        }
        return Result.fail("保存失败");
    }


    @PostMapping("/deleteById/{id}")
    @ApiOperation(value = "根据id删除指标体系")
    public Result<?> deleteById(@PathVariable Integer id) {
        boolean ok = systemService.deleteIndicatorSystemById(id);
        if (ok) {
            return Result.success("ok");
        }
        return Result.fail("删除失败");
    }

    @PostMapping("/deleteByIds")
    @ApiOperation(value = "根据ids批量删除指标体系")
    public Result<?> deleteById(@RequestBody List<Integer> ids) {
        if (ObjectUtils.isEmpty(ids)) {
            return Result.fail("请检查参数");
        }

        for (Integer id : ids) {
            systemService.deleteIndicatorSystemById(id);
        }
        return Result.success();
    }

    @GetMapping("/exportXml")
    @ApiOperation("导出结果为xml文件")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "指标体系id", required = true),
    })
    public void exportXml(@RequestParam Integer id, HttpServletResponse response) {
        systemService.exportXml(id, response);
    }

    @PostMapping("/importXml")
    @ApiOperation("导出结果为xml文件")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "指标体系分类id", required = true),
    })
    public Result<?> importXml(@RequestParam Integer id, MultipartFile file) {
        systemService.importXml(id, file);
        return Result.success();
    }

}
