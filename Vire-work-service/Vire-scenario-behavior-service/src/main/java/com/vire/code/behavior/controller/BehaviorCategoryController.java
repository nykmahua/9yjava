package com.vire.code.behavior.controller;

import com.vire.code.behavior.entity.form.*;
import com.vire.code.behavior.entity.model.BehaviorCategory;
import com.vire.code.behavior.entity.vo.BehaviorCategoryVo;
import com.vire.code.behavior.entity.dto.BehaviorCategoryDTO;
import com.vire.code.behavior.enums.BehaviorCategoryDataTypeEnum;
import com.vire.code.behavior.service.BehaviorCategoryService;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author vire
 * @date 2024-03-21 16:07:07
 */
@RestController
@RequestMapping("/behavior/category")
@Api(value = "行为库", tags = "行为库")
@Slf4j
public class BehaviorCategoryController {

    @Autowired
    private BehaviorCategoryService behaviorCategoryService;

    @ApiOperation(value = "分类树", notes = "分类树")
    @PostMapping("/tree")
    public Result<List<BehaviorCategoryVo>> modelTree(@Validated @RequestBody BehaviorCategoryQueryForm queryForm) {
        queryForm.setType(BehaviorCategoryDataTypeEnum.BEHAVIOR.name());
        List<BehaviorCategoryVo> treeList = behaviorCategoryService.tree(queryForm);
        return Result.success(treeList);
    }

    @ApiOperation(value = "添加分类")
    @PostMapping("/add")
    public Result<?> addCategory(@Validated @RequestBody BehaviorCategoryAddForm addForm) {
        addForm.setType(BehaviorCategoryDataTypeEnum.BEHAVIOR.name());
        if (StringUtils.isBlank(addForm.getName())) {
            throw new ServiceException("名称不能为空");
        }

        behaviorCategoryService.addCategory(addForm);
        return Result.success();
    }

    @ApiOperation(value = "编辑分类")
    @PostMapping("/edit")
    public Result<?> editCategory(@Validated @RequestBody BehaviorCategoryEditForm editForm) {
        editForm.setType(BehaviorCategoryDataTypeEnum.BEHAVIOR.name());
        behaviorCategoryService.editCategory(editForm);
        return Result.success();
    }

    @ApiOperation(value = "删除分类")
    @DeleteMapping("/del")
    public Result<?> delCategory(@RequestParam("id") Long id) {
        behaviorCategoryService.delCategory(id);
        return Result.success();
    }

    @ApiOperation(value = "上传行为树")
    @PostMapping("/upload")
    public Result<?> uploadBehaviorTree(@RequestParam("parentId") Long parentId,
                                        @RequestParam(value = "label", required = false) String label,
                                        @RequestParam MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        if (StringUtils.isBlank(originalFilename)) {
            throw new ServiceException("上传的文件文件名为空");
        }
        if (!originalFilename.endsWith(".zip")) {
            throw new ServiceException("不支持的文件类型, 请选择zip文件上传");
        }
        behaviorCategoryService.uploadBehaviorTree(parentId, label, file);
        return Result.success();
    }

    @ApiOperation(value = "批量上传行为树")
    @PostMapping("/upload-batch")
    public Result<?> uploadBatchBehaviorTree(@RequestParam("parentId") Long parentId,
                                        @RequestParam(value = "label", required = false) String label,
                                        @RequestParam(value = "files") MultipartFile[] files) {
        behaviorCategoryService.uploadBatchBehaviorTree(parentId, label, files);
        return Result.success();
    }

    @ApiOperation(value = "编辑行为树")
    @PostMapping("/edit-behavior-tree")
    public Result<?> editBehaviorTree(@Validated @RequestBody BehaviorTreeScriptEditForm form) {
        behaviorCategoryService.editBehaviorTree(form);
        return Result.success();
    }

    @ApiOperation(value = "编辑状态机")
    @PostMapping("/edit-state-machine")
    public Result<?> editStateTreeMachine(@Validated @RequestBody BehaviorTreeScriptEditForm form) {
        behaviorCategoryService.editBehaviorTree(form);
        return Result.success();
    }

    @ApiOperation(value = "编辑行为树和名称")
    @PostMapping("/edit-behavior-treeAndName")
    public Result<?> editBehaviorTreeAndName(@RequestBody BehaviorTreeScriptEditNameForm form) {
        behaviorCategoryService.editBehaviorTreeAndName(form);
        return Result.success();
    }

    @ApiOperation(value = "修改标签")
    @PostMapping("/modify-tags")
    public Result<?> modifyTags(@RequestBody BehaviorCategoryTagModifyRequest request) {
        behaviorCategoryService.modifyTags(request);
        return Result.success();
    }

    @ApiOperation(value = "导出行为树")
    @PostMapping("/export")
    public Result<?> export(@RequestBody BehaviorTreeScriptExportForm exportForm, HttpServletResponse response) {
        behaviorCategoryService.export(exportForm, response);
        return Result.success();
    }

    @ApiOperation(value = "获取行为Map")
    @GetMapping("/select-behavior-map")
    public Result<Map<Long, BehaviorCategoryDTO>> selectMapBehaviorByIdList(@RequestParam(value = "behaviorIdList") List<Long> behaviorIdList) throws IOException {
        return Result.success(behaviorCategoryService.selectMapBehaviorByIdList(behaviorIdList));
    }

    @ApiOperation(value = "获取行为详情")
    @GetMapping("/get-info")
    public Result<BehaviorCategory> getInfo(@RequestParam(value = "id")Long behaviorId) {
        return Result.success(behaviorCategoryService.getById(behaviorId));
    }

    @ApiOperation(value = "获取行为详情")
    @GetMapping("/get-by-name")
    public Result<BehaviorCategoryDTO> getByName(@RequestParam(value = "name")String name) throws IOException {
        return Result.success(behaviorCategoryService.getByName(name));
    }
}
