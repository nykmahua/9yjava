package com.vire.code.scenario.scenario.controller;

import com.vire.code.base.utils.TreeUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.scenario.scenario.entity.form.*;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationLayoutVo;
import com.vire.code.scenario.scenario.entity.vo.TroopFormationTreeVo;
import com.vire.code.scenario.scenario.service.ITroopFormationService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/3 17:19
 */
@RestController
@RequestMapping("/troopFormation")
@Api(value = "兵力编组", tags = "兵力编组")
public class TroopFormationController {

    @Autowired
    private ITroopFormationService troopFormationService;

    @ApiOperation("查询编组树")
    @GetMapping("/getTree")
    public Result<List<TreeUtil.Node<TroopFormationTreeVo>>> getTree(@RequestParam @ApiParam("模型库id") Long libraryId) {
        List<TreeUtil.Node<TroopFormationTreeVo>> roots = troopFormationService.getTree(libraryId);
        return Result.success(roots);
    }

    @ApiOperation("查询编组布局")
    @GetMapping("/getLayout")
    public Result<List<TroopFormationLayoutVo>> getLayoutByRelationId(@RequestParam Long relationId) {
        List<TroopFormationLayoutVo> roots = troopFormationService.getLayoutByParentRelationId(relationId);
        return Result.success(roots);
    }

    @ApiOperation("编辑单个布局的位置")
    @PostMapping("/editSingleLayout")
    public Result<String> editSingleLayout(@Validated @RequestBody TroopFormationEditSingleLayoutReq req) {
        troopFormationService.editSingleLayout(req);
        return Result.success("成功");
    }

    @ApiOperation("添加编组")
    @PostMapping("/addGroup")
    public Result<TroopFormationTreeVo> addGroup(@Validated @RequestBody TroopFormationAddGroupReq req) {
        TroopFormationTreeVo treeVo = troopFormationService.addGroup(req);
        return Result.success(treeVo);
    }

    @ApiOperation("编辑信息")
    @PostMapping("/editAll")
    public Result<TroopFormationTreeVo> editAll(@Validated @RequestBody TroopFormationEditAllReq req) {
        TroopFormationTreeVo treeVo = troopFormationService.editAll(req);
        return Result.success(treeVo);
    }

    @ApiOperation("删除树节点")
    @PostMapping("/deleteByRelationId")
    public Result<String> deleteByRelationId(@RequestParam Long relationId) {
        troopFormationService.deleteByRelationId(relationId);
        return Result.success("删除成功");
    }

    @ApiOperation(value = "关联编组", notes = "关联编组")
    @PostMapping("/associateGroup")
    public Result<String> associateGroup(@Validated @RequestBody TroopFormationAssociateGroupReq req) {
        troopFormationService.associateGroup(req);
        return Result.success("关联成功");
    }

    @ApiOperation("添加兵力")
    @PostMapping("/addTroop")
    public Result<TroopFormationTreeVo> addTroop(@Validated @RequestBody TroopFormationAddTroopReq req) {
        TroopFormationTreeVo treeVo = troopFormationService.addTroopToGroup(req);
        return Result.success(treeVo);
    }

    @ApiOperation("添加编组到想定")
    @PostMapping("/addToScenario")
    public Result<String> addToScenario(@Validated @RequestBody TroopFormationAddToScenarioReq req) {
        troopFormationService.addToScenario(req);
        return Result.success("添加成功");
    }

}
