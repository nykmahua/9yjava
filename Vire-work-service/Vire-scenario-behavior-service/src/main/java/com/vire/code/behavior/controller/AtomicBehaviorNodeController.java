package com.vire.code.behavior.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.behavior.entity.form.*;
import com.vire.code.behavior.entity.vo.BehaviorCategoryVo;
import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import com.vire.code.behavior.service.BehaviorCategoryService;
import com.vire.code.behavior.service.master.MAtomicActionService;
import com.vire.code.behavior.utils.UuidUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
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
//                if (BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name().equals(addForm.getType()) && BehaviorCategoryNodeTypeEnum.DATA.name().equals(addForm.getNodeType())) {
//                    if (nodeType == 8) {
//                        throw new ServiceException(String.format("%s文件为条件节点文件", fileName));
//                    }
//                }
//
//                if (BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name().equals(addForm.getType()) && BehaviorCategoryNodeTypeEnum.DATA.name().equals(addForm.getNodeType())) {
//                    if (nodeType != 8) {
//                        throw new ServiceException(String.format("%s文件为条件原子节点文件", fileName));
//                    }
//                }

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

    @ApiOperation(value = "修改原子动作节点")
    @PostMapping("/updateAtomic")
    public Result<?> updateAtomic(@Validated @RequestBody BehaviorAtomicUpdateForm atomicAddForm) {
        BehaviorCategoryAddForm addForm = new BehaviorCategoryAddForm();
        BeanUtil.copyProperties(atomicAddForm, addForm);
        addForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name());

        // 赋值文件处理器
        List<MultipartFile> files = new ArrayList<>();
        MultipartFile multipartFile = textToMultipartFile(atomicAddForm.getText(), "behavior_" + UuidUtil.uuid() +".txt");
        files.add(multipartFile);
        addForm.setFiles(files);
        for (MultipartFile file : files) {
            JSONObject dataObject = mAtomicActionService.parseFile(file);
            String minioPath = dataObject.getString("minioPath");
            String parserBehavior = dataObject.getString("parserBehavior");
            JSONObject jsonObject = JSON.parseObject(parserBehavior);
            String nodeChineseName = jsonObject.getString("nodeChineseName");
            addForm.setName(nodeChineseName);
            addForm.setActionName(nodeChineseName);
            String nodeDesc = jsonObject.getString("nodeDesc");
            String fileName = jsonObject.getString("fileName");
            addForm.setName(nodeChineseName);
            addForm.setActionName(nodeChineseName);
            addForm.setDesc(nodeDesc);
            addForm.setActionDesc(nodeDesc);
            addForm.setFileName(fileName);
            addForm.setJson(parserBehavior);
            addForm.setMinioPath(minioPath);
        }

        if ((addForm.getName().equals("") || addForm.getName() == null)
                || (addForm.getActionName().equals("") || addForm.getActionName() == null)) {
            throw new ServiceException("原子动作名称为空，不可编辑");

        } else {
            // 根据当前id修改原子行为数据
            behaviorCategoryService.updateAtomic(atomicAddForm.getId(), addForm);
        }
        return Result.success();
    }

    @ApiOperation(value = "新增原子动作节点")
    @PostMapping("/addAtomic")
    public Result<?> addAtomic(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_BEHAVIOR_NODE.name());

        // 校验名称
        String checkName = behaviorCategoryService.checkName("新增原子动作节点", addForm.getType(), addForm.getNodeType());
        MultipartFile file = textToMultipartFile("# File content\n" +
                "\n" +
                "name " + checkName, "behavior_" + UuidUtil.uuid() + ".txt");
        addForm.setFile(file);

        addForm.setName(checkName);
        addForm.setActionName(checkName);
        atomicAdd(addForm);
        return Result.success();
    }

    @ApiOperation(value = "修改原子条件节点")
    @PostMapping("/updateAtomicCondition")
    public Result<?> updateAtomicCondition(@Validated @RequestBody BehaviorAtomicUpdateForm atomicAddForm) {
        BehaviorCategoryAddForm addForm = new BehaviorCategoryAddForm();
        BeanUtil.copyProperties(atomicAddForm, addForm);
        addForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name());

        // 赋值文件处理器
        List<MultipartFile> files = new ArrayList<>();
        MultipartFile multipartFile = textToMultipartFile(atomicAddForm.getText(), "condition_" + UuidUtil.uuid() +".txt");
        files.add(multipartFile);
        addForm.setFiles(files);
        for (MultipartFile file : files) {
            JSONObject dataObject = mAtomicActionService.parseFile(file);
            String minioPath = dataObject.getString("minioPath");
            String parserBehavior = dataObject.getString("parserBehavior");
            JSONObject jsonObject = JSON.parseObject(parserBehavior);
            String nodeChineseName = jsonObject.getString("nodeChineseName");
            addForm.setName(nodeChineseName);
            addForm.setActionName(nodeChineseName);
            String nodeDesc = jsonObject.getString("nodeDesc");
            String fileName = jsonObject.getString("fileName");
            addForm.setName(nodeChineseName);
            addForm.setActionName(nodeChineseName);
            addForm.setDesc(nodeDesc);
            addForm.setActionDesc(nodeDesc);
            addForm.setFileName(fileName);
            addForm.setJson(parserBehavior);
            addForm.setMinioPath(minioPath);
        }

        if ((addForm.getName().equals("") || addForm.getName() == null)
                || (addForm.getActionName().equals("") || addForm.getActionName() == null)) {
            throw new ServiceException("原子条件名称为空，不可编辑");

        } else {
            // 根据当前id修改原子行为数据
            behaviorCategoryService.updateAtomic(atomicAddForm.getId(), addForm);
        }
        return Result.success();
    }

    @ApiOperation(value = "新增原子条件节点")
    @PostMapping("/addAtomicCondition")
    public Result<?> addAtomicCondition(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.ATOMIC_CONDITION.name());
        // 校验名称
        String checkName = behaviorCategoryService.checkName("新增原子条件节点", addForm.getType(), addForm.getNodeType());
        MultipartFile file = textToMultipartFile("# File content\n" +
                "\n" +
                "name " + checkName, "condition_" + UuidUtil.uuid() + ".txt");
        addForm.setFile(file);

        addForm.setName(checkName);
        addForm.setActionName(checkName);
        atomicAdd(addForm);
        return Result.success();
    }

    public MultipartFile textToMultipartFile(String text, String fileName) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        return new MockMultipartFile("fileArr", fileName, "text/plain", bytes);
    }


}
