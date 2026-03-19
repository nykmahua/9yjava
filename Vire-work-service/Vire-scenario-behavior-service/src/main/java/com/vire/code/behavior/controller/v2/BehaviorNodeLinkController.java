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

    @PostMapping
    @ApiOperation(value = "创建行为与节点关联")
    public Result<?> create(@Valid @RequestBody BehaviorNodeLinkSaveRequest saveRequest) {
        behaviorNodeLinkService.create(saveRequest);
        return Result.success();
    }
}
