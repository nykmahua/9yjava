package com.vire.code.scenario.scenario.controller;

import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.dto.ForcePlatformQueryDTO;
import com.vire.code.scenario.scenario.entity.dto.ForceScenarioListCopyDTO;
import com.vire.code.scenario.scenario.entity.dto.ForceScenarioListDTO;
import com.vire.code.scenario.scenario.entity.dto.ForceScenarioListReqDTO;
import com.vire.code.scenario.scenario.service.IForceScenarioListService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Set;

@RestController
@Api(tags = "兵力编成", value = "兵力编成")
@RequestMapping("/force-scenario")
@Slf4j
public class ForceScenarioListController {

    @Autowired
    private IForceScenarioListService iForceScenarioListService;

    @ApiOperation(value = "想定编辑中保存兵力编成")
    @PostMapping(value = "/saveForceScenario")
    private Result<?> saveForceScenario(@RequestBody @Validated ForceScenarioListDTO addDTO) {
        iForceScenarioListService.saveForceScenario(addDTO);
        return Result.success();

    }

    @ApiOperation(value = "想定编辑中修改兵力编成")
    @PostMapping(value = "/updateForceScenario")
    private Result<Long> updateForceScenario(@RequestBody ForceScenarioListDTO updateDTO) {
        Long id = iForceScenarioListService.updateForceScenario(updateDTO);
        return Result.success(id);
    }

    /**
     * @param file
     * @param scenarioId
     * @param scenarioEditId
     * @return
     * @deprecated 暂时不使用导入功能
     */
    @ApiOperation(value = "想定编辑中导入Excel兵力编成")
    @PostMapping(value = "/importExcelScenario")
    @Deprecated
    private Result<Boolean> importExcelScenario(@RequestPart("file") MultipartFile file,
                                                @RequestParam("scenarioId") String scenarioId,
                                                @RequestPart("scenarioEditId") String scenarioEditId) {
        try {
            iForceScenarioListService.importExcelScenario(file, scenarioId, scenarioEditId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.success(true);
    }

    @ApiOperation(value = "想定编辑中导出Excel兵力编成")
    @PostMapping(value = "/exportExcelScenario")
    private Result<Boolean> exportExcelScenario(HttpServletResponse response, @RequestParam String scenarioEditId, @RequestBody ForceScenarioListReqDTO reqDTO) {
        iForceScenarioListService.exportExcelScenario(response, scenarioEditId, reqDTO);
        return Result.success(true);
    }

    @ApiOperation(value = "想定编辑中复制兵力编成")
    @PostMapping(value = "/copyScenario")
    private Result<Boolean> copyScenario(@RequestBody ForceScenarioListCopyDTO copyDTO) {
        try {
            iForceScenarioListService.copyScenario(copyDTO);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail(false);
        }
        return Result.success(true);
    }

    @ApiOperation(value = "查询部署兵力编成列表")
    @GetMapping(value = "/listForcePlat")
    private Result<List<ForcePlatformQueryDTO>> listForcePlat(@RequestParam("scenarioEditId") String scenarioEditId,
                                                              @RequestParam("scenarioId") String scenarioId,
                                                              @RequestParam(value = "forceName", required = false) String forceName,
                                                              @RequestParam(value = "formation", required = false) String formation) {
        List<ForcePlatformQueryDTO> list = iForceScenarioListService.listForcePlat(scenarioEditId, scenarioId, forceName, formation);
        return Result.success(list);
    }

    @ApiOperation(value = "删除")
    @GetMapping(value = "/delForcePlat")
    private Result<Set<Long>> delForcePlat(@RequestParam("forceId") Long forceId,
                                           @RequestParam(value = "forceName", required = false) String forceName,
                                           @RequestParam("scenarioId") String scenarioId,
                                           @RequestParam("scenarioEditId") String scenarioEditId) {
        Set<Long> deleteIds = iForceScenarioListService.delForcePlat(forceId, forceName, scenarioId, scenarioEditId);
        return Result.success(deleteIds);
    }


}
