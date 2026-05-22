package com.vire.code.behavior.controller.v2;

import com.vire.code.base.feign.entity.vo.BehaviorLibraryInfoVO;
import com.vire.code.behavior.entity.form.v2.behavior.link.*;
import com.vire.code.behavior.service.v2.BehaviorFacade;
import com.vire.code.behavior.service.v2.IBehaviorLibraryService;
import com.vire.code.behavior.service.v2.IBehaviorNodeLinkService;
import com.vire.code.entity.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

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
    private BehaviorFacade behaviorFacade;

    @Resource
    private IBehaviorLibraryService behaviorLibraryService;

    @PostMapping
    @ApiOperation(value = "创建行为与节点关联")
    public Result<BehaviorLibraryInfoVO> create(@Valid @RequestBody BehaviorNodeLinkBatchSaveRequest saveRequest) {
        behaviorFacade.create(saveRequest);
        return Result.success(behaviorLibraryService.getInfo(saveRequest.getBehaviorId()));
    }
}
