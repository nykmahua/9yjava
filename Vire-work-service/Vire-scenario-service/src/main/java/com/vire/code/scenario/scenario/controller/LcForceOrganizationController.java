package com.vire.code.scenario.scenario.controller;

import com.vire.code.base.utils.TreeUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.vo.*;
import com.vire.code.scenario.scenario.service.ILcForceOrganizationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@RestController
@Api(tags = "实力统计", value = "部队编制")
@RequestMapping("/lc-force")
@Slf4j
public class LcForceOrganizationController {

    @Autowired
    private ILcForceOrganizationService lcForceOrganizationService;


    @ApiOperation(value = "实力统计表Word解析")
    @PostMapping(value = "/analysisWord")
    private Result<?> analysisWord(@RequestPart("file") MultipartFile file) {
        lcForceOrganizationService.analysisWord(file);
        return Result.success();
    }

    @ApiOperation(value = "查询字典表数据")
    @GetMapping(value = "/getDict")
    private Result<List<LcForceDictVo>> getDict(@RequestParam(value = "dictType", required = false) String dictType,
                                                @RequestParam(value = "parentId", required = false) Long parentId) {
        return Result.success(lcForceOrganizationService.getDict(dictType, parentId));
    }

    @ApiOperation(value = "实力统计新增")
    @PostMapping(value = "/add")
    private Result<Long> add(@RequestBody LcForceReqVo reqVo) {
        Long relId = lcForceOrganizationService.add(reqVo);
        return Result.success(relId);
    }

    @ApiOperation(value = "实力统计修改")
    @PostMapping(value = "/update")
    private Result<?> update(@RequestBody LcForceReqVo reqVo) {
        lcForceOrganizationService.update(reqVo);
        return Result.success();
    }

    @ApiOperation(value = "实力统计树形结构查询")
    @PostMapping(value = "/listTree")
    private Result<List<TreeUtil.Node<LcForceOrgVo>>> listTree(@RequestBody LcForceSearchVo searchVo) {
        List<TreeUtil.Node<LcForceOrgVo>> list = lcForceOrganizationService.listTree(searchVo);
        return Result.success(list);
    }

    @ApiOperation(value = "查询当前单位下的装备实力")
    @GetMapping(value = "/listEquipmentByForceId")
    private Result<List<LcForceEquipmentQueryVo>> listEquipmentByForceId(@RequestParam(value = "forceId", required = false) Long forceId) {
        List<LcForceEquipmentQueryVo> list = lcForceOrganizationService.listEquipmentByForceId(forceId);
        return Result.success(list);
    }

    @ApiOperation(value = "实力统计详情")
    @GetMapping(value = "/detail")
    private Result<LcForceResVo> detail(@RequestParam(value = "relId", required = false) Long relId) {
        LcForceResVo vo = lcForceOrganizationService.detail(relId);
        return Result.success(vo);
    }

    @ApiOperation(value = "实力统计删除")
    @GetMapping(value = "/delete")
    private Result<?> delete(@RequestParam(value = "relId", required = false) Long relId) {
        lcForceOrganizationService.delete(relId);
        return Result.success();
    }

    @ApiOperation(value = "实力统计新增模型")
    @PostMapping(value = "/addModuleInfo")
    private Result<Long> addModuleInfo(@RequestBody LcForceModelInfoVo reqVo) {
        Long relId = lcForceOrganizationService.addModuleInfo(reqVo);
        return Result.success(relId);
    }

    @ApiOperation(value = "实力统计修改模型")
    @PostMapping(value = "/updateModuleInfo")
    private Result<Long> updateModuleInfo(@RequestBody LcForceModelInfoVo reqVo) {
        Long relId = lcForceOrganizationService.updateModuleInfo(reqVo);
        return Result.success(relId);
    }

    @ApiOperation(value = "实力统计获取模型")
    @GetMapping(value = "/getModuleInfo")
    private Result<List<LcForceModelHandleVo>> getModuleInfo(@RequestParam(value = "moduleName", required = false) String moduleName) {
        List<LcForceModelHandleVo> vos = lcForceOrganizationService.getModuleInfo(moduleName);
        return Result.success(vos);
    }

    @ApiOperation(value = "实力统计获取删除")
    @GetMapping(value = "/deleteModuleInfo")
    private Result<?> deleteModuleInfo(@RequestParam(value = "moduleId", required = false) Long moduleId) {
        lcForceOrganizationService.deleteModuleInfo(moduleId);
        return Result.success();
    }

    @ApiOperation(value = "实力统计新增载荷")
    @PostMapping(value = "/addPayload")
    private Result<?> addPayload(@RequestBody LcForcePayloadListVo reqVo) {
        lcForceOrganizationService.addPayload(reqVo);
        return Result.success();
    }

    @ApiOperation(value = "实力统计修改载荷")
    @PostMapping(value = "/updatePayload")
    private Result<?> updatePayload(@RequestBody LcForcePayloadListVo reqVo) {
        lcForceOrganizationService.updatePayload(reqVo);
        return Result.success();
    }

    @ApiOperation(value = "实力统计获取载荷")
    @GetMapping(value = "/getPayload")
    private Result<List<LcForcePayloadListVo>> getPayload() {
        List<LcForcePayloadListVo> list = lcForceOrganizationService.getPayload();
        return Result.success(list);
    }

    @ApiOperation(value = "实力统计删除载荷")
    @GetMapping(value = "/deletePayload")
    private Result<?> deletePayload(@RequestParam(value = "payloadMountingId", required = false) Long payloadMountingId,
                                    @RequestParam(value = "conditionId", required = false) Long conditionId) {
        lcForceOrganizationService.deletePayload(payloadMountingId, conditionId);
        return Result.success();
    }

    @ApiOperation(value = "实力统计页面统计")
    @PostMapping(value = "/count")
    private Result<Map<String, Map<String, LcForceCountVo>>> count(@RequestBody LcForceOrgReqVo reqVo) {
        Map<String, Map<String, LcForceCountVo>> count = lcForceOrganizationService.count(reqVo);
        return Result.success(count);
    }

    @ApiOperation(value = "实力统计导入")
    @PostMapping(value = "/importExcel")
    private Result<?> importExcel(@RequestPart("file") MultipartFile file) {
        lcForceOrganizationService.importExcel(file);
        return Result.success();
    }

    @ApiOperation(value = "实力统计导出")
    @PostMapping(value = "/exportExcel")
    private Result<?> exportExcel(HttpServletResponse response) {
        lcForceOrganizationService.exportExcel(response);
        return Result.success();
    }

    @ApiOperation(value = "实力统计删除扩展")
    @GetMapping(value = "/deleteExpand")
    private Result<?> deleteExpand(@RequestParam(value = "expandId", required = false) Long expandId) {
        lcForceOrganizationService.deleteExpand(expandId);
        return Result.success();
    }

    @ApiOperation(value = "实力统计删除基本装备")
    @GetMapping(value = "/deleteEquipment")
    private Result<?> deleteEquipment(@RequestParam(value = "equipmentId", required = false) Long equipmentId) {
        lcForceOrganizationService.deleteEquipment(equipmentId);
        return Result.success();
    }


}
