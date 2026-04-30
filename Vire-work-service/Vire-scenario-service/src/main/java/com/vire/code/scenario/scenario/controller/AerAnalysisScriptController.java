package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.aer.AerAnalysisScriptEditRequest;
import com.vire.code.scenario.scenario.entity.form.aer.AerAnalysisScriptSaveRequest;
import com.vire.code.scenario.scenario.entity.form.aer.AerAnalysisScriptSearchRequest;
import com.vire.code.scenario.scenario.entity.vo.aer.AerAnalysisScriptInfoVO;
import com.vire.code.scenario.scenario.entity.vo.aer.AerAnalysisScriptVO;
import com.vire.code.scenario.scenario.service.IAerAnalysisScriptService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

/**
 * <p>
 * AER解析脚本表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-04-29 09:23:15
 */
@RestController
@Api(tags = "AER解析脚本服务", value = "AER解析脚本服务")
@RequestMapping("/aer-analysis-script")
@Validated
public class AerAnalysisScriptController {

    @Resource
    private IAerAnalysisScriptService aerAnalysisScriptService;

    @GetMapping
    @ApiOperation(value = "获取AER解析脚本列表")
    public Result<List<AerAnalysisScriptVO>> list(AerAnalysisScriptSearchRequest searchRequest) {
        List<AerAnalysisScriptVO> aerAnalysisScriptList = aerAnalysisScriptService.list(searchRequest);
        return Result.success(aerAnalysisScriptList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取AER解析脚本")
    public Result<AerAnalysisScriptInfoVO> getInfo(@ApiParam(value = "AER解析脚本表ID") @RequestParam(value = "id") Long id) {
        AerAnalysisScriptInfoVO aerAnalysisScript = aerAnalysisScriptService.getInfo(id);
        return Result.success(aerAnalysisScript);
    }

    @PostMapping
    @ApiOperation(value = "创建AER解析脚本")
    public Result<Long> create(@Valid @RequestBody AerAnalysisScriptSaveRequest saveRequest) {
        return Result.success( aerAnalysisScriptService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改AER解析脚本表")
    public Result<?> update(@Valid @RequestBody AerAnalysisScriptEditRequest editRequest) {
        aerAnalysisScriptService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除AER解析脚本")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        aerAnalysisScriptService.delete(id);
        return Result.success();
    }

    @PostMapping("/upload")
    @ApiOperation(value = "上传AER解析脚本")
    public Result<?> upload(@RequestParam(value = "scriptName") String scriptName,
                            @RequestParam(value = "")String outputFormat,
                            @RequestParam(value = "file") MultipartFile file,
                            HttpServletResponse response) throws IOException {
        aerAnalysisScriptService.upload(scriptName,outputFormat,file,response);
        return Result.success();
    }

}
