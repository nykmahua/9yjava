package com.vire.code.scenario.core.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.scenario.*;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioComponentVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioPlatformTypeVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.ScenarioVO;
import com.vire.code.scenario.core.service.IScenarioService;
import com.vire.code.scenario.core.service.facade.ScenarioFacade;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 仿真想定表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 09:01:08
 */
@RestController
@Api(tags = "仿真想定表服务", value = "仿真想定表服务")
@RequestMapping("/scenario")
@Validated
public class ScenarioController {

    @Resource
    private IScenarioService scenarioService;

    @Resource
    private ScenarioFacade scenarioFacade;

    @GetMapping
    @ApiOperation(value = "想定列表")
    public Result<List<ScenarioVO>> list(ScenarioSearchForm scenarioSearchForm) {
        return Result.success(scenarioFacade.selectScenarioVOList(scenarioSearchForm));
    }

    @PostMapping
    @ApiOperation(value = "保存想定")
    public Result<ScenarioInfoVO> save(@Valid @RequestBody ScenarioAddForm scenarioAddForm) {
        scenarioAddForm.setIsCase(CommConstants.IS_CASE_NO);
        return Result.success(scenarioFacade.saveScenario(scenarioAddForm));
    }

    @GetMapping("/info")
    @ApiOperation(value = "获取想定详情")
    public Result<ScenarioInfoVO> getInfo(@RequestParam(value = "id") Long scenarioId) {
        return Result.success(scenarioFacade.getInfo(scenarioId));
    }

    @PutMapping
    @ApiOperation(value = "编辑想定")
    public Result<?> edit(@Valid @RequestBody ScenarioEditForm scenarioEditForm) {
        scenarioEditForm.setIsCase(CommConstants.IS_CASE_NO);
        scenarioService.editScenario(scenarioEditForm);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除想定")
    public Result<?> delete(@RequestParam(value = "id")Long scenarioId) {
        scenarioService.deleteScenario(scenarioId);
        return Result.success();
    }

    @PostMapping("/save-as")
    @ApiOperation(value = "另存想定")
    public Result<?> saveAs(@Valid @RequestBody ScenarioSaveAsForm scenarioSaveAsForm) {
        scenarioFacade.saveAs(scenarioSaveAsForm);
        return Result.success();
    }

    @PostMapping("/open")
    @ApiOperation(value = "打开想定")
    public Result<?> open(@Valid @RequestBody ScenarioOpenForm scenarioOpenForm) {
        scenarioService.open(scenarioOpenForm);
        return Result.success();
    }

    @GetMapping("/get-platform-types")
    @ApiOperation(value = "获取想定平台类型")
    public Result<List<ScenarioPlatformTypeVO>> getPlatformTypes(ScenarioGeneralSearchForm scenarioGeneralSearchForm) {
        return Result.success(scenarioService.getPlatformTypes(scenarioGeneralSearchForm));
    }

    @GetMapping("/get-component-list")
    @ApiOperation(value = "获取想定组件列表")
    public Result<Map<String,List<ScenarioComponentVO>>> getComponentList(ScenarioGeneralSearchForm scenarioGeneralSearchForm) {
        return Result.success(scenarioService.getComponentList(scenarioGeneralSearchForm));
    }

    @PostMapping("/import-excel")
    @ApiOperation(value = "导入想定")
    public Result<ScenarioInfoVO> importExcel(@RequestParam(value = "groupId") Long groupId,@RequestParam(value = "file") MultipartFile file) throws IOException {
        return Result.success(scenarioFacade.importExcel(file,groupId));
    }

    @GetMapping("/download")
    @ApiOperation(value = "下载想定")
    @NoLogin
    public void download(@RequestParam(value = "scenarioId")Long scenarioId, HttpServletResponse response) throws IOException {
        scenarioService.download(scenarioId,response);
    }

    @PostMapping("/save-complete-scenario")
    @ApiOperation(value = "保存完整想定")
    public Result<ScenarioInfoVO> saveCompleteScenario(@Valid @RequestBody GenerateScenarioSaveRequest scenarioSaveRequest) {
        return Result.success(scenarioFacade.saveCompleteScenario(scenarioSaveRequest));
    }

    @PostMapping("/dify-analysis")
    @ApiOperation(value = "生成想定")
    public Result<ScenarioInfoVO> analysisDocsDIFY(@Valid @RequestBody AnalysisDIFYRequestForm analysisDIFYRequestForm) {
//        return Result.success(1111);
        return Result.success(scenarioFacade.analysisDocsDIFY(analysisDIFYRequestForm));
    }
}
