package com.vire.code.behavior.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.behavior.entity.form.BehaviorCategoryAddForm;
import com.vire.code.behavior.entity.form.BehaviorCategoryEditForm;
import com.vire.code.behavior.entity.form.BehaviorCategoryQueryForm;
import com.vire.code.behavior.entity.vo.BehaviorCategoryVo;
import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import com.vire.code.behavior.enums.BehaviorCategoryNodeTypeEnum;
import com.vire.code.behavior.service.BehaviorCategoryService;
import com.vire.code.behavior.service.master.MAtomicActionService;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    @Autowired
    private MAtomicActionService mAtomicActionService;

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
        atomicAdd(addForm);
        return Result.success();
    }

    private void atomicAdd(BehaviorCategoryAddForm addForm) {
        List<MultipartFile> files = addForm.getFiles();
        if (CollectionUtil.isNotEmpty(files)) {
            for (MultipartFile file : files) {
                BehaviorCategoryAddForm behaviorCategoryAddForm = BeanUtil.copyProperties(addForm, BehaviorCategoryAddForm.class);

                JSONObject dataObject = mAtomicActionService.parseFile(file);

                String minioPath = dataObject.getString("minioPath");
                String parserBehavior = dataObject.getString("parserBehavior");
                JSONObject jsonObject = JSON.parseObject(parserBehavior);
                String nodeChineseName = jsonObject.getString("nodeChineseName");
                String nodeDesc = jsonObject.getString("nodeDesc");
                String fileName = jsonObject.getString("fileName");

                behaviorCategoryAddForm.setName(nodeChineseName);
                behaviorCategoryAddForm.setActionName(nodeChineseName);

                behaviorCategoryAddForm.setDesc(nodeDesc);
                behaviorCategoryAddForm.setActionDesc(nodeDesc);

                behaviorCategoryAddForm.setFileName(fileName);
                behaviorCategoryAddForm.setJson(parserBehavior);
                behaviorCategoryAddForm.setMinioPath(minioPath);

                Integer nodeType = jsonObject.getInteger("nodeType");
                if (BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name().equals(addForm.getType()) && BehaviorCategoryNodeTypeEnum.DATA.name().equals(addForm.getNodeType())) {
                    if (nodeType == 8) {
                        throw new ServiceException(String.format("%s文件为条件节点文件", fileName));
                    }
                }

                if (BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name().equals(addForm.getType()) && BehaviorCategoryNodeTypeEnum.DATA.name().equals(addForm.getNodeType())) {
                    if (nodeType != 8) {
                        throw new ServiceException(String.format("%s文件为条件原子节点文件", fileName));
                    }
                }

                behaviorCategoryService.addCategory(behaviorCategoryAddForm);
            }
        } else {
            behaviorCategoryService.addCategory(addForm);
        }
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
        atomicAdd(addForm);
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
