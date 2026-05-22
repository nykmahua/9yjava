package com.vire.code.behavior.controller.v2;

import com.vire.code.behavior.entity.form.v2.behavior.library.BehaviorLibraryImportRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryEditRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryEditScriptRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibraryImportRequest;
import com.vire.code.behavior.entity.form.v2.node.library.NodeLibrarySaveRequest;
import com.vire.code.behavior.entity.vo.v2.node.library.NodeLibraryInfoVO;
import com.vire.code.behavior.service.v2.BehaviorFacade;
import com.vire.code.behavior.service.v2.INodeLibraryService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * <p>
 * 节点库服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@RestController
@Api(tags = "节点库服务", value = "节点库服务")
@RequestMapping("/node-library")
@Validated
public class NodeLibraryController {

    @Resource
    private INodeLibraryService nodeLibraryService;

    @Resource
    private BehaviorFacade behaviorFacade;

    @GetMapping("/get-info")
    @ApiOperation(value = "获取节点库")
    public Result<NodeLibraryInfoVO> getInfo(@ApiParam(value = "节点库ID") @RequestParam(value = "id") Long id) {
        NodeLibraryInfoVO nodeLibrary = nodeLibraryService.getInfo(id);
        return Result.success(nodeLibrary);
    }

    @PostMapping
    @ApiOperation(value = "创建节点库")
    public Result<Long> create(@Valid @RequestBody NodeLibrarySaveRequest saveRequest) {
        return Result.success( nodeLibraryService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改节点库")
    public Result<NodeLibraryInfoVO> update(@Valid @RequestBody NodeLibraryEditRequest editRequest) {
        nodeLibraryService.update(editRequest);
        return Result.success(nodeLibraryService.getInfo(editRequest.getId()));
    }

    @DeleteMapping
    @ApiOperation(value = "删除节点库")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        nodeLibraryService.delete(id);
        return Result.success();
    }

    @PostMapping("/import-node")
    @ApiOperation(value = "导入节点")
    public Result<?> importNode(@Valid NodeLibraryImportRequest importRequest) throws Exception {
        behaviorFacade.importNode(importRequest);
        return Result.success();
    }

    @PostMapping("/edit-script")
    @ApiOperation(value = "编辑脚本")
    public Result<NodeLibraryInfoVO> editScript(@RequestBody NodeLibraryEditScriptRequest editScriptRequest){
        behaviorFacade.editNodeLibraryScript(editScriptRequest);
        return Result.success(nodeLibraryService.getInfo(editScriptRequest.getNodeId()));
    }
}
