package com.vire.code.evaluate.controller;

import com.vire.code.base.common.ResultPage;
import com.vire.code.base.utils.CommonUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.evaluate.entity.excel.EvaluateDataImport;
import com.vire.code.evaluate.entity.form.IndicatorDataRelationAddForm;
import com.vire.code.evaluate.entity.vo.ModuleVo;
import com.vire.code.evaluate.exceptionhandler.EeServiceException;
import com.vire.code.evaluate.service.IIndicatorDataRelationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * <p>
 * 指标-评估数据关联 前端控制器
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@RestController
@Api(tags = "指标-评估数据关联管理接口", value = "指标-评估数据关联管理接口")
@RequestMapping("/indicator-data-relation")
public class IndicatorDataRelationController {
    @Autowired
    private IIndicatorDataRelationService dataRelationService;

    @PostMapping("/saveRelation")
    @ApiOperation("保存平台关联关系")
    public Result<String> saveRelation(@RequestBody @Valid IndicatorDataRelationAddForm addForm) {
        dataRelationService.saveRelation(addForm);
        return Result.success("ok");
    }


    @GetMapping("/queryNodeRelation")
    @ApiOperation("查询节点关联到哪些模型")
    public Result<List<ModuleVo>> queryNodeRelation(@RequestParam Integer configId,
                                                    @RequestParam Integer nodeId) {
        List<ModuleVo> modules = dataRelationService.queryNodeModules(configId, nodeId);
        return Result.success(modules);
    }

    @GetMapping("/queryNodeExternalData")
    @ApiOperation("查询节点关联的外部人工数据")
    public Result<ResultPage<EvaluateDataImport>> queryNodeExternalData(@RequestParam Integer configId,
                                                                        @RequestParam Integer nodeId,
                                                                        @RequestParam(required = false, defaultValue = "1") Integer current,
                                                                        @RequestParam(required = false, defaultValue = "10") Integer size) {
        ResultPage<EvaluateDataImport> data = dataRelationService.queryNodeExternalData(configId, nodeId, current, size);
        return Result.success(data);
    }

    @PostMapping("/importEvaluateDataByExcel")
    @ApiOperation("excel导入外部数据到节点")
    public Result<ResultPage<EvaluateDataImport>> importEvaluateDataByExcel(@RequestParam Integer configId,
                                                                            @RequestParam Integer nodeId,
                                                                            @RequestParam MultipartFile file,
                                                                            @RequestParam(required = false, defaultValue = "1") Long current,
                                                                            @RequestParam(required = false, defaultValue = "10") Long size) throws Exception {
        if (file.isEmpty()) {
            throw new EeServiceException("上传文件不能为空");
        }
        List<EvaluateDataImport> imports = dataRelationService.importEvaluateDataByExcel(configId, nodeId, file);
        ResultPage<EvaluateDataImport> resultPage = ResultPage.fromAllData(current, size, imports);
        return Result.success(resultPage);
    }

    @PostMapping("/convertEvtToExcel")
    @ApiOperation("从 Evt 文件中提取指标")
    public void covertEvtToExcel(@RequestParam MultipartFile file, HttpServletResponse response) throws IOException {
        if (file.isEmpty()) {
            throw new EeServiceException("上传文件不能为空");
        }
        try (InputStream is = file.getInputStream(); OutputStream os = response.getOutputStream()) {
            CommonUtil.setHeaderFileName(response, "指标数据.xlsx");
            dataRelationService.covertEvtToExcel(is, os);
        }
    }

}
