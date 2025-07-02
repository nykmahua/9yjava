package com.vire.code.scenario.module.controller;

import cn.hutool.core.lang.UUID;
import com.vire.code.base.config.GlobalConst;
import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import com.vire.code.exception.BaseException;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.form.ModelCategoryUpdateForm;
import com.vire.code.scenario.module.entity.form.ModelCategoryAddForm;
import com.vire.code.scenario.module.entity.form.ModelCategoryVisibilityForm;
import com.vire.code.scenario.module.entity.form.ModelTreeForm;
import com.vire.code.scenario.module.entity.model.ModelCategoryForm;
import com.vire.code.scenario.module.entity.vo.ModelCategoryFormTreeVo;
import com.vire.code.scenario.module.entity.vo.ModelCategoryFormVo;
import com.vire.code.scenario.module.entity.vo.para.ParaModuleVo;
import com.vire.code.scenario.module.enums.SubmodulesEnum;
import com.vire.code.scenario.module.service.IModelCategoryFormService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author vire
 * @date 2024-03-21 16:07:07
 */
@RestController
@RequestMapping("/model-category-form")
@Api(value = "模型分类", tags = "模型分类")
@Slf4j
public class ModelCategoryFormController {

    @Autowired
    IModelCategoryFormService modelCategoryFormService;

    @ApiOperation(value = "获取模型库最顶级的体系分类")
    @GetMapping("/topCategory")
    public Result<ModelCategoryForm> topCategory(@RequestParam("libraryId") Long libraryId) {
        return Result.success(modelCategoryFormService.topCategory(libraryId));
    }

    @ApiOperation(value = "模型树", notes = "模型类型树")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/modelTree")
    public Result<List<ModelCategoryFormTreeVo>> modelTree(@Valid @RequestBody ModelTreeForm modelTreeForm) {
        List<ModelCategoryFormTreeVo> treeList = modelCategoryFormService.modelTree(modelTreeForm);
        return Result.success(treeList);
    }

    @ApiOperation(value = "模型名称映射", notes = "模型名称映射")
    @GetMapping("/categoryTypeMap")
    public Result<Map<String, Object>> categoryTypeMap() {
        return Result.success(modelCategoryFormService.categoryMap());
    }

    @ApiOperation(value = "查询最后一级分类的模型", notes = "查询最后一级分类的模型")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/getModelsByLastCategory/{categoryId}")
    public Result<List<ParaModuleVo>> getModelsByLastCategory(@PathVariable Long categoryId) {
        List<ParaModuleVo> Vos = modelCategoryFormService.getModelsByLastCategory(categoryId);
        return Result.success(Vos);
    }

    @ApiOperation(value = "模型分类树", notes = "模型分类树")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/modelCategoryTree")
    public Result<List<ModelCategoryFormTreeVo>> modelCategoryTree(@Valid @RequestBody ModelTreeForm modelTreeForm, HttpServletResponse response) {
        List<ModelCategoryFormTreeVo> treeList = modelCategoryFormService.modelCategoryTree(modelTreeForm);
        response.addHeader(GlobalConst.ROUTE_RANDOM_ID, UUID.fastUUID().toString(true));
        return Result.success(treeList);
    }

    @ApiOperation(value = "组件的模型树", notes = "组件的模型树")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @GetMapping("/modelTreeSubmodules/new/{type}/{libraryId}")
    public Result<List<ModelCategoryFormTreeVo>> modelTreeSubmodules(@PathVariable String type, @PathVariable Long libraryId) {
        String engineCategoryName = SubmodulesEnum.getSubmodulesEnumName(type);
        if (Objects.isNull(engineCategoryName)) {
            throw new BaseException(SystemErrorType.ARGUMENT_NOT_VALID, "type传参错误,找不到对应枚举");
        }

        // 找出categoryName对应的id
        ModelCategoryForm candidate = modelCategoryFormService.findCategory(libraryId, null, engineCategoryName, 2L);
        if (Objects.isNull(candidate)) {
            throw new ServiceException("未找到对应的模型分类");
        }

        ModelTreeForm modelTreeForm = new ModelTreeForm();
        modelTreeForm.setTopId(candidate.getCategoryId());
        modelTreeForm.setLibraryId(libraryId);
        List<ModelCategoryFormTreeVo> treeList = modelCategoryFormService.modelTree(modelTreeForm);
        return Result.success(treeList);
    }

    @ApiOperation(value = "查询同一父类id下类别", notes = "查询同一父类id下类型")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/findByParentId/{parentId}")
    public Result<List<ModelCategoryFormVo>> findByParentId(@PathVariable Long parentId) {
        List<ModelCategoryFormVo> categoryFormVos = modelCategoryFormService.findByParentId(parentId);
        return Result.success(categoryFormVos);
    }

    /**
     * 获取所有的平台模型分类下的分类
     */
    @ApiOperation(value = "模型的所有类型", notes = "模型的所有类型")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @GetMapping("/findAllModelType")
    public Result<List<ModelCategoryFormVo>> findAllModelType(@RequestParam("libraryId") Long libraryId) {
        List<ModelCategoryFormVo> categoryFormVos = modelCategoryFormService.findAllModelType(libraryId);
        return Result.success(categoryFormVos);
    }

    @ApiOperation(value = "添加模型体系分类")
    @PostMapping("/add")
    public Result<?> add(@RequestBody @Validated ModelCategoryAddForm addForm) {
        modelCategoryFormService.add(addForm);
        return Result.success();
    }

    @ApiOperation(value = "修改模型体系分类")
    @PostMapping("/update")
    public Result<?> update(@RequestBody @Validated ModelCategoryUpdateForm updateForm) {
        modelCategoryFormService.update(updateForm.getId(), updateForm.getCategoryName());
        return Result.success();
    }

    @ApiOperation(value = "删除模型体系分类")
    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam("id") Long id) {
        modelCategoryFormService.delete(id);
        return Result.success();
    }

    @ApiOperation(value = "改变分类的显/隐")
    @PostMapping(value = "/changeVisibility")
    public Result<?> changeVisibility(@RequestBody @Validated ModelCategoryVisibilityForm updateForm) {
        modelCategoryFormService.changeVisibility(updateForm);
        return Result.success();
    }

    @ApiOperation(value = "模型树-按国别显示", notes = "模型类型树")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/modelTreeCountry")
    public Result<List<ModelCategoryFormTreeVo>> modelTreeCountry(@Valid @RequestBody ModelTreeForm modelTreeForm) {
        List<ModelCategoryFormTreeVo> treeList = modelCategoryFormService.modelTreeCountry(modelTreeForm);
        return Result.success(treeList);
    }

}
