package com.vire.code.evaluate.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationAddForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationMoveForm;
import com.vire.code.evaluate.entity.model.IndicatorSystemClassificationTarget;
import com.vire.code.evaluate.entity.vo.IndicatorSystemClassificationVo;
import com.vire.code.evaluate.entity.vo.IndicatorSystemVo;
import com.vire.code.evaluate.service.IIndicatorSystemClassificationTargetService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.rmi.ServerException;
import java.util.List;
import java.util.Map;


@RestController
@Api(tags = "指标体系分类信息表管理接口", value = "指标体系分类信息表管理接口")
@RequestMapping("/indicator-system-classification-targat")
public class IndicatorSystemClassificationTargetController {

    @Autowired
    private IIndicatorSystemClassificationTargetService classificationService;

    @PostMapping("/add")
    @ApiOperation("新增指标体系分类")
    public Result<?> add(@Valid @RequestBody IndicatorSystemClassificationAddForm para) {
        boolean ok = classificationService.add(para);
        if (ok) {
            return Result.success("ok");
        }
        return Result.fail("保存失败");
    }

    @PostMapping("/deleteById/{id}")
    @ApiOperation("根据id删除体系分类")
    public Result<?> deleteById(@PathVariable Integer id) {
        boolean ok = classificationService.removeById(id);
        if (ok) {
            return Result.success("ok");
        }
        return Result.fail("删除失败");
    }

    @GetMapping("/listAll")
    @ApiOperation(value = "指标评估体系分类列表")
    public Result<List<IndicatorSystemClassificationTarget>> listAll() {
        List<IndicatorSystemClassificationTarget> list = classificationService.list();
        return Result.success(list);
    }

    @PostMapping("/updateClassification")
    @ApiOperation(value = "修改指标评估体系分类信息")
    public Result<String> updateClassification(@RequestBody IndicatorSystemClassificationVo indicatorSystemVo) {
        try {

            if (ObjectUtils.isEmpty(indicatorSystemVo.getId()) || "0".equals(indicatorSystemVo.getId()))
                throw new ServerException("id不能为空");

            IndicatorSystemClassificationTarget indicatorSystem = new IndicatorSystemClassificationTarget();
            BeanUtils.copyProperties(indicatorSystemVo, indicatorSystem);

            classificationService.updateById(indicatorSystem);
            return Result.success("修改成功！");
        } catch (Exception e) {
            return Result.fail("修改失败，" + e.getMessage());
        }
    }

/*    @GetMapping("/listAllByTree")
    @ApiImplicitParams({@ApiImplicitParam(name = "key", value = "搜索关键字")})
    @ApiOperation(value = "指标评估体系分类列表树，可搜索")
    public Result<?> listAllByTree(@RequestParam(required = false) String key) {
        Map<String, Object> map = classificationService.listAllByTree(key);
        return Result.success(map);
    }*/


}
