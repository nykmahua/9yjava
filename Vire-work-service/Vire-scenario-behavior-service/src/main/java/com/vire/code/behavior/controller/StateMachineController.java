package com.vire.code.behavior.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.behavior.entity.form.BehaviorAtomicUpdateForm;
import com.vire.code.behavior.entity.form.BehaviorCategoryAddForm;
import com.vire.code.behavior.entity.form.BehaviorCategoryEditForm;
import com.vire.code.behavior.entity.form.BehaviorCategoryQueryForm;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/behavior/atomicStateNode")
@Api(value = "状态机行为节点", tags = "状态机行为节点")
@Slf4j
public class StateMachineController {


    @Autowired
    private BehaviorCategoryService behaviorCategoryService;

    @Autowired
    private MAtomicActionService mAtomicActionService;

    //----------------------状态机-------------------------

    @ApiOperation(value = "状态机动作节点树（列表）", notes = "状态机原子节点树列表")
    @PostMapping("/stateNodeList")
    public Result<List<BehaviorCategoryVo>> modelActivityDiagram(@Validated @RequestBody BehaviorCategoryQueryForm queryForm) {
        queryForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name());
        List<BehaviorCategoryVo> treeList = behaviorCategoryService.tree(queryForm);
        return Result.success(treeList);
    }

    @ApiOperation(value = "新增状态机动作节点（分组）")
    @PostMapping("/addState")
    public Result<?> addActivityDiagram(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name());
        atomicAdd(addForm);
        return Result.success();
    }

    @ApiOperation(value = "编辑状态机动作节点（分组）")
    @PostMapping("/editState")
    public Result<?> editActivityDiagram(@Validated @RequestBody BehaviorCategoryEditForm editForm) {
        editForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name());
        behaviorCategoryService.editCategory(editForm);
        return Result.success();
    }

    @ApiOperation(value = "修改状态机动作节点（脚本）")
    @PostMapping("/updateStateScript")
    public Result<?> updateActivityScript(@Validated @RequestBody BehaviorAtomicUpdateForm atomicAddForm) {
        BehaviorCategoryAddForm addForm = new BehaviorCategoryAddForm();
        BeanUtil.copyProperties(atomicAddForm, addForm);
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name());
        //修改脚本
        updateScript(atomicAddForm.getId(), atomicAddForm.getText(), addForm, "activity_" + UuidUtil.uuid() +".txt");
        return Result.success();
    }

    @ApiOperation(value = "新增状态机动作节点（脚本）")
    @PostMapping("/addStateScript")
    public Result<?> addActivityScript(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name());

        // 校验名称
        String checkName = behaviorCategoryService.checkName("新增活动图动作节点", addForm.getType(), addForm.getNodeType());
        MultipartFile file = textToMultipartFile("# File content\n" +
                "\n" +
                "name " + checkName, "activity_" + UuidUtil.uuid() + ".txt");
        addForm.setFile(file);

        addForm.setName(checkName);
        addForm.setActionName(checkName);
        atomicAdd(addForm);
        return Result.success();
    }

    @ApiOperation(value = "新增状态机条件节点树（列表）", notes = "活动图条件节点树列表")
    @PostMapping("/stateCondition")
    public Result<List<BehaviorCategoryVo>> activityDiagramCondition(@Validated @RequestBody BehaviorCategoryQueryForm queryForm) {
        queryForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name());
        List<BehaviorCategoryVo> treeList = behaviorCategoryService.tree(queryForm);
        return Result.success(treeList);
    }

    @ApiOperation(value = "修改状态机条件节点")
    @PostMapping("/updateStateCondition")
    public Result<?> updateAtomicCondition(@Validated @RequestBody BehaviorAtomicUpdateForm atomicAddForm) {
        BehaviorCategoryAddForm addForm = new BehaviorCategoryAddForm();
        BeanUtil.copyProperties(atomicAddForm, addForm);
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name());
        //修改脚本
        updateScript(atomicAddForm.getId(), atomicAddForm.getText(), addForm, "state_condition_" + UuidUtil.uuid() +".txt");
        return Result.success();
    }

    @ApiOperation(value = "新增状态机条件节点")
    @PostMapping("/addStateCondition")
    public Result<?> addAtomicCondition(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name());
        // 校验名称
        String checkName = behaviorCategoryService.checkName("新增状态机条件节点", addForm.getType(), addForm.getNodeType());
        MultipartFile file = textToMultipartFile("# File content\n" +
                "\n" +
                "name " + checkName, "state_condition_" + UuidUtil.uuid() + ".txt");
        addForm.setFile(file);

        addForm.setName(checkName);
        addForm.setActionName(checkName);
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

    public MultipartFile textToMultipartFile(String text, String fileName) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        return new MockMultipartFile("fileArr", fileName, "text/plain", bytes);
    }

    private void updateScript(Long atomicId, String text, BehaviorCategoryAddForm addForm, String fileFinalName) {
        // 赋值文件处理器
        List<MultipartFile> files = new ArrayList<>();
        MultipartFile multipartFile = textToMultipartFile(text, fileFinalName);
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
            behaviorCategoryService.updateAtomic(atomicId, addForm);
        }
    }
}
