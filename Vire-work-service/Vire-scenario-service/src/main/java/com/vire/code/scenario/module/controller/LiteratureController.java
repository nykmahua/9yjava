package com.vire.code.scenario.module.controller;


import com.vire.code.base.feign.entity.vo.MinioFileCommonVo;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.literature.LiteratureUpdateRequest;
import com.vire.code.scenario.module.entity.vo.literature.LiteratureRelevanceVO;
import com.vire.code.scenario.module.service.IModelLiteratureMapService;
import com.vire.code.scenario.module.service.IResourceService;
import com.vire.code.scenario.scenario.consts.Constants;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@Api(tags = "文献服务", value = "文献服务")
@RequestMapping("/literature")
public class LiteratureController {

    @Resource
    private IModelLiteratureMapService modelLiteratureMapService;

    @Resource
    private IResourceService resourceService;

    @GetMapping("/get-relevance-model")
    @ApiOperation(value = "获取文献关联模型")
    public Result<List<LiteratureRelevanceVO>> getRelevanceModel(@ApiParam(value = "文献ID") @RequestParam(value = "literatureId") Long literatureId) {
        return Result.success(modelLiteratureMapService.getRelevanceModel(literatureId));
    }

    @ApiOperation(value = "编辑文献")
    @PutMapping(value = "/update-literature")
    public Result<?> updateLiterature(@Valid LiteratureUpdateRequest request) {
        resourceService.updateLiterature(request);
        return Result.success();
    }


}
