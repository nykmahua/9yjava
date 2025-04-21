package com.vire.code.task.controller;

import com.vire.code.base.entity.form.NodeHeartBeatForm;
import com.vire.code.entity.vo.Result;
import com.vire.code.task.service.INodeService;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 10:56
 */
@RestController
@RequestMapping("/node")
@Api(value = "节点管理", tags = "节点管理")
public class NodeController {

    @Autowired
    private INodeService nodeService;

    @ApiOperation(value = "心跳")
    @PostMapping("/heartbeat")
    @NoLogin
    public Result<?> heartbeat(@RequestBody @Validated NodeHeartBeatForm nodeHeartBeatForm) {
        nodeService.heartbeat(nodeHeartBeatForm);
        return Result.success();
    }
}
