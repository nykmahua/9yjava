package com.vire.code.behavior.controller;

import com.vire.code.behavior.entity.form.BehaviorCategoryAddForm;
import com.vire.code.behavior.entity.form.BehaviorCategoryQueryForm;
import com.vire.code.behavior.entity.vo.BehaviorCategoryVo;
import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import com.vire.code.behavior.service.BehaviorCategoryService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author vire
 * @date 2024-03-21 16:07:07
 */
@RestController
@RequestMapping("/behavior/logicNode")
@Api(value = "逻辑节点", tags = "逻辑节点")
@Slf4j
public class LogicNodeController {

    @Autowired
    private BehaviorCategoryService behaviorCategoryService;

    @ApiOperation(value = "逻辑节点树", notes = "逻辑节点树")
    @PostMapping("/tree")
    public Result<List<BehaviorCategoryVo>> modelTree(@Validated @RequestBody BehaviorCategoryQueryForm queryForm) {
        queryForm.setType(BehaviorCategoryDataTypeEnum.LOGICAL_NODE.name());
        List<BehaviorCategoryVo> treeList = behaviorCategoryService.tree(queryForm);
        return Result.success(treeList);
    }

    @ApiOperation(value = "添加")
    @PostMapping("/add")
    public Result<?> addCategory(@Validated @RequestBody BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.LOGICAL_NODE.name());
        behaviorCategoryService.addCategory(addForm);
        return Result.success();
    }

    @ApiOperation(value = "删除")
    @DeleteMapping("/del")
    public Result<?> delCategory(@RequestParam("id") Long id) {
        behaviorCategoryService.delCategory(id);
        return Result.success();
    }
}
