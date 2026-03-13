package com.vire.code.behavior.controller.v2;

import com.vire.code.behavior.entity.form.v2.behavior.group.BehaviorGroupEditRequest;
import com.vire.code.behavior.entity.form.v2.behavior.group.BehaviorGroupSaveRequest;
import com.vire.code.behavior.entity.form.v2.behavior.group.BehaviorGroupSearchRequest;
import com.vire.code.behavior.entity.vo.v2.behavior.group.BehaviorGroupVO;
import com.vire.code.behavior.service.v2.IBehaviorGroupService;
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
 * 行为组服务
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-09 17:19:47
 */
@RestController
@Api(tags = "行为组服务", value = "行为组服务")
@RequestMapping("/behavior-group")
@Validated
public class BehaviorGroupController {

    @Resource
    private IBehaviorGroupService behaviorGroupService;

    @GetMapping("/tree")
    @ApiOperation(value = "获取行为组树结构")
    public Result<List<BehaviorGroupVO>> tree(BehaviorGroupSearchRequest searchRequest) {
        List<BehaviorGroupVO> behaviorGroupList = behaviorGroupService.tree(searchRequest);
        return Result.success(behaviorGroupList);
    }

    @PostMapping
    @ApiOperation(value = "创建行为组")
    public Result<Long> create(@Valid @RequestBody BehaviorGroupSaveRequest saveRequest) {
        return Result.success( behaviorGroupService.create(saveRequest));
    }

    @PutMapping
    @ApiOperation(value = "修改行为组")
    public Result<?> update(@Valid @RequestBody BehaviorGroupEditRequest editRequest) {
        behaviorGroupService.update(editRequest);
        return Result.success();
    }

    @DeleteMapping
    @ApiOperation(value = "删除行为组")
    public Result<?> delete(@RequestParam(value = "id") Long id) {
        behaviorGroupService.delete(id);
        return Result.success();
    }
}
