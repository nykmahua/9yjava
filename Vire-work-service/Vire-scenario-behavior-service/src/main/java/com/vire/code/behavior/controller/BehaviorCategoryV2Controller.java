package com.vire.code.behavior.controller;

import com.vire.code.behavior.entity.form.behavior.BehaviorCategoryEditRequest;
import com.vire.code.behavior.service.IBehaviorCategoryService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.UnsupportedEncodingException;

@Slf4j
@RestController
@RequestMapping("/behavior/category/v2")
@Api(value = "行为库-新", tags = "行为库-新")
@Validated
public class BehaviorCategoryV2Controller {

    @Resource
    private IBehaviorCategoryService behaviorCategoryService;

    @PutMapping
    @ApiOperation(value = "修改行为树")
    public Result<?> update(@Valid @RequestBody BehaviorCategoryEditRequest editRequest) {
        behaviorCategoryService.update(editRequest);
        return Result.success();
    }

    @PostMapping("/download")
    @ApiOperation(value = "下载行为树脚本")
    public void download(@RequestParam(value = "id") Long id, HttpServletResponse response) throws UnsupportedEncodingException {
        behaviorCategoryService.download(id,response);
    }
}
