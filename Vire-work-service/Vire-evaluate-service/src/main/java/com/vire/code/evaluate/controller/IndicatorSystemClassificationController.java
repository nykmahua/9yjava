package com.vire.code.evaluate.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationAddForm;
import com.vire.code.evaluate.entity.form.IndicatorSystemClassificationMoveForm;
import com.vire.code.evaluate.entity.model.IndicatorSystem;
import com.vire.code.evaluate.entity.model.IndicatorSystemClassification;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.model.IndicatorSystemClassificationTarget;
import com.vire.code.evaluate.entity.vo.IndicatorSystemClassificationVo;
import com.vire.code.evaluate.service.IIndicatorSystemClassificationService;
import com.vire.code.evaluate.service.IIndicatorSystemService;
import com.vire.code.user_auth_starter.annotation.NoLogin;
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
import java.util.Map;

/**
 * <p>
 * 指标体系分类信息表 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@RestController
@Api(tags = "指标体系分类信息表管理接口", value = "指标体系分类信息表管理接口")
@RequestMapping("/indicator-system-classification")
public class IndicatorSystemClassificationController {

    @Autowired
    private IIndicatorSystemClassificationService classificationService;

    @Autowired
    private IIndicatorSystemService indicatorSystemService;

    @Autowired
    private IIndicatorSystemService systemService;



    @PostMapping("/add")
    @ApiOperation("新增指标体系分类")
    public Result<?> add(@Valid @RequestBody IndicatorSystemClassificationAddForm para) {
        classificationService.add(para);
        return Result.success();
    }

    @PostMapping("/move2Classification")
    @ApiOperation("移动指标体系或分类到其他分类")
    public Result<?> moveClassification(@Valid @RequestBody IndicatorSystemClassificationMoveForm para) {
        classificationService.moveClassification(para);
        return Result.success();
    }

    @PostMapping("/deleteById/{id}")
    @ApiOperation("根据id删除体系分类")
    public Result<?> deleteById(@PathVariable Integer id) {
        //子级 deleteIndicatorSystemById
        LambdaQueryWrapper<IndicatorSystem> eq = new QueryWrapper<IndicatorSystem>().lambda()
                .eq(IndicatorSystem::getClassificationId, id);
        List<IndicatorSystem> systems = indicatorSystemService.list(eq);
        for (int i = 0; i < systems.size(); i++) {
            IndicatorSystem indicatorSystem = systems.get(i);
            systemService.deleteIndicatorSystemById(indicatorSystem.getId());
        }
        classificationService.removeById(id);
        return Result.success();
    }


    @GetMapping("/listAll")
    @ApiOperation(value = "指标评估体系分类列表")
    public Result<List<IndicatorSystemClassification>> listAll() {
        List<IndicatorSystemClassification> list = classificationService.list();
        return Result.success(list);
    }


    @GetMapping("/listAllByTree")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "key", value = "搜索关键字")
    })
    @ApiOperation(value = "指标评估体系分类列表树，可搜索")
    public Result<?> listAllByTree(@RequestParam(required = false) String key) {
        Map<String, Object> map = classificationService.listAllByTree(key);
        return Result.success(map);
    }


    @PostMapping("/updateClassification")
    @ApiOperation("修改体系分类")
    public Result<String> updateClassification(@RequestBody IndicatorSystemClassification addForm) {
        addForm.setUserId(LoginUtil.currentUserId());
        classificationService.updateById(addForm);
        return Result.success();
    }

    @PostMapping("/updateIndicatorSystem")
    @ApiOperation("修改体系分类")
    public Result<String> updateIndicatorSystem(@RequestBody IndicatorSystem addForm) {
        addForm.setUserId(LoginUtil.currentUserId());
        indicatorSystemService.updateById(addForm);
        return Result.success();
    }

    @PostMapping("/importIndicatorSystem")
    @ApiOperation("导入指标体系模板")
    public Result importIndicatorSystem(@RequestParam(value = "file") MultipartFile file) {
        indicatorSystemService.importIndicatorSystem(file);
        return Result.success();
    }

    @ApiOperation("导出指标体系模板")
    @GetMapping("/exportIndicatorSystem")
    public Result exportIndicatorSystem(@RequestParam Integer classId, HttpServletResponse response) {
        indicatorSystemService.exportIndicatorSystem(classId, response);
        return Result.success();
    }
}
