package com.vire.code.scenario.scenario.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.module.entity.form.ModelTreeForm;
import com.vire.code.scenario.scenario.entity.dto.*;
import com.vire.code.scenario.scenario.entity.form.EditPlatformLocationPara;
import com.vire.code.scenario.scenario.entity.form.EditPlatformParamPara;
import com.vire.code.scenario.scenario.service.ILcForceProgrammingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@RestController
@Api(tags = "数据资源管理", value = "部队编成")
@RequestMapping("/lc-force-programming")
@Slf4j
public class LcForceProgrammingController {

    @Autowired
    private ILcForceProgrammingService lcForceProgrammingService;

    @ApiOperation(value = "保存兵力编成")
    @PostMapping(value = "/save")
    private Result<Long> save(@RequestBody LcForceProgrammingDTO addDTO) {
        Long id = lcForceProgrammingService.save(addDTO);
        return Result.success(id);
    }

    @ApiOperation(value = "查询兵力编成")
    @GetMapping(value = "/list")
    private Result<List<LcForceProgrammingListDTO>> list(@RequestParam("forceName") String forceName,
                                                         @RequestParam("formation") String formation,
                                                         @RequestParam("parentId") Long parentId,
                                                         @RequestParam("scenarioId") String scenarioId) {
        List<LcForceProgrammingListDTO> dtos = lcForceProgrammingService.list(forceName, formation, parentId, scenarioId);
        return Result.success(dtos);
    }

    @ApiOperation(value = "删除兵力编成")
    @GetMapping(value = "/delete")
    private Result<Set<Long>> delete(@RequestParam("id") Long id) {
        Set<Long> deleteIds = lcForceProgrammingService.delete(id);
        return Result.success(deleteIds);
    }

    @ApiOperation(value = "修改兵力编成")
    @PostMapping(value = "/update")
    private Result<Long> update(@RequestBody LcForceProgrammingDTO updateDTO) {
        Long id = lcForceProgrammingService.update(updateDTO);
        return Result.success(id);
    }

    @ApiOperation(value = "复制兵力编成")
    @PostMapping(value = "/copy")
    private Result<Boolean> copy(@RequestBody LcForceProgrammingCopyDTO copyDTO) {
        try {
            lcForceProgrammingService.copy(copyDTO);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail(false);
        }
        return Result.success(true);
    }

    @ApiOperation(value = "保存兵力编成属性")
    @PostMapping(value = "/saveAttribute")
    private Result<List<Long>> saveAttribute(@RequestBody List<LcForceAttributeDTO> lcForceAttributeDTOS) {
        List<Long> saveIds = lcForceProgrammingService.saveAttribute(lcForceAttributeDTOS);
        return Result.success(saveIds);
    }

    @ApiOperation(value = "修改兵力编成属性")
    @PostMapping(value = "/updateAttribute")
    private Result<Long> updateAttribute(@RequestBody List<LcForceAttributeDTO> lcForceAttributeDTOS) {
        Long updateId = lcForceProgrammingService.updateAttribute(lcForceAttributeDTOS);
        return Result.success(updateId);
    }

    @ApiOperation(value = "删除兵力编成属性")
    @GetMapping(value = "/deleteAttribute")
    private Result<Boolean> deleteAttribute(@RequestParam("id") Long id) {
        try {
            lcForceProgrammingService.deleteAttribute(id);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail(false);
        }
        return Result.success(true);
    }

    @ApiOperation(value = "兵力编成属性回显")
    @GetMapping(value = "/detailAttribute")
    private Result<List<LcForceAttributeDTO>> detailAttribute(@RequestParam("id") Long id) {
        List<LcForceAttributeDTO> attributeDTOS = new ArrayList<>();
        try {
            attributeDTOS = lcForceProgrammingService.detailAttribute(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.success(attributeDTOS);
    }

    @ApiOperation(value = "导入兵力编成")
    @PostMapping(value = "/importForceJson")
    private Result<Boolean> importForceJson(@RequestPart("file") MultipartFile file,
                                            @RequestParam("flag") Boolean flag,
                                            @RequestParam("forceId") Long forceId) {
        try {
            String json = new String(file.getBytes());
            lcForceProgrammingService.importForceJson(json, flag, forceId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.success(true);
    }

    @ApiOperation(value = "生成兵力编成")
    @GetMapping(value = "/generateForceJson")
    private Result<Boolean> generateForceJson(HttpServletResponse response,
                                              @RequestParam("flag") Boolean flag,
                                              @RequestParam("forceId") Long forceId) {
        try {
            lcForceProgrammingService.generateForceJson(response, flag, forceId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.success(true);
    }

    @ApiOperation(value = "部署兵力编成")
    @PostMapping(value = "/saveForcePlat")
    private Result saveForcePlat(@RequestBody ForcePlatformListDTO dto) {
        Result result = lcForceProgrammingService.saveForcePlat(dto);
        return Result.success(result);
    }


    @ApiOperation(value = "查询部署兵力编成列表")
    @GetMapping(value = "/listForcePlat")
    private Result<List<LcForcePlatformQueryDTO>> listForcePlat(@RequestParam("scenarioEditId") String scenarioEditId,
                                                              @RequestParam("scenarioId") String scenarioId) {
        List<LcForcePlatformQueryDTO> list = lcForceProgrammingService.listForcePlat(scenarioEditId, scenarioId);
        return Result.success(list);
    }

    @ApiOperation(value = "查询部署兵力编成数量")
    @GetMapping(value = "/numForcePlat")
    private Result<List<ForcePlatformNumDTO>> numForcePlat(@RequestParam("forceId") Long forceId,
                                                           @RequestParam("type") String type,
                                                           @RequestParam("scenarioEditId") String scenarioEditId,
                                                           @RequestParam("scenarioId") String scenarioId) {
        List<ForcePlatformNumDTO> list = lcForceProgrammingService.numForcePlat(forceId, type, scenarioEditId, scenarioId);
        return Result.success(list);
    }

    @ApiOperation(value = "查询力量手段列表", notes = "模型类型树")
    @ApiResponses(@ApiResponse(code = 0, message = "处理成功", response = Result.class))
    @PostMapping("/lcModelTree")
    public Result<List<LcModelCategoryFormTreeVo>> lcModelTree(@Valid @RequestBody ModelTreeForm modelTreeForm) {
        List<LcModelCategoryFormTreeVo> treeList = lcForceProgrammingService.lcModelTree(modelTreeForm);
        return Result.success(treeList);
    }

    @ApiOperation(value = "根据平台名称查询力量手段信息")
    @GetMapping(value = "/lcModelById")
    public Result<List<LcForceModelDetailDTO>> lcModelById(@RequestParam("platformName") String platformName) {

        List<LcForceModelDetailDTO> detailList = lcForceProgrammingService.lcModelById(platformName);
        return Result.success(detailList);
    }

    @ApiOperation(value = "力量手段删除")
    @GetMapping(value = "/delForcePlat")
    private Result<Set<Long>> delForcePlat(@RequestParam("forceId") Long forceId,
                                           @RequestParam(value = "forceName", required = false) String forceName,
                                           @RequestParam("scenarioId") String scenarioId,
                                           @RequestParam("scenarioEditId") String scenarioEditId) {
        Set<Long> deleteIds = lcForceProgrammingService.delForcePlat(forceId, forceName, scenarioId, scenarioEditId);
        return Result.success(deleteIds);
    }

    @ApiOperation(value = "生成想定构设兵力编成")
    @GetMapping(value = "/exportScenarioJson")
    private Result<Boolean> exportScenarioJson(HttpServletResponse response,
                                               @RequestParam("flag") Boolean flag,
                                               @RequestParam("forceId") Long forceId,
                                               @RequestParam("scenarioId") String scenarioId) {
        try {
            lcForceProgrammingService.exportScenarioJson(response, flag, forceId, scenarioId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.success(true);
    }

    @ApiOperation(value = "导入Excel兵力编成")
    @PostMapping(value = "/importExcel")
    private Result<Boolean> importExcel(@RequestPart("file") MultipartFile file) {
        lcForceProgrammingService.importExcel(file);
        return Result.success(true);
    }

    @ApiOperation(value = "导出Excel兵力编成")
    @PostMapping(value = "/exportExcel")
    private Result<Boolean> exportExcel(HttpServletResponse response, @RequestBody JsonNode jsonNode) {
        Boolean flag = Objects.isNull(jsonNode.get("flag")) ? null : jsonNode.get("flag").asBoolean();
        Long forceId = Objects.isNull(jsonNode.get("forceId")) ? null : StringUtils.isNotBlank(jsonNode.get("forceId").asText()) ? jsonNode.get("forceId").asLong() : null;
        lcForceProgrammingService.exportExcel(response, flag, forceId);
        return Result.success(true);
    }

    @ApiOperation(value = "导入Excel兵力编成")
    @PostMapping(value = "/importExcel2")
    private Result<Boolean> importExcel2(@RequestPart("file") MultipartFile file) {
        lcForceProgrammingService.importExcel2(file);
        return Result.success(true);
    }

    @ApiOperation(value = "移动平台修改平台位置")
    @PostMapping(value = "/editPlatformLocation")
    private Result<Boolean> editPlatformLocation(@RequestBody EditPlatformLocationPara editPlatformLocationPara) {
        lcForceProgrammingService.editPlatformLocation(editPlatformLocationPara);
        return Result.success(true);
    }

}
