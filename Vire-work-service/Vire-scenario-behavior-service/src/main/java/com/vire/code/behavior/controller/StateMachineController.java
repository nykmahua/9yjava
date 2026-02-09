package com.vire.code.behavior.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.vire.code.base.minio.MinioConfig;
import com.vire.code.behavior.entity.form.BehaviorAtomicUpdateForm;
import com.vire.code.behavior.entity.form.BehaviorCategoryAddForm;
import com.vire.code.behavior.entity.form.BehaviorCategoryEditForm;
import com.vire.code.behavior.entity.form.BehaviorCategoryQueryForm;
import com.vire.code.behavior.entity.model.model.MAtomicActionDo;
import com.vire.code.behavior.entity.vo.BehaviorCategoryVo;
import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import com.vire.code.behavior.service.BehaviorCategoryService;
import com.vire.code.behavior.service.master.MAtomicActionService;
import com.vire.code.behavior.utils.FileUtils;
import com.vire.code.behavior.utils.LocalCacheUtil;
import com.vire.code.behavior.utils.MinioUtils;
import com.vire.code.behavior.utils.NativeDllLoadUtil;
import com.vire.code.entity.vo.Result;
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

import java.io.File;
import java.io.IOException;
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

    @Autowired
    private MinioConfig minioConfig;
    @Autowired
    private MinioUtils minioUtils;
    @Autowired
    private NativeDllLoadUtil dllLoadUtil;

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

        MAtomicActionDo byId = this.mAtomicActionService.getById(atomicAddForm.getId());

        //修改脚本
        updateScript(atomicAddForm.getId(), atomicAddForm.getText(), addForm, byId.getActionName() + ".txt");
        return Result.success();
    }

    @ApiOperation(value = "上传状态机动作节点（脚本）")
    @PostMapping("/uploadStateScript")
    public Result<?> uploadStateScript(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name());

        // 校验名称
//        String checkName = behaviorCategoryService.checkName("新增状态机动作节点", addForm.getType(), addForm.getNodeType());
//
//        addForm.setName(checkName);
//        addForm.setActionName(checkName);
        atomicAdd(addForm);
        return Result.success();
    }

    @ApiOperation(value = "新增状态机动作节点（脚本）")
    @PostMapping("/addStateScript")
    public Result<?> addActivityScript(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name());
        List<MultipartFile> files = new ArrayList<>();

        // 校验名称
        String checkName = behaviorCategoryService.checkName(addForm.getName(), addForm.getType(), addForm.getNodeType());
        if (addForm.getFile() == null) {
            MultipartFile file = textToMultipartFile("# File content\n" +
                    "\n" +
                    "name " + checkName, checkName + ".txt");
            addForm.setFile(file);
            files.add(addForm.getFile());
            addForm.setFiles(files);
        }
        addForm.setName(checkName);
        addForm.setActionName(checkName);
        atomicAdd(addForm);
        return Result.success();
    }

    @ApiOperation(value = "添加状态机条件节点（分组）")
    @PostMapping("/stateConditionAdd")
    public Result<?> conditionAdd(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name());
        atomicAdd(addForm);
        return Result.success();
    }

    @ApiOperation(value = "编辑状态机条件节点（分组）")
    @PostMapping("/stateConditionEdit")
    public Result<?> conditionEdit(@Validated BehaviorCategoryEditForm editForm) {
        editForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name());
        behaviorCategoryService.editCategory(editForm);
        return Result.success();
    }

    @ApiOperation(value = "状态机条件节点树（列表）", notes = "状态机条件节点树列表")
    @PostMapping("/stateCondition")
    public Result<List<BehaviorCategoryVo>> activityDiagramCondition(@Validated @RequestBody BehaviorCategoryQueryForm queryForm) {
        queryForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name());
        List<BehaviorCategoryVo> treeList = behaviorCategoryService.tree(queryForm);
        return Result.success(treeList);
    }

    @ApiOperation(value = "修改状态机条件节点（脚本）")
    @PostMapping("/updateStateCondition")
    public Result<?> updateAtomicCondition(@Validated @RequestBody BehaviorAtomicUpdateForm atomicAddForm) {
        BehaviorCategoryAddForm addForm = new BehaviorCategoryAddForm();
        BeanUtil.copyProperties(atomicAddForm, addForm);
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name());

        MAtomicActionDo byId = this.mAtomicActionService.getById(atomicAddForm.getId());
        //修改脚本
        updateScript(atomicAddForm.getId(), atomicAddForm.getText(), addForm, byId.getActionName() + ".txt");
        return Result.success();
    }

    @ApiOperation(value = "上传状态机条件节点（脚本）")
    @PostMapping("/uploadStateCondition")
    public Result<?> uploadStateCondition(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name());
        // 校验名称
//        String checkName = behaviorCategoryService.checkName("新增状态机条件节点", addForm.getType(), addForm.getNodeType());
//
//        addForm.setName(checkName);
//        addForm.setActionName(checkName);
        atomicAdd(addForm);
        return Result.success();
    }

    @ApiOperation(value = "新增状态机条件节点（脚本）")
    @PostMapping("/addStateCondition")
    public Result<?> addAtomicCondition(@Validated BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name());
        List<MultipartFile> files = new ArrayList<>();
        // 校验名称
        String checkName = behaviorCategoryService.checkName(addForm.getName(), addForm.getType(), addForm.getNodeType());

        if (addForm.getFile() == null) {
            MultipartFile file = textToMultipartFile("# File content\n" +
                    "\n" +
                    "name " + checkName, checkName + ".txt");
            addForm.setFile(file);
            files.add(addForm.getFile());
            addForm.setFiles(files);
        }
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

                JSONObject dataObject = parserStateMachineNodeAndCondition(file, addForm.getType());

                String minioPath = dataObject.getString("minioPath");
                String parserBehavior = dataObject.getString("parserBehavior");
                behaviorCategoryAddForm.setFile(file);
                behaviorCategoryAddForm.setName(file.getOriginalFilename().split("\\.")[0]);
                behaviorCategoryAddForm.setActionName(file.getOriginalFilename().split("\\.")[0]);

                behaviorCategoryAddForm.setFileName(file.getOriginalFilename());
                behaviorCategoryAddForm.setJson(parserBehavior);
                behaviorCategoryAddForm.setMinioPath(minioPath);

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
            JSONObject dataObject = parserStateMachineNodeAndCondition(file, addForm.getType());
            String minioPath = dataObject.getString("minioPath");
            String parserBehavior = dataObject.getString("parserBehavior");
            JSONObject jsonObject = JSON.parseObject(parserBehavior);
            //String nodeChineseName = jsonObject.getString("nodeChineseName");
            //addForm.setName(nodeChineseName);
            //addForm.setActionName(nodeChineseName);
            String nodeDesc = jsonObject.getString("nodeDesc");
            //String fileName = jsonObject.getString("fileName");
            addForm.setName(fileFinalName.split("\\.")[0]);
            addForm.setActionName(fileFinalName.split("\\.")[0]);
            addForm.setDesc(nodeDesc);
            addForm.setActionDesc(nodeDesc);
            addForm.setFileName(fileFinalName);
            addForm.setJson(parserBehavior);
            addForm.setMinioPath(minioPath);
        }

        if ((addForm.getName() == null || addForm.getName().equals(""))
                || (addForm.getActionName() == null || addForm.getActionName().equals(""))) {
            log.info("原子动作名称为空");
        } else {
            // 根据当前id修改原子行为数据
            behaviorCategoryService.updateAtomic(atomicId, addForm);
        }
    }

    public JSONObject parserStateMachineNodeAndCondition(MultipartFile file, String type) {
        JSONObject json = new JSONObject();
        String dir = LocalCacheUtil.actionLocalCachePath();
        String parserBehavior = null;
        try {
            File newFile = FileUtil.newFile(dir + File.separator + file.getOriginalFilename());
            File touch = FileUtil.touch(newFile);
            try {
                file.transferTo(touch);
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (type.equals(BehaviorCategoryDataTypeEnum.STATE_MACHINE_NODE.name())) {
                parserBehavior = dllLoadUtil.parserStateMachineNode(touch.getAbsolutePath());
            } else if (type.equals(BehaviorCategoryDataTypeEnum.STATE_MACHINE_CONDITION.name())) {
                parserBehavior = dllLoadUtil.parserStateMachineConditionNode(touch.getAbsolutePath());
            }

            // 上传minio
            String path = minioUtils.uploadFile(FileUtils.fileToMultipartFile(touch), minioConfig.getBucketNameModel(), FileUtils.randomFileNameByDate());
            path = minioUtils.setModelBucketPath(path);
            json.put("parserBehavior", parserBehavior);
            json.put("minioPath", path);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("解析失败: {}", e);
        }

        return json;
    }

}
