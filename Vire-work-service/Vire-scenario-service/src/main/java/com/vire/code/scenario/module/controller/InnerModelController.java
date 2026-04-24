package com.vire.code.scenario.module.controller;

import cn.hutool.core.util.ObjectUtil;
import com.vire.code.base.entity.vo.ModelLibraryVO;
import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.module.entity.model.ModelLibrary;
import com.vire.code.scenario.module.service.IInnerModelService;
import com.vire.code.scenario.module.service.IModelLibraryService;
import com.vire.code.scenario.module.service.IParaModuleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/inner-model")
@Api(tags = "模型库-内部使用", value = "模型库-内部使用")
public class InnerModelController {

    @Resource
    private IInnerModelService innerModelService;

    @Resource
    private IModelLibraryService modelLibraryService;

    @Resource
    private IParaModuleService paraModuleService;

    @GetMapping
    @ApiOperation(value = "获取所有模型数据")
    public Result<ModelVO> list() {
        return Result.success(innerModelService.getModelAll());
    }

    @GetMapping("/get-model-library-path")
    public Result<String> selectModelLibraryPath(@RequestParam(value = "modelName") String modelName) {
        ModelLibrary modelLibrary = modelLibraryService.getModuleLibraryByName(modelName);
        if (ObjectUtil.isNull(modelLibrary)) {
            throw new ServiceException("模型库不存在");
        }
        return Result.success(modelLibrary.getLocalPath());
    }

    @GetMapping("/get-model-script-path")
    public Result<String> getModelScriptPath(@RequestParam String libraryName, @RequestParam String name) {
        String path = paraModuleService.getEntryFileByName(libraryName, name);
        return Result.success(path);
    }

    @GetMapping("/select-all-model")
    Result<List<ModelLibraryVO>> selectAllModel(@RequestParam(value = "modelName") String modelName) {
        return Result.success(innerModelService.selectAllModel(modelName));
    }

}
