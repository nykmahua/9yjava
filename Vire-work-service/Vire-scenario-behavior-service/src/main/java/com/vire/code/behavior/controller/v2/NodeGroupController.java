package com.vire.code.behavior.controller.v2;

import com.vire.code.behavior.entity.form.v2.node.group.NodeGroupEditRequest;
import com.vire.code.behavior.entity.form.v2.node.group.NodeGroupSaveRequest;
import com.vire.code.behavior.entity.form.v2.node.group.NodeGroupSearchRequest;
import com.vire.code.behavior.entity.vo.v2.node.group.NodeGroupVO;
import com.vire.code.behavior.service.v2.INodeGroupService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 节点分组表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@RestController
@Api(tags = "节点分组表服务", value = "节点分组表服务")
@RequestMapping("/node-group")
@Validated
public class NodeGroupController {

    @Resource
    private INodeGroupService nodeGroupService;

    @GetMapping("/tree")
    @ApiOperation(value = "获取节点分组表列表")
    public Result<List<NodeGroupVO>> list(NodeGroupSearchRequest searchRequest) {
        List<NodeGroupVO> nodeGroupList = nodeGroupService.list(searchRequest);
        return Result.success(nodeGroupList);
    }

    @PostMapping
    @ApiOperation(value = "创建节点分组表")
    public Result<Long> create(@Valid @RequestBody NodeGroupSaveRequest saveRequest) {
        return Result.success( nodeGroupService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改节点分组表")
    public Result<?> update(@Valid @RequestBody NodeGroupEditRequest editRequest) {
        nodeGroupService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除节点分组表")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        nodeGroupService.delete(id);
        return Result.success();
    }
}
