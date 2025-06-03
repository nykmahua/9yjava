package com.vire.code.behavior.controller;

import com.vire.code.behavior.entity.form.BehaviorCategoryAddForm;
import com.vire.code.behavior.entity.form.BehaviorCategoryEditForm;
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
@RequestMapping("/behavior/atomicBehaviorNode")
@Api(value = "原子行为节点", tags = "原子行为节点")
@Slf4j
public class AtomicBehaviorNodeController {

    @Autowired
    private BehaviorCategoryService behaviorCategoryService;

    @ApiOperation(value = "原子行为节点树", notes = "原子行为节点树")
    @PostMapping("/tree")
    public Result<List<BehaviorCategoryVo>> modelTree(@Validated @RequestBody BehaviorCategoryQueryForm queryForm) {
        queryForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name());
        List<BehaviorCategoryVo> treeList = behaviorCategoryService.tree(queryForm);
        return Result.success(treeList);
    }

    @ApiOperation(value = "添加原子行为节点")
    @PostMapping("/add")
    public Result<?> addCategory(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name());
        behaviorCategoryService.addCategory(addForm);
        return Result.success();
    }

    @ApiOperation(value = "编辑原子行为节点")
    @PostMapping("/edit")
    public Result<?> editCategory(@Validated @RequestBody BehaviorCategoryEditForm editForm) {
        editForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name());
        behaviorCategoryService.editCategory(editForm);
        return Result.success();
    }

    @ApiOperation(value = "删除原子行为/条件节点")
    @DeleteMapping("/del")
    public Result<?> delCategory(@RequestParam("id") Long id) {
        behaviorCategoryService.delCategory(id);
        return Result.success();
    }

    @ApiOperation(value = "添加原子条件节点")
    @PostMapping("/conditionAdd")
    public Result<?> conditionAdd(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name());
        behaviorCategoryService.addCategory(addForm);
        return Result.success();
    }

    @ApiOperation(value = "原子条件节点树", notes = "原子条件节点树")
    @PostMapping("/conditionTree")
    public Result<List<BehaviorCategoryVo>> conditionTree(@Validated @RequestBody BehaviorCategoryQueryForm queryForm) {
        queryForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name());
        List<BehaviorCategoryVo> treeList = behaviorCategoryService.tree(queryForm);
        return Result.success(treeList);
    }

    @ApiOperation(value = "编辑原子条件节点")
    @PostMapping("/conditionEdit")
    public Result<?> conditionEdit(@Validated @RequestBody BehaviorCategoryEditForm editForm) {
        editForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name());
        behaviorCategoryService.editCategory(editForm);
        return Result.success();
    }
}
