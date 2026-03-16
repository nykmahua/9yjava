package com.vire.code.behavior.controller.v2;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkDeleteRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.link.BehaviorNodeLinkSearchRequest;
import com.vire.code.behavior.entity.model.v2.BehaviorNodeLink;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkInfoVO;
import com.vire.code.behavior.entity.vo.v2.behavior.link.BehaviorNodeLinkVO;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 行为与节点关联表服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-16 16:30:30
 */
@RestController
@Api(tags = "行为与节点关联表服务", value = "行为与节点关联表服务")
@RequestMapping("/behavior-node-link")
@Validated
public class BehaviorNodeLinkController {

    @Resource
    private IBehaviorNodeLinkService behaviorNodeLinkService;

    @GetMapping("/page")
    @ApiOperation(value = "获取行为与节点关联表列表-分页")
    public Result<Page<BehaviorNodeLinkVO>> selectPage(Page<BehaviorNodeLink> page, BehaviorNodeLinkSearchRequest searchRequest) {
        return Result.success(behaviorNodeLinkService.selectPage(page,searchRequest));
    }

    @GetMapping
    @ApiOperation(value = "获取行为与节点关联表列表")
    public Result<List<BehaviorNodeLinkVO>> list(BehaviorNodeLinkSearchRequest searchRequest) {
        List<BehaviorNodeLinkVO> behaviorNodeLinkList = behaviorNodeLinkService.list(searchRequest);
        return Result.success(behaviorNodeLinkList);
    }

    @GetMapping("/get-info")
    @ApiOperation(value = "获取行为与节点关联表")
    public Result<BehaviorNodeLinkInfoVO> getInfo(@ApiParam(value = "行为与节点关联表ID") @RequestParam(value = "id") Long id) {
        BehaviorNodeLinkInfoVO behaviorNodeLink = behaviorNodeLinkService.getInfo(id);
        return Result.success(behaviorNodeLink);
    }

    @PostMapping
    @ApiOperation(value = "创建行为与节点关联表")
    public Result<Long> create(@Valid @RequestBody BehaviorNodeLinkSaveRequest saveRequest) {
        return Result.success( behaviorNodeLinkService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改行为与节点关联表")
    public Result<?> update(@Valid @RequestBody BehaviorNodeLinkEditRequest editRequest) {
        behaviorNodeLinkService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除行为与节点关联表")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        behaviorNodeLinkService.delete(id);
        return Result.success();
    }

    @DeleteMapping("/delete-batch")
    @ApiOperation(value = "批量删除行为与节点关联表")
    public Result<?> deleteBatch(@Valid @RequestBody BehaviorNodeLinkDeleteRequest deleteRequest) {
        behaviorNodeLinkService.deleteBatch(deleteRequest);
        return Result.success();
    }

}
